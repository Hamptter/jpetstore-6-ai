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
package org.mybatis.jpetstore.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.LinkedHashMap;
import java.util.Map;

/** The model selects source references; the server supplies the literal quotation. */
final class KnowledgeEvidence {
  private static final ObjectMapper JSON = new ObjectMapper();
  final Map<String, JsonNode> references = new LinkedHashMap<>();
  final ObjectNode input;

  KnowledgeEvidence(String value) {
    try {
      JsonNode original = JSON.readTree(value);
      input = JSON.createObjectNode();
      input.set("remainingConditions", original.get("remainingConditions"));
      var passages = input.putArray("documents");
      int index = 0;
      for (JsonNode doc : original.path("documents")) {
        var output = passages.addObject();
        output.set("productId", doc.get("productId"));
        output.set("documentId", doc.get("documentId"));
        output.set("sourceTitle", doc.get("sourceTitle"));
        var fragments = output.putArray("excerpts");
        for (String part : doc.path("body").asText().split("(?<=[.;])\\s+")) {
          if (part.isBlank())
            continue;
          String ref = "E" + (++index);
          var fragment = fragments.addObject();
          fragment.put("referenceId", ref);
          fragment.put("text", part);
          var source = JSON.createObjectNode();
          source.set("documentId", doc.get("documentId"));
          source.set("productId", doc.get("productId"));
          source.put("quote", part);
          references.put(ref, source);
        }
      }
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid knowledge input");
    }
  }

  String resolve(String response) {
    try {
      var result = JSON.readTree(response);
      if (result.path("assessments").isObject()) {
        var matches = ((ObjectNode) result).putArray("matches");
        var mismatches = ((ObjectNode) result).putArray("mismatches");
        java.util.Set<String> expected = new java.util.LinkedHashSet<>();
        for (var doc : input.path("documents"))
          expected.add(doc.path("productId").asText());
        java.util.Set<String> actual = new java.util.LinkedHashSet<>();
        result.path("assessments").fieldNames().forEachRemaining(actual::add);
        if (!actual.equals(expected))
          throw new IllegalArgumentException();
        for (String id : expected) {
          var decision = result.path("assessments").path(id);
          if (!decision.path("matched").isBoolean() || decision.path("reason").asText().isBlank())
            throw new IllegalArgumentException();
          boolean matched = decision.path("matched").asBoolean();
          String status = decision.path("status").asText(matched ? "MATCH" : "UNKNOWN");
          if (!java.util.Set.of("MATCH", "UNKNOWN", "MISMATCH").contains(status) || matched != status.equals("MATCH")
              || decision.path("reason").asText().length() > 2000)
            throw new IllegalArgumentException();
          if (decision.has("status") && (!decision.path("evidence").isArray()
              || (status.equals("UNKNOWN") && !decision.path("evidence").isEmpty())
              || (!status.equals("UNKNOWN") && decision.path("evidence").isEmpty())))
            throw new IllegalArgumentException();
          if (matched || status.equals("MISMATCH")) {
            ObjectNode match = decision.deepCopy();
            match.put("productId", id);
            match.put("status", status);
            if (matched)
              matches.add(match);
            else
              mismatches.add(match);
          }
        }
      }
      if (!result.path("matches").isArray())
        throw new IllegalArgumentException();
      java.util.List<JsonNode> decisions = new java.util.ArrayList<>();
      result.path("matches").forEach(decisions::add);
      result.path("mismatches").forEach(decisions::add);
      for (JsonNode match : decisions) {
        if (!match.path("evidence").isArray())
          throw new IllegalArgumentException();
        for (JsonNode evidence : match.path("evidence")) {
          JsonNode source = references.get(evidence.path("referenceId").asText());
          if (source == null || source.path("quote").asText().length() < 8
              || !source.path("productId").asText().equals(match.path("productId").asText())) {
            throw new IllegalArgumentException();
          }
          ((ObjectNode) evidence).put("documentId", source.path("documentId").asText());
          ((ObjectNode) evidence).put("quote", source.path("quote").asText());
          ((ObjectNode) evidence).remove("referenceId");
        }
      }
      return JSON.writeValueAsString(result);
    } catch (Exception e) {
      throw new IllegalArgumentException("Invalid source reference in knowledge response");
    }
  }
}
