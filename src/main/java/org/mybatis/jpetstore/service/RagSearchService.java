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
  private final KnowledgeMapper knowledgeMapper;
  private final AiService aiService;
  private final ObjectMapper json = new ObjectMapper();

  public RagSearchService(KnowledgeMapper knowledgeMapper, AiService aiService) {
    this.knowledgeMapper = knowledgeMapper;
    this.aiService = aiService;
  }

  public List<Item> select(String query, String remaining, List<Item> candidates) {
    return select(query, remaining, candidates, null, 0);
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
    List<String> ids = candidates.stream().map(i -> i.getProduct().getProductId()).distinct().toList();
    List<KnowledgeDocument> docs = knowledgeMapper.findByProductIds(ids);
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
        if (trace != null)
          trace.apiCalls++;
        String response = aiService.evaluateKnowledge(input);
        if (trace != null)
          trace.add(stage + "_MODEL_RESPONSE",
              Map.of("products", batchIds, "response", SearchDiagnostics.redact(response)));
        JsonNode parsed = json.readTree(response);
        if (parsed == null || !parsed.path("matches").isArray())
          throw new IllegalStateException();
        for (JsonNode match : parsed.path("matches")) {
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
          selected.add(item);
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

  private static String normalizeQuote(String value) {
    return java.text.Normalizer.normalize(value, java.text.Normalizer.Form.NFKC).replaceAll("\\s+", " ").trim();
  }

}
