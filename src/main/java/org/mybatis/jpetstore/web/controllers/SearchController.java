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

import java.util.Set;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.mybatis.jpetstore.service.SearchDiagnostics;
import org.mybatis.jpetstore.service.UnifiedSearchService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class SearchController {
  private final UnifiedSearchService search;
  private final SearchDiagnostics diagnostics;

  @org.springframework.beans.factory.annotation.Autowired
  private RecommendationHistoryService recommendationHistory;

  public SearchController(UnifiedSearchService search, SearchDiagnostics diagnostics) {
    this.search = search;
    this.diagnostics = diagnostics;
  }

  @GetMapping("/catalog/search")
  public String search(@RequestParam(value = "q", required = false) String query, Model model,
      HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Cache-Control", "no-store");
    UnifiedSearchService.Result result = search.search(query);

    if (recommendationHistory != null && result.getError() == null && !result.getItems().isEmpty()) {
      try {
        var products = new java.util.LinkedHashMap<String, org.mybatis.jpetstore.domain.Product>();

        for (var item : result.getItems()) {
          var product = item.getProduct();
          if (product != null && product.getProductId() != null) {
            products.putIfAbsent(product.getProductId(), product);
          }
        }

        recommendationHistory.recordSearch(request, query, new java.util.ArrayList<>(products.values()));
      } catch (RuntimeException ex) {
        java.util.logging.Logger.getLogger(SearchController.class.getName())
            .warning("Recommendation history unavailable.");
      }
    }
    model.addAttribute("itemList", result.getItems());
    model.addAttribute("relatedItems", result.getRelatedItems());
    model.addAttribute("naturalSearch", true);
    var displayItems = new java.util.ArrayList<>(result.getItems());
    displayItems.addAll(result.getRelatedItems());
    model.addAttribute("displayItems", displayItems);
    model.addAttribute("searchQuery", query);
    model.addAttribute("searchError", result.getError());
    model.addAttribute("searchTraceId", result.getTraceId());
    model.addAttribute("showSearchDiagnostics", isLocal(request));
    return "catalog/SearchItems";
  }

  @GetMapping("/catalog/searchDiagnostics")
  public String diagnostics(Model model, HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Cache-Control", "no-store");
    if (!isLocal(request)) {
      response.setStatus(403);
      model.addAttribute("message", "Search diagnostics are available only on the server computer.");
      return "common/Error";
    }
    model.addAttribute("searchTraces", diagnostics.recent());
    return "catalog/SearchDiagnostics";
  }

  private static boolean isLocal(HttpServletRequest request) {
    Set<String> loopback = Set.of("127.0.0.1", "::1", "0:0:0:0:0:0:0:1");
    return loopback.contains(request.getRemoteAddr())
        && (loopback.contains(request.getServerName()) || "localhost".equalsIgnoreCase(request.getServerName()))
        && request.getHeader("Forwarded") == null && request.getHeader("X-Forwarded-For") == null;
  }
}
