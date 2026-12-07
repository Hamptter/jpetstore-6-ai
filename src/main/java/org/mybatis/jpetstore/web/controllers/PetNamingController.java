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
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.mybatis.jpetstore.domain.Order;
import org.mybatis.jpetstore.service.PetNamingService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class PetNamingController {
  private final PetNamingService naming;

  public PetNamingController(PetNamingService naming) {
    this.naming = naming;
  }

  public record Request(String token, int line, int index, String preference, List<String> styles,
      List<String> excluded) {
  }

  @PostMapping(value = "/order/pet-names", consumes = "application/json", produces = "application/json")
  @ResponseBody
  public ResponseEntity<?> generate(@RequestBody Request request, HttpSession session) {
    var account = (AccountController.AccountSession) session.getAttribute("accountBean");
    var order = (Order) session.getAttribute("order");
    if (account == null || !account.isAuthenticated() || order == null || order.getOrderId() != 0
        || !account.getAccount().getUsername().equals(order.getUsername())
        || !order.getNamingToken().equals(request.token())) {
      return ResponseEntity.status(403).body(Map.of("error", "Start a new checkout to name your pets."));
    }
    var line = order.getLineItems().stream().filter(l -> l.getLineNumber() == request.line()).findFirst().orElse(null);
    if (line == null || request.index() < 1 || request.index() > line.getQuantity()
        || (request.preference() != null && request.preference().length() > 500)
        || (request.excluded() != null && request.excluded().size() > 100)
        || (request.styles() != null && request.styles().size() > 8)) {
      return ResponseEntity.badRequest().body(Map.of("error", "Invalid pet or naming preference."));
    }
    if (!order.allowNamingRequest()) {
      return ResponseEntity.status(429)
          .body(Map.of("error", "Naming limit reached. You can still enter names manually."));
    }
    try {
      return ResponseEntity.ok(Map.of("names",
          naming.generate(line.getItemId(), request.preference(), request.styles(), request.excluded())));
    } catch (Exception e) {
      return ResponseEntity.status(503)
          .body(Map.of("error", "Name suggestions are unavailable. Enter a name or continue without one."));
    }
  }
}
