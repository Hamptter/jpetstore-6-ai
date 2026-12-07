/*
 * Copyright 2010-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package org.mybatis.jpetstore.web.controllers;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** Stable Dogs/Cats first recommendation; subsequent suggestions from the last ten weighted actions. */
@Component
public class RecommendationHistoryService implements InitializingBean, DisposableBean {
  private static final Logger LOG = Logger.getLogger(RecommendationHistoryService.class.getName());
  private static final String COOKIE = "JPET_REC_ID";
  private static final String REQUEST_ID = RecommendationHistoryService.class.getName() + ".visitorId";
  private static final String DEFAULT_PRODUCT = "DOG-01"; // Database-unavailable fallback.
  private static final long COOKIE_SECONDS = 14L * 24 * 60 * 60;
  private static final int MAX_SEARCHES = 10;
  // Separate, session-only history for the independent AI side artwork.
  // Footer recommendations use ten weighted actions from the database.
  private static final String SIDE_SEARCH_KEY = RecommendationHistoryService.class.getName() + ".weightedSide10";
  private static final int SIDE_WINDOW = 10;

  private static final class SideSearchState {
    long count;
    final List<SideEvent> categories = new ArrayList<>();
  }

  private record SideEvent(String category, int weight) {
  }

  public static final class SideSearchSnapshot {
    public final long count;
    public final String leadingCategory;

    private SideSearchSnapshot(long count, String leadingCategory) {
      this.count = count;
      this.leadingCategory = leadingCategory;
    }
  }

  /** Ties favor the most recently searched category; only recorded searches count. */
  public SideSearchSnapshot sideSearchSnapshot(HttpServletRequest request) {
    HttpSession session = request.getSession(true);
    synchronized (session) {
      SideSearchState state = (SideSearchState) session.getAttribute(SIDE_SEARCH_KEY);
      if (state == null)
        return new SideSearchSnapshot(0L, null);
      Map<String, Integer> totals = new HashMap<>();
      for (SideEvent event : state.categories) {
        totals.merge(event.category(), event.weight(), Integer::sum);
      }
      String winner = null;
      int max = 0;
      for (int i = state.categories.size() - 1; i >= 0; i--) {
        String category = state.categories.get(i).category();
        int score = totals.get(category);
        if (score > max) {
          max = score;
          winner = category;
        }
      }
      return new SideSearchSnapshot(state.count, winner);
    }
  }

  private void recordSideSearch(HttpServletRequest request, String category, int weight) {
    HttpSession session = request.getSession(true);
    synchronized (session) {
      SideSearchState state = (SideSearchState) session.getAttribute(SIDE_SEARCH_KEY);
      if (state == null) {
        state = new SideSearchState();
        session.setAttribute(SIDE_SEARCH_KEY, state);
      }
      state.count += weight;
      state.categories.add(new SideEvent(category, weight));
      if (state.categories.size() > SIDE_WINDOW)
        state.categories.remove(0);
    }
  }

  private static final String SELECTION_TABLE = "recommendation_search_weighted_selection_v4";
  private static final String SEARCH_TABLE = "recommendation_search_weighted_event_v4";
  private static final String ACTION_TABLE = "recommendation_search_weighted_action_v4";
  private final String url;
  private final java.util.function.LongSupplier nowMillis;
  private boolean initialized;
  @Autowired
  private CatalogService catalogService;

  public RecommendationHistoryService() {
    // This demo resets recommendation state on each application startup.
    url = "jdbc:hsqldb:mem:jpetstore-recommendations-" + UUID.randomUUID();
    nowMillis = System::currentTimeMillis;
  }

  @Override
  public synchronized void destroy() throws SQLException {
    if (initialized) {
      try (Connection db = DriverManager.getConnection(url, "SA", ""); Statement stmt = db.createStatement()) {
        stmt.execute("SHUTDOWN");
      }
    }
  }

  RecommendationHistoryService(String url, java.util.function.LongSupplier nowMillis) {
    this.url = url;
    this.nowMillis = nowMillis;
  }

  private synchronized Connection connect() throws SQLException {
    Connection db = DriverManager.getConnection(url, "SA", "");
    if (!initialized) {
      try (Statement stmt = db.createStatement()) {
        // New table names intentionally ignore the old 14-day scoring/category records.
        stmt.execute("CREATE TABLE IF NOT EXISTS " + SELECTION_TABLE + " ("
            + "visitor_id VARCHAR(36) PRIMARY KEY, product_id VARCHAR(40) NOT NULL)");
        stmt.execute("CREATE TABLE IF NOT EXISTS " + SEARCH_TABLE + " ("
            + "id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY, "
            + "visitor_id VARCHAR(36) NOT NULL, product_id VARCHAR(40) NOT NULL, "
            + "category_id VARCHAR(30) NOT NULL, search_text VARCHAR(250) NOT NULL, weight INT NOT NULL, created_at TIMESTAMP NOT NULL)");
        stmt.execute("CREATE TABLE IF NOT EXISTS " + ACTION_TABLE + " ("
            + "visitor_id VARCHAR(36) NOT NULL, action_id VARCHAR(36) NOT NULL, "
            + "created_at TIMESTAMP NOT NULL, event_key VARCHAR(64) NOT NULL, weight INT NOT NULL, PRIMARY KEY (visitor_id, action_id))");
        if (!url.startsWith("jdbc:hsqldb:mem:"))
          stmt.execute("SET FILES WRITE DELAY 0");
      }
      initialized = true;
    }
    return db;
  }

  /**
   * Start every Tomcat/Spring application run with a clean recommendation state. The browser cookie can remain, but its
   * saved searches, click tokens and banner selection are cleared before the first request is handled. This is
   * intentionally demo-only behavior; other JPetStore tables are untouched.
   */
  @Override
  public synchronized void afterPropertiesSet() throws SQLException {
    try (Connection db = connect()) {
      db.setAutoCommit(false);
      try (Statement stmt = db.createStatement()) {
        stmt.executeUpdate("DELETE FROM " + SEARCH_TABLE);
        stmt.executeUpdate("DELETE FROM " + ACTION_TABLE);
        stmt.executeUpdate("DELETE FROM " + SELECTION_TABLE);
        db.commit();
        LOG.info("Demo recommendation state reset on application startup (searches, actions, selection).");
      } catch (SQLException ex) {
        db.rollback();
        throw ex; // Do not silently keep stale results if reset failed.
      }
    }
  }

  public void identify(HttpServletRequest request, HttpServletResponse response) {
    if (request.getAttribute(REQUEST_ID) != null)
      return;
    String id = null;
    if (request.getCookies() != null) {
      for (Cookie cookie : request.getCookies()) {
        if (COOKIE.equals(cookie.getName()) && isUuid(cookie.getValue())) {
          id = cookie.getValue();
          break;
        }
      }
    }
    if (id == null)
      id = UUID.randomUUID().toString();
    String path = request.getContextPath().isEmpty() ? "/" : request.getContextPath() + "/";
    response.addHeader("Set-Cookie", COOKIE + "=" + id + "; Path=" + path + "; Max-Age=" + COOKIE_SECONDS
        + "; HttpOnly; SameSite=Lax" + (request.isSecure() ? "; Secure" : ""));
    request.setAttribute(REQUEST_ID, id);
  }

  private boolean isUuid(String value) {
    if (value == null || value.length() != 36)
      return false;
    try {
      return UUID.fromString(value).toString().equals(value);
    } catch (IllegalArgumentException ex) {
      return false;
    }
  }

  private String visitor(HttpServletRequest request) {
    Object id = request.getAttribute(REQUEST_ID);
    return id instanceof String ? (String) id : null;
  }

  // Product links carry a fresh click token. Refreshes cannot generate another event.
  public void recordProductView(HttpServletRequest request, Product product) {
    if (product == null || product.getProductId() == null)
      return;
    recordWeighted(request, product.getName(), List.of(product), 1, digest("PRODUCT:" + product.getProductId()));
  }

  // Image similarity is an interest signal, not proof of an animal's breed.
  // Use only the top result and a digest of the image; never store the upload or its filename.
  public void recordImageSearch(HttpServletRequest request, String image, List<Item> items) {
    if (image == null || image.isEmpty() || items == null || items.isEmpty())
      return;
    Product product = items.get(0).getProduct();
    if (product == null || product.getName() == null)
      return;
    recordWeighted(request, product.getName(), List.of(product), 3, digest("IMAGE:" + image));
  }

  public void recordSearch(HttpServletRequest request, String keyword, List<Product> matches) {
    if (keyword == null || keyword.isBlank())
      return;
    String normalized = keyword.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    recordWeighted(request, normalized, matches, 3, digest("TEXT:" + normalized));
  }

  private static String digest(String value) {
    try {
      return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256")
          .digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
    } catch (java.security.NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }

  private synchronized void recordWeighted(HttpServletRequest request, String keyword, List<Product> matches,
      int weight, String eventKey) {
    String id = visitor(request);
    if (id == null || keyword == null || keyword.trim().isEmpty() || matches == null || matches.isEmpty())
      return;
    String token = request.getParameter("recEvent");
    if (!isUuid(token))
      return;
    String normalized = keyword.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", " ");
    Product match = findBestMatch(normalized, matches);
    String category = match != null ? match.getCategoryId() : matchCategory(normalized);
    if (category == null)
      return;
    // A category-only search must not incorrectly mark a random animal as "already searched".
    String exactProductId = exactMatch(normalized, matches);
    // Avoid a "recommendation" that merely duplicates the first search results.
    Set<String> justShown = new HashSet<>();
    for (Product product : matches) {
      if (product != null)
        justShown.add(product.getProductId());
      if (justShown.size() >= 3)
        break;
    }
    long now = nowMillis.getAsLong();
    try (Connection db = connect()) {
      db.setAutoCommit(false);
      try {
        try (PreparedStatement insert = db.prepareStatement("INSERT INTO " + ACTION_TABLE
            + " (visitor_id, action_id, created_at, event_key, weight) VALUES (?, ?, ?, ?, 0)")) {
          insert.setString(1, id);
          insert.setString(2, token);
          insert.setTimestamp(3, new Timestamp(now));
          insert.setString(4, eventKey);
          try {
            insert.executeUpdate();
          } catch (SQLException duplicate) {
            db.rollback();
            return;
          }
        }
        // Even a rejected token is consumed, so refreshing later cannot count it.
        try (PreparedStatement recent = db.prepareStatement("SELECT COUNT(*) FROM " + ACTION_TABLE
            + " WHERE visitor_id = ? AND weight > 0 AND ((event_key = ? AND created_at > ?)"
            + " OR (weight = 1 AND CAST(? AS INTEGER) = 1 AND created_at > ?))")) {
          recent.setString(1, id);
          recent.setString(2, eventKey);
          recent.setTimestamp(3, new Timestamp(now - (weight == 1 ? 60000L : 30000L)));
          recent.setInt(4, weight);
          recent.setTimestamp(5, new Timestamp(now - 3000L));
          try (ResultSet rs = recent.executeQuery()) {
            rs.next();
            if (rs.getInt(1) > 0) {
              db.commit();
              return;
            }
          }
        }
        try (PreparedStatement accepted = db
            .prepareStatement("UPDATE " + ACTION_TABLE + " SET weight = ? WHERE visitor_id = ? AND action_id = ?")) {
          accepted.setInt(1, weight);
          accepted.setString(2, id);
          accepted.setString(3, token);
          accepted.executeUpdate();
        }
        try (PreparedStatement insert = db.prepareStatement("INSERT INTO " + SEARCH_TABLE
            + " (visitor_id, product_id, category_id, search_text, weight, created_at) VALUES (?, ?, ?, ?, ?, ?)")) {
          insert.setString(1, id);
          insert.setString(2, exactProductId == null ? "" : exactProductId);
          insert.setString(3, category);
          insert.setString(4, normalized.substring(0, Math.min(normalized.length(), 250)));
          insert.setInt(5, weight);
          insert.setTimestamp(6, new Timestamp(now));
          insert.executeUpdate();
        }
        // Retain the ten most recent accepted actions per browser.
        Long oldestKeptId = null;
        try (PreparedStatement find = db
            .prepareStatement("SELECT id FROM " + SEARCH_TABLE + " WHERE visitor_id = ? ORDER BY id DESC")) {
          find.setString(1, id);
          try (ResultSet rs = find.executeQuery()) {
            for (int n = 0; n < MAX_SEARCHES && rs.next(); n++)
              oldestKeptId = rs.getLong(1);
          }
        }
        if (oldestKeptId != null) {
          try (PreparedStatement trim = db
              .prepareStatement("DELETE FROM " + SEARCH_TABLE + " WHERE visitor_id = ? AND id < ?")) {
            trim.setString(1, id);
            trim.setLong(2, oldestKeptId);
            trim.executeUpdate();
          }
        }
        String current = getSelection(db, id);
        String recommended = selectInterestMatch(db, id, current, justShown);
        if (recommended != null)
          saveSelection(db, id, recommended);
        db.commit();
        // Count a search only after the deduplicated DB transaction commits.
        recordSideSearch(request, category, weight);
      } catch (SQLException ex) {
        db.rollback();
        throw ex;
      }
    } catch (SQLException ex) {
      LOG.log(Level.WARNING, "Unable to record weighted search recommendation", ex);
    }
  }

  private String exactMatch(String normalized, List<Product> matches) {
    if (matches == null)
      return null;
    for (Product product : matches) {
      if (product != null && normalized.equals(product.getName().toLowerCase(Locale.ROOT))) {
        return product.getProductId();
      }
    }
    return null;
  }

  private Product findBestMatch(String normalized, List<Product> matches) {
    if (matches != null && !matches.isEmpty()) {
      for (Product product : matches) {
        if (product != null && normalized.equals(product.getName().toLowerCase(Locale.ROOT)))
          return product;
      }
      // Existing catalog search has no semantic search yet. For multi-category matches,
      // prefer an explicitly named category and otherwise use the top matching result.
      String category = matchCategory(normalized);
      if (category != null) {
        for (Product product : matches) {
          if (product != null && category.equals(product.getCategoryId()))
            return product;
        }
      }
      for (Product product : matches)
        if (product != null)
          return product;
    }
    return null;
  }

  private String getSelection(Connection db, String id) throws SQLException {
    try (PreparedStatement find = db
        .prepareStatement("SELECT product_id FROM " + SELECTION_TABLE + " WHERE visitor_id = ?")) {
      find.setString(1, id);
      try (ResultSet rs = find.executeQuery()) {
        return rs.next() ? rs.getString(1) : null;
      }
    }
  }

  /**
   * Pick ONLY among categories observed in the last ten weighted actions. The highest weighted category wins; ties go
   * to the category of the most recent search. Within the selected category, favor products sharing verified catalogue
   * attributes with the search terms, but encourage discovery rather than simply echoing an exact product search. The
   * top three relevant candidates are sampled with score-based weights.
   */
  private String selectInterestMatch(Connection db, String visitorId, String current, Set<String> justShown)
      throws SQLException {
    Map<String, List<SearchEvent>> interests = new LinkedHashMap<>();
    Set<String> exactSearched = new HashSet<>();
    try (PreparedStatement find = db.prepareStatement("SELECT category_id, product_id, search_text, weight FROM "
        + SEARCH_TABLE + " WHERE visitor_id = ? ORDER BY id DESC")) {
      find.setString(1, visitorId);
      try (ResultSet rs = find.executeQuery()) {
        int read = 0;
        while (read < MAX_SEARCHES && rs.next()) {
          read++;
          String category = rs.getString(1);
          String productId = rs.getString(2);
          String phrase = rs.getString(3);
          if (!interests.containsKey(category))
            interests.put(category, new ArrayList<SearchEvent>());
          interests.get(category).add(new SearchEvent(productId, phrase, rs.getInt(4)));
          if (productId != null && !productId.isEmpty())
            exactSearched.add(productId);
        }
      }
    }
    if (interests.isEmpty())
      return null;

    // The query above reads newest searches first, and LinkedHashMap preserves
    // that insertion order. Strict > preserves the most recent category on ties.
    // If no candidates are available, try the next most relevant searched category.
    while (!interests.isEmpty()) {
      String category = null;
      int mostSearches = -1;
      for (Map.Entry<String, List<SearchEvent>> entry : interests.entrySet()) {
        int searches = entry.getValue().stream().mapToInt(event -> event.weight).sum();
        if (searches > mostSearches) {
          mostSearches = searches;
          category = entry.getKey();
        }
      }
      if (category == null)
        break;
      List<Product> products = catalogService.getProductListByCategory(category);
      List<ScoredProduct> ranked = new ArrayList<>();
      if (products != null) {
        for (Product product : products) {
          if (product == null || product.getProductId().equals(current))
            continue;
          double similarity = similarity(product, interests.get(category));
          // The catalogue is only 47 breeds. A precise query may have just one match;
          // remaining same-category breeds are valid related choices, not other categories.
          // Exact-searched breeds remain possible only as a last resort.
          if (exactSearched.contains(product.getProductId()))
            similarity -= 4.0;
          if (justShown.contains(product.getProductId()))
            similarity -= 3.0;
          ranked.add(new ScoredProduct(product.getProductId(), similarity));
        }
      }
      if (!ranked.isEmpty()) {
        // Avoid immediately returning the exact species typed by the visitor whenever possible.
        boolean hasFresh = false;
        for (ScoredProduct candidate : ranked) {
          if (!exactSearched.contains(candidate.productId)) {
            hasFresh = true;
            break;
          }
        }
        if (hasFresh) {
          List<ScoredProduct> remaining = new ArrayList<>();
          for (ScoredProduct candidate : ranked) {
            if (!exactSearched.contains(candidate.productId))
              remaining.add(candidate);
          }
          ranked = remaining;
        }
        // Shuffle before sorting so equal scores rotate among all breeds, not always
        // the same first three rows returned by the database.
        Collections.shuffle(ranked);
        ranked.sort(new Comparator<ScoredProduct>() {
          @Override
          public int compare(ScoredProduct a, ScoredProduct b) {
            return Double.compare(b.score, a.score);
          }
        });
        // Only compare among close-to-top candidates. A small preference score does
        // not justify recommending an unrelated product from another category.
        int count = Math.min(3, ranked.size());
        double best = ranked.get(0).score;
        List<ScoredProduct> shortlist = new ArrayList<>();
        for (int i = 0; i < count; i++) {
          ScoredProduct product = ranked.get(i);
          if (product.score >= best - 4.0)
            shortlist.add(product);
        }
        double min = Double.MAX_VALUE;
        for (ScoredProduct product : shortlist)
          min = Math.min(min, product.score);
        double totalWeight = 0;
        for (ScoredProduct product : shortlist)
          totalWeight += 1.0 + product.score - min;
        double draw = ThreadLocalRandom.current().nextDouble(totalWeight);
        for (ScoredProduct product : shortlist) {
          draw -= 1.0 + product.score - min;
          if (draw < 0)
            return product.productId;
        }
        return shortlist.get(0).productId;
      }
      interests.remove(category);
    }
    return current; // Never replace a relevant banner with a totally unrelated animal.
  }

  private static final class SearchEvent {
    final String productId;
    final String phrase;
    final int weight;

    SearchEvent(String productId, String phrase, int weight) {
      this.weight = weight;
      this.productId = productId;
      this.phrase = phrase == null ? "" : phrase;
    }
  }

  private static final class ScoredProduct {
    final String productId;
    final double score;

    ScoredProduct(String productId, double score) {
      this.productId = productId;
      this.score = score;
    }
  }

  private double similarity(Product product, List<SearchEvent> history) {
    // Use only descriptive information in the catalogue, not invented attributes.
    // Item attributes and visual descriptions carry color / coat / pattern clues.
    StringBuilder details = new StringBuilder();
    details.append(' ').append(product.getName()).append(' ');
    if (product.getDescription() != null) {
      details.append(product.getDescription().replaceAll("<[^>]*>", " ")).append(' ');
    }
    List<Item> items = catalogService.getItemListByProduct(product.getProductId());
    if (items != null) {
      for (Item item : items) {
        if (item.getAttribute1() != null)
          details.append(item.getAttribute1()).append(' ');
        if (item.getDetailDescription() != null)
          details.append(item.getDetailDescription()).append(' ');
      }
    }
    String attributes = " "
        + details.toString().toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]+", " ").replaceAll("\\s+", " ") + " ";
    double score = 0.0;
    for (SearchEvent event : history) {
      // Relevant appearance and size terms contribute; category words do not provide
      // extra credit because membership in the category is already mandatory.
      for (String term : attributeTerms(event.phrase)) {
        if (attributes.contains(" " + term + " "))
          score += 2.0 * event.weight;
      }
    }
    return score;
  }

  private List<String> attributeTerms(String phrase) {
    String source = phrase.toLowerCase(Locale.ROOT);
    Map<String, String> korean = new LinkedHashMap<>();
    korean.put("흰색", "white");
    korean.put("하얀", "white");
    korean.put("흰", "white");
    korean.put("검은", "black");
    korean.put("검정", "black");
    korean.put("회색", "gray");
    korean.put("갈색", "brown");
    korean.put("노란", "yellow");
    korean.put("크림", "cream");
    korean.put("작은", "small");
    korean.put("소형", "small");
    korean.put("큰", "large");
    korean.put("대형", "large");
    korean.put("짧은 털", "short");
    korean.put("단모", "short");
    korean.put("긴 털", "long");
    korean.put("장모", "long");
    korean.put("줄무늬", "striped");
    korean.put("얼룩", "spotted");
    Set<String> terms = new LinkedHashSet<>();
    // Korean descriptions may say either "짧은 털" or "털이 짧은".
    if (source.contains("털") && source.contains("짧"))
      terms.add("short");
    if (source.contains("털") && source.contains("길"))
      terms.add("long");
    for (Map.Entry<String, String> entry : korean.entrySet()) {
      if (source.contains(entry.getKey()))
        terms.add(entry.getValue());
    }
    String words = source.replaceAll("[^a-z0-9]+", " ");
    Set<String> meaningful = new HashSet<>(Arrays.asList("white", "black", "gray", "grey", "brown", "cream", "gold",
        "orange", "red", "yellow", "blue", "tan", "silver", "small", "medium", "large", "short", "long", "fluffy",
        "curly", "smooth", "striped", "spotted", "bicolor", "tricolor", "patches", "solid", "active", "calm"));
    for (String word : words.split(" +")) {
      if (meaningful.contains(word))
        terms.add("grey".equals(word) ? "gray" : word);
    }
    return new ArrayList<>(terms);
  }

  private String matchCategory(String text) {
    if (text.contains("고양이") || text.contains("냥이") || text.matches(".*\\b(cats?|kitten|feline)\\b.*"))
      return "CATS";
    if (text.contains("강아지") || text.contains("개 ") || text.contains("반려견")
        || text.matches(".*\\b(dogs?|puppy|canine)\\b.*"))
      return "DOGS";
    if (text.contains("물고기") || text.contains("열대어") || text.matches(".*\\b(fish|fishes|aquarium)\\b.*"))
      return "FISH";
    if (text.contains("새 ") || text.contains("앵무새") || text.matches(".*\\b(birds?|parrot)\\b.*"))
      return "BIRDS";
    if (text.contains("파충류") || text.contains("도마뱀") || text.contains("뱀 ")
        || text.matches(".*\\b(reptiles?|lizard|snake)\\b.*"))
      return "REPTILES";
    if (text.contains("소형동물") || text.contains("햄스터") || text.contains("토끼")
        || text.matches(".*\\b(hamster|rabbit|small ?pets?)\\b.*"))
      return "SMALLPETS";
    return null;
  }

  private void saveSelection(Connection db, String id, String productId) throws SQLException {
    try (PreparedStatement update = db
        .prepareStatement("UPDATE " + SELECTION_TABLE + " SET product_id = ? WHERE visitor_id = ?")) {
      update.setString(1, productId);
      update.setString(2, id);
      if (update.executeUpdate() > 0)
        return;
    }
    try (PreparedStatement insert = db
        .prepareStatement("INSERT INTO " + SELECTION_TABLE + " (visitor_id, product_id) VALUES (?, ?)")) {
      insert.setString(1, id);
      insert.setString(2, productId);
      insert.executeUpdate();
    }
  }

  /** Initial banner is a stable random Dogs/Cats species. Later changes on accepted behavior. */
  public synchronized String recommend(HttpServletRequest request) {
    String id = visitor(request);
    if (id == null)
      return DEFAULT_PRODUCT;
    try (Connection db = connect()) {
      String selected = getSelection(db, id);
      if (selected != null && catalogService.getProduct(selected) != null)
        return selected;
      List<Product> dogs = catalogService.getProductListByCategory("DOGS");
      List<Product> cats = catalogService.getProductListByCategory("CATS");
      List<Product> pool = new ArrayList<>();
      if (dogs != null)
        pool.addAll(dogs);
      if (cats != null)
        pool.addAll(cats);
      if (pool.isEmpty())
        return DEFAULT_PRODUCT;
      selected = pool.get(ThreadLocalRandom.current().nextInt(pool.size())).getProductId();
      saveSelection(db, id, selected);
      return selected;
    } catch (SQLException ex) {
      LOG.log(Level.WARNING, "Unable to select recommendation", ex);
      return DEFAULT_PRODUCT;
    }
  }

  /** Search phrases supporting the currently shown product, most recent first. */
  public synchronized List<String> recentSearches(HttpServletRequest request, String productId) {
    String id = visitor(request);
    if (id == null || productId == null)
      return Collections.emptyList();
    List<String> phrases = new ArrayList<>();
    try (Connection db = connect(); PreparedStatement find = db.prepareStatement(
        "SELECT search_text FROM " + SEARCH_TABLE + " WHERE visitor_id = ? AND category_id = ? ORDER BY id DESC")) {
      find.setString(1, id);
      Product product = catalogService.getProduct(productId);
      if (product == null)
        return Collections.emptyList();
      find.setString(2, product.getCategoryId());
      try (ResultSet rs = find.executeQuery()) {
        while (rs.next() && phrases.size() < 3) {
          String phrase = rs.getString(1);
          if (phrase != null && !phrases.contains(phrase))
            phrases.add(phrase);
        }
      }
    } catch (SQLException ex) {
      LOG.log(Level.WARNING, "Unable to load search terms for banner", ex);
    }
    return phrases;
  }
}
