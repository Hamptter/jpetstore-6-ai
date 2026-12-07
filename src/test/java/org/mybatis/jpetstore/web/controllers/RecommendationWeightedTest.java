/*
 * Copyright 2010-2026 the original author or authors.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * https://www.apache.org/licenses/LICENSE-2.0
 */
package org.mybatis.jpetstore.web.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import javax.servlet.http.Cookie;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.service.CatalogService;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.util.ReflectionTestUtils;

class RecommendationWeightedTest {
  private Product product(String id, String category, String name) {
    Product p = new Product();
    p.setProductId(id);
    p.setCategoryId(category);
    p.setName(name);
    return p;
  }

  private MockHttpServletRequest request(RecommendationHistoryService service, MockHttpSession session, String visitor,
      String token) {
    MockHttpServletRequest request = new MockHttpServletRequest();
    request.setSession(session);
    request.setCookies(new Cookie("JPET_REC_ID", visitor));
    if (token != null)
      request.addParameter("recEvent", token);
    service.identify(request, new MockHttpServletResponse());
    return request;
  }

  @Test
  void weightsCooldownsAndDeduplication() throws Exception {
    AtomicLong now = new AtomicLong(1000000L);
    RecommendationHistoryService service = new RecommendationHistoryService(
        "jdbc:hsqldb:mem:weighted_" + UUID.randomUUID().toString().replace("-", ""), now::get);
    CatalogService catalog = mock(CatalogService.class);
    ReflectionTestUtils.setField(service, "catalogService", catalog);
    Product cat = product("CAT-01", "CATS", "Cat One");
    Product cat2 = product("CAT-02", "CATS", "Cat Two");
    Product dog = product("DOG-01", "DOGS", "Dog One");
    Product dog2 = product("DOG-02", "DOGS", "Dog Two");
    when(catalog.getProductListByCategory("CATS")).thenReturn(List.of(cat, cat2));
    when(catalog.getProductListByCategory("DOGS")).thenReturn(List.of(dog, dog2));
    service.afterPropertiesSet();
    MockHttpSession session = new MockHttpSession();
    String visitor = UUID.randomUUID().toString();
    String first = UUID.randomUUID().toString();
    var req = request(service, session, visitor, first);
    service.recordSearch(req, "cat", List.of(cat));
    assertEquals(3L, service.sideSearchSnapshot(req).count);
    service.recordSearch(request(service, session, visitor, first), "cat", List.of(cat));
    String rejected = UUID.randomUUID().toString();
    service.recordSearch(request(service, session, visitor, rejected), " CAT ", List.of(cat));
    assertEquals(3L, service.sideSearchSnapshot(req).count);
    service.recordProductView(request(service, session, visitor, null), dog);
    assertEquals(3L, service.sideSearchSnapshot(req).count);
    service.recordProductView(request(service, session, visitor, UUID.randomUUID().toString()), dog);
    service.recordProductView(request(service, session, visitor, UUID.randomUUID().toString()), dog2);
    assertEquals(4L, service.sideSearchSnapshot(req).count);
    now.addAndGet(4000);
    service.recordProductView(request(service, session, visitor, UUID.randomUUID().toString()), dog);
    assertEquals(4L, service.sideSearchSnapshot(req).count);
    service.recordProductView(request(service, session, visitor, UUID.randomUUID().toString()), dog2);
    assertEquals(5L, service.sideSearchSnapshot(req).count);
    assertEquals("CATS", service.sideSearchSnapshot(req).leadingCategory);
    now.addAndGet(31000);
    service.recordSearch(request(service, session, visitor, rejected), "cat", List.of(cat));
    assertEquals(5L, service.sideSearchSnapshot(req).count);
    Item item = new Item();
    item.setProduct(cat);
    service.recordImageSearch(request(service, session, visitor, UUID.randomUUID().toString()), "sample-image",
        List.of(item));
    assertEquals(8L, service.sideSearchSnapshot(req).count);
    service.recordImageSearch(request(service, session, visitor, UUID.randomUUID().toString()), "sample-image",
        List.of(item));
    assertEquals(8L, service.sideSearchSnapshot(req).count);
    assertEquals("CATS", service.sideSearchSnapshot(req).leadingCategory);
  }
}
