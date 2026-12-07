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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.anyList;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.KnowledgeDocument;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.mapper.KnowledgeMapper;

class RagSearchServiceTest {
  private final KnowledgeMapper mapper = mock(KnowledgeMapper.class);
  private final AiService ai = mock(AiService.class);
  private final RagSearchService service = new RagSearchService(mapper, ai);

  private Item item(String id, String productId) {
    Item i = new Item();
    i.setItemId(id);
    Product p = new Product();
    p.setProductId(productId);
    i.setProduct(p);
    return i;
  }

  private void documents() {
    KnowledgeDocument d = new KnowledgeDocument();
    d.setDocumentId("DOG-03-CAT-1");
    d.setProductId("DOG-03");
    d.setBody("Poodle has a curly coat and requires regular grooming.");
    d.setSourceTitle("Project catalog description");
    d.setSourceUrl("");
    when(mapper.findByProductIds(anyList())).thenReturn(List.of(d));
  }

  @Test
  void validEvidenceReturnsOnlyMatchedProductsAndKeepsItemIds() {
    documents();
    when(ai.evaluateKnowledge(anyString())).thenReturn("""
        {"matches":[{"productId":"DOG-03","reason":"Curly coat, based on catalog text.",
        "evidence":[{"documentId":"DOG-03-CAT-1","quote":"Poodle has a curly coat"}]}]}
        """);
    var result = service.select("curly dog", "curly coat",
        List.of(item("A", "DOG-01"), item("B", "DOG-03"), item("C", "DOG-03")));
    assertThat(result).extracting(Item::getItemId).containsExactly("B", "C");
    assertThat(result.get(0).getSearchEvidence()).hasSize(1);
  }

  @Test
  void inventedQuotesAndCrossProductCitationsAreRejected() {
    documents();
    when(ai.evaluateKnowledge(anyString())).thenReturn(
        """
            {"matches":[{"productId":"DOG-03","reason":"Invented","evidence":[{"documentId":"DOG-03-CAT-1","quote":"Never causes allergies"}]},
            {"productId":"DOG-01","reason":"Wrong product","evidence":[{"documentId":"DOG-03-CAT-1","quote":"Poodle has a curly coat"}]},
            {"productId":"NOT-IN-CATALOG","reason":"Unknown","evidence":[]}]}
            """);
    assertThat(service.select("allergy free", "allergy free", List.of(item("A", "DOG-01"), item("B", "DOG-03"))))
        .isEmpty();
  }

  @Test
  void noSupportingAnswerDoesNotReturnAllCandidates() {
    documents();
    when(ai.evaluateKnowledge(anyString())).thenReturn("{\"matches\":[]}");
    assertThat(service.select("male", "male", List.of(item("B", "DOG-03")))).isEmpty();
  }

  @Test
  void malformedAnswerIsAnErrorAndNotAResult() {
    documents();
    when(ai.evaluateKnowledge(anyString())).thenReturn("not json");
    assertThatThrownBy(() -> service.select("curly", "curly", List.of(item("B", "DOG-03"))))
        .isInstanceOf(SearchUnavailableException.class);
  }

  @Test
  void apiErrorsDoNotLeakSecretsOrFallbackToAllResults() {
    documents();
    when(ai.evaluateKnowledge(anyString())).thenThrow(new IllegalStateException("secret-key-should-not-appear"));
    assertThatThrownBy(() -> service.select("curly", "curly", List.of(item("B", "DOG-03"))))
        .isInstanceOf(SearchUnavailableException.class).hasMessageNotContaining("secret-key").hasNoCause();
  }

  @Test
  void structuredOnlySearchAvoidsSecondApiCall() {
    Item i = item("A", "DOG-01");
    assertThat(service.select("dog", null, List.of(i))).containsExactly(i);
    verifyNoInteractions(mapper, ai);
  }

  @Test
  void v2GroundedAssessmentCacheReusesValidatedDecision() {
    documents();
    when(ai.evaluateKnowledge(anyString())).thenReturn(
        """
            {"assessments":{"DOG-03":{"matched":true,"status":"MATCH","reason":"Curly coat","evidence":[{"referenceId":"E1"}]}},
             "matches":[{"productId":"DOG-03","status":"MATCH","reason":"Curly coat","evidence":[{"documentId":"DOG-03-CAT-1","quote":"Poodle has a curly coat"}]}],"mismatches":[]}
            """);
    assertThat(service.select("curly dog", "curly coat", List.of(item("B", "DOG-03")))).hasSize(1);
    assertThat(service.select("curly dog", "curly coat", List.of(item("B", "DOG-03")))).hasSize(1);
    org.mockito.Mockito.verify(ai, org.mockito.Mockito.times(1)).evaluateKnowledge(anyString());
  }

  @Test
  void v2ExplicitContradictionRemainsRelatedMetadataNotExactMatch() {
    documents();
    when(ai.evaluateKnowledge(anyString())).thenReturn(
        """
            {"assessments":{"DOG-03":{"matched":false,"status":"MISMATCH","reason":"Curly rather than straight","evidence":[{"referenceId":"E1"}]}},
             "matches":[],"mismatches":[{"productId":"DOG-03","status":"MISMATCH","reason":"Curly rather than straight","evidence":[{"documentId":"DOG-03-CAT-1","quote":"Poodle has a curly coat"}]}]}
            """);
    Item candidate = item("B", "DOG-03");
    assertThat(service.select("straight dog", "straight coat", List.of(candidate))).isEmpty();
    assertThat(candidate.getSearchMatchStatus()).isEqualTo("MISMATCH");
    assertThat(candidate.getSearchEvidence()).hasSize(1);
  }

  @Test
  void noCandidatesAvoidsKnowledgeAndApiCalls() {
    assertThat(service.select("curly cat", "curly coat", List.of())).isEmpty();
    verifyNoInteractions(mapper, ai);
  }
}
