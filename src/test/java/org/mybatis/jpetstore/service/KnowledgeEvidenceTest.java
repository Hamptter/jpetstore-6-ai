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

import org.junit.jupiter.api.Test;

class KnowledgeEvidenceTest {
  private KnowledgeEvidence sources() {
    return new KnowledgeEvidence("""
        {"remainingConditions":"easy grooming","documents":[{"productId":"CAT-02",
        "documentId":"CAT-02-RATINGS","sourceTitle":"Ratings",
        "body":"Breed scores: Easy to Groom = 4/5; Playfulness = 2/5."}]}
        """);
  }

  @Test
  void serverSuppliesExactTextInsteadOfModelParaphrase() {
    String response = sources().resolve("""
        {"matches":[{"productId":"CAT-02","reason":"Easy grooming","evidence":[{"referenceId":"E1"}]}]}
        """);
    assertThat(response).contains("Breed scores: Easy to Groom = 4/5;", "CAT-02-RATINGS").doesNotContain("referenceId");
  }

  @Test
  void forgedAndOtherProductReferencesFailClosed() {
    for (String evidence : new String[] { "E999", "E1" }) {
      assertThatThrownBy(() -> sources()
          .resolve("{\"matches\":[{\"productId\":\"DOG-01\",\"evidence\":[{\"referenceId\":\"" + evidence + "\"}]}]}"))
              .isInstanceOf(IllegalArgumentException.class);
    }
  }

  @Test
  void exhaustiveAssessmentsKeepRejectionReasonsAndResolveAcceptedSources() {
    String response = sources().resolve("""
        {"assessments":{"CAT-02":{"matched":true,"reason":"Routine grooming supported",
        "evidence":[{"referenceId":"E1"}]}}}
        """);
    assertThat(response).contains("CAT-02-RATINGS", "Breed scores: Easy to Groom = 4/5;", "assessments");
    String rejected = sources().resolve("""
        {"assessments":{"CAT-02":{"matched":false,"reason":"Insufficient care evidence","evidence":[]}}}
        """);
    assertThat(rejected).contains("\"matches\":[]", "Insufficient care evidence");
  }

  @Test
  void missingProductAssessmentFailsClosed() {
    assertThatThrownBy(() -> sources().resolve("{\"assessments\":{}}")).isInstanceOf(IllegalArgumentException.class);
  }
}
