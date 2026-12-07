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

import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

/** Adds the recommendation to every rendered MVC page, after search/view events are recorded. */
@Component("recommendationBannerInterceptor")
public class RecommendationBannerInterceptor implements HandlerInterceptor {
  @Autowired
  private RecommendationHistoryService history;
  @Autowired
  private RecommendationBanner banner;
  @Autowired
  private CatalogService catalogService;
  private static final String BANNER_SESSION_KEY = RecommendationBannerInterceptor.class.getName() + ".selectedBanner";
  private static final String LAST_TAGLINES_SESSION_KEY = RecommendationBannerInterceptor.class.getName()
      + ".lastTaglineByProduct";

  @Override
  public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
    history.identify(request, response);
    return true;
  }

  @Override
  public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler,
      ModelAndView modelAndView) {
    if (modelAndView == null || modelAndView.getViewName() == null
        || modelAndView.getViewName().startsWith("redirect:"))
      return;
    // Record only intentional Product clicks and successful image search submissions.
    // Natural-language search is already recorded by SearchController.
    try {
      if ("catalog/Product".equals(modelAndView.getViewName())) {
        Object product = modelAndView.getModel().get("product");
        if (product instanceof Product p)
          history.recordProductView(request, p);
      } else if ("catalog/SearchItems".equals(modelAndView.getViewName())
          && "IMAGE".equals(modelAndView.getModel().get("searchType"))) {
        Object data = modelAndView.getModel().get("itemList");
        Object image = modelAndView.getModel().get("searchImage");
        if (data instanceof java.util.List<?> list && image instanceof String encoded) {
          java.util.List<org.mybatis.jpetstore.domain.Item> items = list.stream()
              .filter(org.mybatis.jpetstore.domain.Item.class::isInstance)
              .map(org.mybatis.jpetstore.domain.Item.class::cast).toList();
          history.recordImageSearch(request, encoded, items);
        }
      }
    } catch (RuntimeException ex) {
      java.util.logging.Logger.getLogger(getClass().getName()).warning("Recommendation event unavailable.");
    }
    String selected = history.recommend(request);
    Product product = catalogService.getProduct(selected);
    if (product != null) {
      HttpSession session = request.getSession(true);
      RecommendationBanner.View previous;
      synchronized (session) {
        previous = (RecommendationBanner.View) session.getAttribute(BANNER_SESSION_KEY);
        if (previous == null || !selected.equals(previous.getProductId())) {
          // Create fresh AI text only when the selected product actually changes.
          @SuppressWarnings("unchecked")
          Map<String, String> lastTaglines = (Map<String, String>) session.getAttribute(LAST_TAGLINES_SESSION_KEY);
          if (lastTaglines == null) {
            lastTaglines = new HashMap<>();
            session.setAttribute(LAST_TAGLINES_SESSION_KEY, lastTaglines);
          }
          previous = banner.create(product, lastTaglines.get(selected));
          if (previous != null) {
            session.setAttribute(BANNER_SESSION_KEY, previous);
            // Keep just the most recent sentence for each product, not a text cache.
            lastTaglines.put(selected, previous.getTagline());
          }
        }
      }
      if (previous != null)
        modelAndView.addObject("recommendationBanner", previous);
    }
  }
}
