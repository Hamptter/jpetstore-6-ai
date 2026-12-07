/*
 *    Copyright 2010-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.jpetstore.web.controllers;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/** Presentation data for a catalog product; no recommendation scoring logic. */
@Component
public class RecommendationBanner {
  private static final Pattern PHOTO = Pattern
      .compile("/images/((?:products/|items/)?[a-zA-Z0-9_-]+\\.(?:gif|png|jpg|jpeg|webp))", Pattern.CASE_INSENSITIVE);
  private static final Pattern CATEGORY = Pattern.compile("DOGS|CATS|FISH|BIRDS|REPTILES|SMALLPETS");
  @Autowired
  private BannerTaglineProvider taglineProvider;
  @Autowired
  private CatalogService catalogService;

  public View create(Product product) {
    return create(product, null);
  }

  /**
   * A product receives a new AI sentence when selected again after another banner. If it matches that product's last
   * sentence, retry at most once.
   */
  public View create(Product product, String lastTagline) {
    if (product == null || product.getCategoryId() == null || product.getDescription() == null)
      return null;
    Matcher photo = PHOTO.matcher(product.getDescription());
    if (!photo.find())
      return null;
    String name = "Dalmation".equals(product.getName()) ? "Dalmatian" : product.getName();
    String fallback = TestBannerTaglineProvider.defaultTagline(product.getProductId());
    String tagline = fallback;
    try {
      String facts = catalogueFacts(product);
      String generated = taglineProvider.generate(product.getProductId(), name, facts);
      if (isUsableAiTagline(generated, fallback)) {
        if (sameTagline(generated, lastTagline)) {
          // Only one extra API request, and only when the newly generated text repeats.
          String retry = taglineProvider.generate(product.getProductId(), name, facts);
          if (isUsableAiTagline(retry, fallback))
            generated = retry;
        }
        tagline = generated.trim().replaceAll("\\s+", " ");
      } else if (lastTagline != null && !lastTagline.trim().isEmpty()) {
        // A transient API failure must not replace a good earlier sentence.
        tagline = lastTagline;
      }
    } catch (RuntimeException ex) {
      // Keep the last valid text when an AI retry fails; never break the storefront.
      if (lastTagline != null && !lastTagline.trim().isEmpty())
        tagline = lastTagline;
    }
    String category = CATEGORY.matcher(product.getCategoryId()).matches()
        ? product.getCategoryId().toLowerCase(Locale.ROOT) : "generic";
    return new View(product.getProductId(), name, category, photo.group(1), tagline);
  }

  private static boolean isUsableAiTagline(String value, String fallback) {
    return value != null && !value.trim().isEmpty() && value.trim().length() <= 85 && !sameTagline(value, fallback);
  }

  static boolean sameTagline(String a, String b) {
    return a != null && b != null
        && a.trim().replaceAll("\\s+", " ").equalsIgnoreCase(b.trim().replaceAll("\\s+", " "));
  }

  /** Only verified product/item catalogue facts are forwarded to the text generator. */
  private String catalogueFacts(Product product) {
    StringBuilder facts = new StringBuilder();
    facts.append("Category: ").append(product.getCategoryId()).append(". ");
    if (product.getDescription() != null) {
      // Product description starts with an HTML image; remove tags/paths.
      String description = product.getDescription().replaceAll("<[^>]*>", " ").replaceAll("/images/\\S+", " ")
          .replaceAll("\\s+", " ").trim();
      if (!description.isEmpty())
        facts.append("Description: ").append(description).append(". ");
    }
    List<Item> items = catalogService.getItemListByProduct(product.getProductId());
    if (items != null) {
      int seen = 0;
      for (Item item : items) {
        if (seen++ >= 4)
          break;
        if (item.getAttribute1() != null && !item.getAttribute1().trim().isEmpty())
          facts.append("Variant: ").append(item.getAttribute1().trim()).append(". ");
        if (item.getDetailDescription() != null && !item.getDetailDescription().trim().isEmpty())
          facts.append("Details: ").append(item.getDetailDescription().replaceAll("<[^>]*>", " ").trim()).append(". ");
      }
    }
    String cleaned = facts.toString().replaceAll("\\s+", " ").trim();
    return cleaned.substring(0, Math.min(750, cleaned.length()));
  }

  /** A category-only welcome recommendation. No product is credited for displaying it. */
  public View createCategory(String categoryId) {
    if (categoryId == null)
      return null;
    switch (categoryId) {
      case "DOGS":
        return new View(null, "Discover Dogs", "dogs", "products/DOG-01.jpg", "Find your perfect loyal companion.",
            "DOGS");
      case "CATS":
        return new View(null, "Discover Cats", "cats", "products/CAT-04.jpg", "Meet a charming new feline friend.",
            "CATS");
      case "FISH":
        return new View(null, "Discover Fish", "fish", "products/FSH-01.jpg", "Explore a colorful underwater world.",
            "FISH");
      case "BIRDS":
        return new View(null, "Discover Birds", "birds", "products/BRD-01.jpg", "Find a cheerful feathered companion.",
            "BIRDS");
      case "REPTILES":
        return new View(null, "Discover Reptiles", "reptiles", "products/RPT-01.jpg",
            "Meet fascinating scaly companions.", "REPTILES");
      case "SMALLPETS":
        return new View(null, "Discover Small Pets", "smallpets", "products/SMP-01.jpg",
            "Find a wonderful little companion.", "SMALLPETS");
      default:
        return null;
    }
  }

  public static final class View {
    private final String productId, name, category, imageFile, tagline, categoryId;

    View(String productId, String name, String category, String imageFile, String tagline) {
      this(productId, name, category, imageFile, tagline, null);
    }

    View(String productId, String name, String category, String imageFile, String tagline, String categoryId) {
      this.productId = productId;
      this.name = name;
      this.category = category;
      this.imageFile = imageFile;
      this.tagline = tagline;
      this.categoryId = categoryId;
    }

    public String getProductId() {
      return productId;
    }

    public String getCategoryId() {
      return categoryId;
    }

    public String getName() {
      return name;
    }

    public String getCategory() {
      return category;
    }

    public String getImageFile() {
      return imageFile;
    }

    public boolean isModernPhoto() {
      return imageFile != null && (imageFile.startsWith("products/") || imageFile.startsWith("items/"));
    }

    public String getTagline() {
      return tagline;
    }
  }
}
