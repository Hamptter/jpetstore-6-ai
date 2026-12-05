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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.service.SearchDiagnostics;
import org.mybatis.jpetstore.service.UnifiedSearchService;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.ui.ExtendedModelMap;

class SearchControllerTest {
  @Test
  void diagnosticsAreLocalOnlyAndNeverCached() {
    var controller = new SearchController(mock(UnifiedSearchService.class), new SearchDiagnostics());
    var request = new MockHttpServletRequest();
    request.setRemoteAddr("127.0.0.1");
    request.setServerName("localhost");
    var response = new MockHttpServletResponse();
    assertThat(controller.diagnostics(new ExtendedModelMap(), request, response))
        .isEqualTo("catalog/SearchDiagnostics");
    assertThat(response.getHeader("Cache-Control")).isEqualTo("no-store");
    request.setRemoteAddr("192.168.1.20");
    response = new MockHttpServletResponse();
    controller.diagnostics(new ExtendedModelMap(), request, response);
    assertThat(response.getStatus()).isEqualTo(403);
    request.setRemoteAddr("127.0.0.1");
    request.addHeader("X-Forwarded-For", "192.168.1.20");
    response = new MockHttpServletResponse();
    controller.diagnostics(new ExtendedModelMap(), request, response);
    assertThat(response.getStatus()).isEqualTo(403);
  }

  @Test
  void traceRedactsKeysAndRetainsOnlyOneHundredEntries() {
    var diagnostics = new SearchDiagnostics();
    for (int i = 0; i < 101; i++) {
      var t = new SearchDiagnostics.Trace("example sk-secret-example");
      t.add("TEST", "Bearer abc123");
      diagnostics.finish(t);
    }
    assertThat(diagnostics.recent()).hasSize(100);
    assertThat(diagnostics.recent().get(0).getQuery()).doesNotContain("sk-secret");
    assertThat(diagnostics.recent().get(0).getDetails()).doesNotContain("abc123");
  }
}
