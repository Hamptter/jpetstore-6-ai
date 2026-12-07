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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.KnowledgeDocument;
import org.mybatis.jpetstore.mapper.KnowledgeMapper;
import org.springframework.stereotype.Service;

@Service
public class RagSearchService {
  private static final Map<String, String> RECORDED_PREFERENCES = Map.of("round face", "round(?:ed)? face", "friendly",
      "friendly", "affectionate", "affectionate", "gentle", "gentle", "playful", "playful", "sociable", "sociable");
  private final KnowledgeMapper knowledgeMapper;
  private final AiService aiService;
  private final ObjectMapper json = new ObjectMapper();
  private final SearchMemo knowledgeMemo = new SearchMemo(128, java.time.Duration.ofMinutes(10));

  public RagSearchService(KnowledgeMapper knowledgeMapper, AiService aiService) {
    this.knowledgeMapper = knowledgeMapper;
    this.aiService = aiService;
  }

  public List<Item> select(String query, String remaining, List<Item> candidates) {
    return select(query, remaining, candidates, null, 0);
  }

  static boolean hasRecordedPreference(String condition) {
    return RECORDED_PREFERENCES.containsKey(condition);
  }

  List<Item> withRecordedPreference(String condition, List<Item> candidates) {
    var evidence = java.util.regex.Pattern.compile("\\b(?:" + RECORDED_PREFERENCES.get(condition) + ")\\b",
        java.util.regex.Pattern.CASE_INSENSITIVE);
    var productIds = candidates.stream().map(i -> i.getProduct().getProductId()).distinct().toList();
    if (productIds.isEmpty())
      return List.of();
    var supported = knowledgeMapper.findByProductIds(productIds).stream()
        .filter(doc -> evidence.matcher(doc.getBody()).find()).map(KnowledgeDocument::getProductId)
        .collect(Collectors.toSet());
    return candidates.stream().filter(i -> supported.contains(i.getProduct().getProductId())).toList();
  }

  public List<Item> select(String query, String remaining, List<Item> candidates, SearchDiagnostics.Trace trace,
      int groupIndex) {
    String stage = "GROUP_" + groupIndex + "_RAG";
    // For this small catalog, retrieve all passages of SQL-selected breeds: no arbitrary top-k loss.
    if (candidates.isEmpty() || remaining == null || remaining.isBlank()) {
      if (trace != null) {
        trace.add(stage, candidates.isEmpty() ? "SKIPPED_NO_DB_CANDIDATES" : "SKIPPED_NO_RESIDUAL_CONDITIONS");
      }
      return candidates;
    }
    List<String> ids = candidates.stream().map(i -> i.getProduct().getProductId()).distinct().sorted().toList();
    List<KnowledgeDocument> docs = knowledgeMapper.findByProductIds(ids).stream()
        .sorted(java.util.Comparator.comparing(KnowledgeDocument::getDocumentId)).toList();
    if (trace != null) {
      trace.add(stage + "_DOCUMENTS",
          Map.of("count", docs.size(), "documentIds", docs.stream().map(KnowledgeDocument::getDocumentId).toList()));
    }
    if (docs.isEmpty()) {
      return List.of();
    }
    try {
      List<Item> rated = KnowledgeRatingPolicy.select(remaining, candidates, docs);
      if (rated != null) {
        if (trace != null)
          trace.add(stage + "_RATING_POLICY",
              Map.of("condition", remaining, "itemIds", rated.stream().map(Item::getItemId).toList(), "policy",
                  "High >=4/5; low <=2/5; missing/conflicting scores excluded"));
        return rated;
      }
      var result = json.createObjectNode();
      var mergedMatches = result.putArray("matches");
      // Small breed batches prevent the model overlooking later products in a long catalog.
      for (int offset = 0; offset < ids.size(); offset += 4) {
        List<String> batchIds = ids.subList(offset, Math.min(offset + 4, ids.size()));
        List<KnowledgeDocument> batch = docs.stream().filter(d -> batchIds.contains(d.getProductId())).toList();
        if (batch.isEmpty())
          continue;
        String input = json.writeValueAsString(Map.of("remainingConditions", remaining, "documents", batch));
        String memoKey = SearchMemo.key(input);
        String response = knowledgeMemo.get(memoKey);
        boolean cacheHit = response != null;
        if (!cacheHit) {
          if (trace != null)
            trace.apiCalls++;
          response = aiService.evaluateKnowledge(input);
        } else if (trace != null)
          trace.add(stage + "_CACHE_HIT", batchIds);
        if (trace != null)
          trace.add(stage + "_MODEL_RESPONSE",
              Map.of("products", batchIds, "response", SearchDiagnostics.redact(response)));
        JsonNode parsed = json.readTree(response);
        if (parsed == null || !parsed.path("matches").isArray())
          throw new IllegalStateException();
        List<JsonNode> decisions = new ArrayList<>();
        for (JsonNode decision : parsed.path("matches")) {
          if (decision.has("status") && !"MATCH".equals(decision.path("status").asText()))
            throw new IllegalStateException();
          decisions.add(decision);
        }
        for (JsonNode decision : parsed.path("mismatches")) {
          if (!"MISMATCH".equals(decision.path("status").asText()))
            throw new IllegalStateException();
          decisions.add(decision);
        }
        // Real AI responses include exhaustive assessments resolved by KnowledgeEvidence.
        // Do not cache legacy, malformed, incomplete or unverified responses.
        if (!cacheHit && verifiedBatch(parsed, decisions, batch))
          knowledgeMemo.put(memoKey, response);
        for (JsonNode match : decisions) {
          if (!batchIds.contains(match.path("productId").asText())) {
            if (trace != null)
              trace.add(stage + "_REJECT", "Product outside evaluated batch");
            continue;
          }
          mergedMatches.add(match);
        }
      }
      Map<String, KnowledgeDocument> documents = docs.stream()
          .collect(Collectors.toMap(KnowledgeDocument::getDocumentId, d -> d));
      Map<String, List<Item>> byProduct = candidates.stream()
          .collect(Collectors.groupingBy(i -> i.getProduct().getProductId(), LinkedHashMap::new, Collectors.toList()));
      List<Item> selected = new ArrayList<>();
      for (JsonNode match : result.get("matches")) {
        String id = match.path("productId").asText();
        if (!byProduct.containsKey(id)) {
          if (trace != null) {
            trace.add(stage + "_REJECT", "Unknown or duplicate product: " + id);
          }
          continue;
        }
        String reason = match.path("reason").asText();
        JsonNode evidence = match.path("evidence");
        if (reason.isBlank() || reason.length() > 2000 || !evidence.isArray() || evidence.isEmpty()) {
          if (trace != null) {
            trace.add(stage + "_REJECT", "Missing reason/evidence: " + id);
          }
          continue;
        }
        List<Item.SearchEvidence> verified = new ArrayList<>();
        boolean valid = true;
        for (JsonNode citation : evidence) {
          KnowledgeDocument doc = documents.get(citation.path("documentId").asText());
          String quote = citation.path("quote").asText();
          if (doc == null || !id.equals(doc.getProductId()) || quote.length() < 8
              || !normalizeQuote(doc.getBody()).contains(normalizeQuote(quote))) {
            if (trace != null) {
              trace.add(stage + "_REJECT", Map.of("productId", id, "documentId", citation.path("documentId").asText(),
                  "reason", "Citation missing, belongs to another product, or quote not found in source"));
            }
            valid = false;
            break;
          }
          String url = doc.getSourceUrl();
          if (url == null || !url.startsWith("https://")) {
            url = "";
          }
          verified.add(new Item.SearchEvidence(doc.getSourceTitle(), url, quote));
        }
        if (!valid) {
          continue;
        }
        for (Item item : byProduct.remove(id)) {
          item.setSearchReason(reason);
          item.setSearchEvidence(verified);
          if ("MISMATCH".equals(match.path("status").asText())) {
            item.setSearchMatchStatus("MISMATCH");
          } else {
            item.setSearchMatchStatus("MATCH");
            selected.add(item);
          }
        }
      }
      if (trace != null) {
        trace.add(stage + "_RESULT", Map.of("acceptedItems", selected.stream().map(Item::getItemId).toList(),
            "unselectedProducts", new ArrayList<>(byProduct.keySet())));
      }
      return selected;
    } catch (Exception e) {
      if (trace != null) {
        trace.add(stage + "_ERROR", e.getClass().getSimpleName());
      }
      org.slf4j.LoggerFactory.getLogger(RagSearchService.class).warn("Knowledge evaluation failed: {}",
          e.getClass().getSimpleName());
      // Do not fall back to unfiltered results when grounding fails.
      throw new SearchUnavailableException();
    }
  }

  private static boolean verifiedBatch(JsonNode parsed, List<JsonNode> decisions, List<KnowledgeDocument> docs) {
    if (!parsed.path("assessments").isObject() || !parsed.path("mismatches").isArray())
      return false;
    var expected = docs.stream().map(KnowledgeDocument::getProductId).collect(Collectors.toSet());
    java.util.Set<String> actual = new java.util.HashSet<>();
    parsed.path("assessments").fieldNames().forEachRemaining(actual::add);
    if (!actual.equals(expected))
      return false;
    java.util.Set<String> seen = new java.util.HashSet<>();
    for (JsonNode d : decisions) {
      String id = d.path("productId").asText();
      if (!expected.contains(id) || !seen.add(id) || !d.path("evidence").isArray() || d.path("evidence").isEmpty()
          || d.path("reason").asText().isBlank() || d.path("reason").asText().length() > 2000)
        return false;
      String status = parsed.path("assessments").path(id).path("status").asText();
      if (!java.util.Set.of("MATCH", "MISMATCH").contains(status) || !status.equals(d.path("status").asText()))
        return false;
      for (JsonNode e : d.path("evidence")) {
        String quote = e.path("quote").asText();
        if (quote.length() < 8 || docs.stream()
            .noneMatch(doc -> id.equals(doc.getProductId()) && doc.getDocumentId().equals(e.path("documentId").asText())
                && normalizeQuote(doc.getBody()).contains(normalizeQuote(quote))))
          return false;
      }
    }
    for (String id : expected) {
      String status = parsed.path("assessments").path(id).path("status").asText();
      if (!java.util.Set.of("MATCH", "UNKNOWN", "MISMATCH").contains(status)
          || seen.contains(id) == "UNKNOWN".equals(status))
        return false;
    }
    return true;
  }

  private static String normalizeQuote(String value) {
    return java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFKC).replaceAll("\\s+", " ").trim();
  }

}
