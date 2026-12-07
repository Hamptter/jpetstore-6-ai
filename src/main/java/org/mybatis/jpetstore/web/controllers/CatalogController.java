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

import java.io.IOException;
import java.util.List;

import org.mybatis.jpetstore.domain.Category;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.mybatis.jpetstore.service.ImageSearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestClientException;
import org.springframework.web.multipart.MultipartFile;

/**
 * The Class CatalogController.
 */
@Controller
@RequestMapping("/catalog")
public class CatalogController {

  /** The error view. */
  private static final String ERROR_VIEW = "common/Error";

  /** The catalog service. */
  @Autowired
  private CatalogService catalogService;

  @Autowired
  private ImageSearchService imageSearchService;

  /**
   * View main.
   *
   * @return the string
   */
  @GetMapping({ "", "/" })
  public String viewMain() {
    return "catalog/Main";
  }

  /**
   * View category.
   *
   * @param categoryId
   *          the category id
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/viewCategory")
  public String viewCategory(@RequestParam(value = "categoryId", required = false) String categoryId, Model model) {
    if (categoryId != null) {
      List<Product> productList = catalogService.getProductListByCategory(categoryId);
      Category category = catalogService.getCategory(categoryId);
      model.addAttribute("productList", productList);
      model.addAttribute("category", category);
    }
    return "catalog/Category";
  }

  /**
   * View product.
   *
   * @param productId
   *          the product id
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/viewProduct")
  public String viewProduct(@RequestParam(value = "productId", required = false) String productId, Model model) {
    if (productId != null) {
      List<Item> itemList = catalogService.getItemListByProduct(productId);
      Product product = catalogService.getProduct(productId);
      model.addAttribute("itemList", itemList);
      model.addAttribute("product", product);
    }
    return "catalog/Product";
  }

  /**
   * View item.
   *
   * @param itemId
   *          the item id
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/viewItem")
  public String viewItem(@RequestParam("itemId") String itemId, Model model) {
    Item item = catalogService.getItem(itemId);
    Product product = item.getProduct();
    model.addAttribute("item", item);
    model.addAttribute("product", product);
    return "catalog/Item";
  }

  /**
   * Search products.
   *
   * @param keyword
   *          the keyword
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/searchProducts")
  public String searchProducts(@RequestParam(value = "keyword", required = false) String keyword, Model model) {
    if (keyword == null || keyword.isEmpty()) {
      model.addAttribute("message", "Please enter a keyword to search for, then press the search button.");
      return ERROR_VIEW;
    }
    return "redirect:/catalog/search?q=" + java.net.URLEncoder.encode(keyword, java.nio.charset.StandardCharsets.UTF_8);
  }

  @GetMapping("/all")
  public String viewAll(Model model) {
    var products = new java.util.ArrayList<Product>();
    var photos = new java.util.LinkedHashMap<String, String>();
    var pattern = java.util.regex.Pattern.compile(
        "/images/((?:products/|items/)[a-zA-Z0-9_-]+\\.(?:jpg|jpeg|png|gif|webp))",
        java.util.regex.Pattern.CASE_INSENSITIVE);

    for (Category category : catalogService.getCategoryList()) {
      var categoryProducts = catalogService.getProductListByCategory(category.getCategoryId());

      if (categoryProducts == null)
        continue;

      for (Product product : categoryProducts) {
        products.add(product);
        var matcher = pattern.matcher(product.getDescription() == null ? "" : product.getDescription());
        if (matcher.find()) {
          photos.put(product.getProductId(), matcher.group(1));
        }
      }
    }

    model.addAttribute("productList", products);
    model.addAttribute("productImages", photos);
    return "catalog/AllProducts";
  }

  // 자연어검색
  /**
   * Search items by AI.
   *
   * @param naturalLanguage
   *          the naturalLanguage
   * @param model
   *          the model
   *
   * @return the string
   */
  @GetMapping("/searchItemsByAi")
  public String searchItemsByAi(@RequestParam(value = "naturalLanguage", required = false) String naturalLanguage,
      Model model) {
    if (naturalLanguage == null || naturalLanguage.isBlank()) { // 검색어 비어있으면
      model.addAttribute("message", "Please enter a search query and press the search button."); // 에러메세지 추가
      return ERROR_VIEW; // 에러메세지 출력
    }
    return "redirect:/catalog/search?q="
        + java.net.URLEncoder.encode(naturalLanguage, java.nio.charset.StandardCharsets.UTF_8);
  }

  // 이미지 검색
  @PostMapping("/searchItemsByImage")
  public String searchItemsByImage(@RequestParam(value = "file", required = false) MultipartFile file, Model model) {

    if (file == null || file.isEmpty()) {
      model.addAttribute("message", "Please upload an image.");
      return ERROR_VIEW;
    }

    try {
      var result = imageSearchService.searchItemsByImage(file);
      var displayItems = new java.util.ArrayList<>(result.exact());
      displayItems.addAll(result.related());
      model.addAttribute("itemList", result.exact());
      model.addAttribute("relatedItems", result.related());
      model.addAttribute("displayItems", displayItems);
      model.addAttribute("searchQuery", file.getOriginalFilename());
      model.addAttribute("searchType", "IMAGE");
      model.addAttribute("showSearchDiagnostics", false);

      String imageBase64 = java.util.Base64.getEncoder().encodeToString(file.getBytes());

      model.addAttribute("searchImage", imageBase64);
      model.addAttribute("searchImageType", file.getContentType());

      return "catalog/SearchItems";

    } catch (IOException | RestClientException | IllegalStateException e) {
      e.printStackTrace();
      model.addAttribute("message", "Image search failed.");
      return ERROR_VIEW;
    }
  }

}
