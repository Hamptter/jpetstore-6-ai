/*
 * Copyright 2010-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at http://www.apache.org/licenses/LICENSE-2.0
 */
package org.mybatis.jpetstore.web.controllers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.domain.Category;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Independent AI promotional sidebar. Initial subject is random from the entire product catalog. After every six
 * weighted points, select a random product from the highest weighted category among the latest ten actions. Artwork is
 * generated asynchronously; the old image remains visible during refresh.
 */
@Controller
@RequestMapping("/api/side-banner")
public class SideAiBannerController implements DisposableBean {
  private static final Logger LOG = Logger.getLogger(SideAiBannerController.class.getName());
  private static final ObjectMapper JSON = new ObjectMapper();
  private static final String SESSION_JOB = SideAiBannerController.class.getName() + ".job";
  private static final String ENDPOINT = "https://api.openai.com/v1/images/generations";
  private static final int MAX_IMAGE_BYTES = 8 * 1024 * 1024;

  // A bounded pool prevents a large audience from creating unbounded image jobs.
  private final ExecutorService executor = new ThreadPoolExecutor(2, 2, 0L, TimeUnit.MILLISECONDS,
      new ArrayBlockingQueue<Runnable>(8), new ThreadFactory() {
        private int counter = 0;

        @Override
        public synchronized Thread newThread(Runnable runnable) {
          Thread thread = new Thread(runnable, "jpetstore-side-banner-" + ++counter);
          thread.setDaemon(true);
          return thread;
        }
      }, new ThreadPoolExecutor.AbortPolicy());

  @Autowired
  private RecommendationHistoryService history;
  @Autowired
  private CatalogService catalog;

  private static final class Job {
    // attemptedBucket is changed only while holding the HttpSession lock.
    long attemptedBucket = -1;
    long lastStartedAt;
    volatile long requestId;
    volatile long imageVersion;
    volatile String displayedProductId = "";
    volatile boolean updating;
    volatile byte[] image;
    volatile String message = "";
  }

  private Product randomProduct(String categoryId, String currentId) {
    List<Product> pool = new ArrayList<>();
    if (categoryId != null) {
      List<Product> products = catalog.getProductListByCategory(categoryId);
      if (products != null)
        pool.addAll(products);
    }
    if (pool.isEmpty()) {
      for (Category category : catalog.getCategoryList()) {
        if (category == null)
          continue;
        List<Product> products = catalog.getProductListByCategory(category.getCategoryId());
        if (products != null)
          pool.addAll(products);
      }
    }
    if (pool.isEmpty())
      throw new IllegalStateException("No products available for AI banner");
    if (pool.size() > 1)
      pool.removeIf(p -> p.getProductId().equals(currentId));
    return pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
  }

  /** Cheap status request; never blocks on external image generation. */
  @GetMapping("/status")
  @ResponseBody
  public Map<String, String> status(HttpServletRequest request) {
    HttpSession session = request.getSession(true);
    Job job;
    boolean pending;
    long points;
    synchronized (session) {
      job = (Job) session.getAttribute(SESSION_JOB);
      if (job == null) {
        job = new Job();
        session.setAttribute(SESSION_JOB, job);
      }
      RecommendationHistoryService.SideSearchSnapshot searches = history.sideSearchSnapshot(request);
      points = searches.count;
      long bucket = points / 6L;
      long now = System.currentTimeMillis();
      if (bucket > job.attemptedBucket && !job.updating
          && (job.attemptedBucket < 0 || now - job.lastStartedAt >= 30000L)) {
        job.attemptedBucket = bucket;
        job.lastStartedAt = now;
        final Job task = job;
        final long requestId = ++job.requestId;
        try {
          // On the very first load, showcase any catalog product, not only Dogs/Cats.
          // At each six-point threshold, select within the weighted interest winner.
          Product selected = randomProduct(bucket == 0 ? null : searches.leadingCategory, job.displayedProductId);
          final String name = safePart(selected.getName());
          final String category = safePart(selected.getCategoryId());
          final String productId = selected.getProductId();
          job.updating = true;
          executor.execute(new Runnable() {
            @Override
            public void run() {
              generate(task, requestId, name, category, productId);
            }
          });
        } catch (RejectedExecutionException ex) {
          job.updating = false;
          job.message = "Image generation is busy";
          LOG.warning("Side AI banner: image generation queue is full");
        } catch (RuntimeException ex) {
          job.updating = false;
          job.message = "Could not select an AI banner topic";
          LOG.log(Level.WARNING, "Side AI banner selection failed: {0}", ex.getClass().getSimpleName());
        }
      }
      pending = bucket > job.attemptedBucket;
    }
    Map<String, String> response = new LinkedHashMap<>();
    response.put("status", job.image != null ? "ready" : (job.updating ? "loading" : "failed"));
    response.put("updating", Boolean.toString(job.updating || pending));
    response.put("points", Long.toString(points));
    response.put("nextRefreshIn", Long.toString(6L - points % 6L));
    response.put("version", Long.toString(job.imageVersion));
    response.put("productId", job.displayedProductId);
    return response;
  }

  /** The browser receives only the finished image, never the API key or JSON response. */
  @GetMapping("/image")
  public ResponseEntity<byte[]> image(HttpServletRequest request) {
    HttpSession session = request.getSession(false);
    if (session == null)
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    Job job;
    synchronized (session) {
      job = (Job) session.getAttribute(SESSION_JOB);
    }
    if (job == null || job.image == null) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.IMAGE_PNG);
    headers.setCacheControl(CacheControl.noStore().getHeaderValue());
    headers.setContentLength(job.image.length);
    return new ResponseEntity<>(job.image, headers, HttpStatus.OK);
  }

  private void generate(Job job, long requestId, String name, String category, String productId) {
    String apiKey = System.getenv("OPENAI_API_KEY");
    if (apiKey == null || apiKey.trim().isEmpty()) {
      if (job.requestId == requestId) {
        job.message = "Set OPENAI_API_KEY on the JPetStore server.";
        job.updating = false;
      }
      return;
    }
    HttpURLConnection connection = null;
    try {
      String model = System.getenv("OPENAI_IMAGE_MODEL");
      if (model == null || model.trim().isEmpty())
        model = "gpt-image-2.6-flare";
      String prompt = "Create one cohesive, professional, premium pet-store advertising POSTER "
          + "in a portrait 2:3 composition for a small website sidebar. " + "Promoted catalog animal: " + name
          + ". Catalog category: " + category + ". "
          + "The animal must be beautiful, unmistakable, and visually dominant. "
          + "Design the COMPLETE poster as a unified piece of art: compose imagery, colors, "
          + "lighting, graphic shapes, decorative accents, negative space, and typography together. "
          + "You have full creative freedom over the position, orientation, style, and scale of text; "
          + "DO NOT force the copy into a fixed top or bottom strip, reserved caption area, "
          + "or separate label box. Typography should feel intentionally integrated into the poster. "
          + "Include exactly ONE short, memorable, appealing ENGLISH recommendation tagline "
          + "of about 2 to 5 words, chosen creatively for this animal. "
          + "Use wording that encourages interest in choosing this pet, rather than explaining species facts. "
          + "Do not use recurring generic labels like 'Featured Pet', 'AI Featured', "
          + "'Pet of the Day', or 'Featured Pick'. "
          + "Keep the poster primarily visual, with the animal occupying most of the composition; "
          + "readable type should complement rather than obscure the subject, especially at 160px display width. "
          + "No other text, no long captions, no prices, no sale offers, no logos, "
          + "no URLs or contact information, and no unsupported claims. "
          + "The finished result should feel like an art-directed pet boutique advertisement, "
          + "not a simple photo with an externally assembled caption.";
      ObjectNode payload = JSON.createObjectNode();
      payload.put("model", model);
      payload.put("prompt", prompt);
      payload.put("size", "1024x1536");
      payload.put("n", 1);
      payload.put("quality", "low"); // Keep demo API usage economical.
      payload.put("output_format", "png");
      connection = (HttpURLConnection) new URL(ENDPOINT).openConnection();
      connection.setRequestMethod("POST");
      connection.setConnectTimeout(10000);
      connection.setReadTimeout(120000);
      connection.setDoOutput(true);
      connection.setRequestProperty("Authorization", "Bearer " + apiKey);
      connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
      try (OutputStream out = connection.getOutputStream()) {
        out.write(JSON.writeValueAsBytes(payload));
      }
      int code = connection.getResponseCode();
      if (code < 200 || code >= 300) {
        String error = readSmall(connection.getErrorStream(), 16384);
        String reason = "unknown";
        try {
          JsonNode node = JSON.readTree(error).path("error");
          reason = node.path("code").asText(node.path("type").asText("unknown"));
        } catch (Exception ignored) {
        }
        throw new IllegalStateException("HTTP " + code + " (" + safeCode(reason) + ")");
      }
      // Base64 encoding increases transfer size by ~33%; image cap stays at 8 MiB.
      String json = readSmall(connection.getInputStream(), 12 * 1024 * 1024);
      JsonNode data = JSON.readTree(json).path("data");
      if (!data.isArray() || data.size() < 1)
        throw new IllegalStateException("no image data in response");
      String encoded = data.get(0).path("b64_json").asText("");
      if (encoded.isEmpty())
        throw new IllegalStateException("no b64_json in response");
      if (encoded.length() > (MAX_IMAGE_BYTES * 4 / 3 + 16)) {
        throw new IllegalStateException("image is too large");
      }
      byte[] bytes = Base64.getDecoder().decode(encoded);
      if (bytes.length > MAX_IMAGE_BYTES || bytes.length < 8 || bytes[0] != (byte) 0x89 || bytes[1] != 0x50
          || bytes[2] != 0x4e || bytes[3] != 0x47) {
        throw new IllegalStateException("invalid PNG image response");
      }
      if (job.requestId == requestId) {
        job.image = bytes;
        job.displayedProductId = productId;
        job.imageVersion++;
        job.updating = false;
        job.message = "";
        LOG.info("Side AI banner: image updated for current search window");
      }
    } catch (Exception ex) {
      // Error text is deliberately brief; secrets and user searches are never logged.
      String reason = ex instanceof IllegalStateException ? ex.getMessage() : ex.getClass().getSimpleName();
      LOG.log(Level.WARNING, "Side AI banner generation failed: {0}", reason);
      if (job.requestId == requestId) {
        job.message = "Image generation unavailable (" + reason + ").";
        job.updating = false; // Keep the previous finished image if one exists.
      }
    } finally {
      if (connection != null)
        connection.disconnect();
    }
  }

  private static String readSmall(InputStream stream, int maxBytes) throws Exception {
    if (stream == null)
      return "";
    try (InputStream in = stream; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
      byte[] buffer = new byte[8192];
      for (int read; (read = in.read(buffer)) != -1;) {
        if (out.size() + read > maxBytes)
          throw new IllegalStateException("API response is too large");
        out.write(buffer, 0, read);
      }
      return new String(out.toByteArray(), StandardCharsets.UTF_8);
    }
  }

  private static String safePart(String text) {
    if (text == null)
      return "pet";
    return text.replaceAll("[^\\p{L}\\p{N} _-]", "").substring(0,
        Math.min(60, text.replaceAll("[^\\p{L}\\p{N} _-]", "").length()));
  }

  private static String safeCode(String text) {
    return text == null ? "unknown" : text.replaceAll("[^a-zA-Z0-9_-]", "");
  }

  @Override
  public void destroy() {
    executor.shutdownNow();
  }
}
