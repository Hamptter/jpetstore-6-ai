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

import static org.assertj.core.api.Assertions.*;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Item;

class SearchV2PolicyTest {
  @Test
  void colorsAreRankedByLabelsNotOnlyMembership() {
    Item pure = new Item();
    pure.setAttribute1("White; solid");
    Item mixed = new Item();
    mixed.setAttribute1("Black / White; patched");
    Item cream = new Item();
    cream.setAttribute1("Cream / Gray; other");
    Item gray = new Item();
    gray.setAttribute1("Gray; solid");
    assertThat(ColorRankPolicy.score(pure, List.of("WHITE"), true))
        .isGreaterThan(ColorRankPolicy.score(mixed, List.of("WHITE"), true));
    assertThat(ColorRankPolicy.score(cream, List.of("WHITE"), false))
        .isGreaterThan(ColorRankPolicy.score(gray, List.of("WHITE"), false));
    mixed.setDetailDescription("The cat has short white fur with large black patches.");
    assertThat(ColorRankPolicy.score(mixed, List.of("WHITE"), true)).isGreaterThan(50);
  }

  @Test
  void memoIsBoundedAndExpiryIsEnforced() {
    SearchMemo memo = new SearchMemo(1, Duration.ofMinutes(1));
    memo.put("a", "one");
    memo.put("b", "two");
    assertThat(memo.get("a")).isNull();
    assertThat(memo.get("b")).isEqualTo("two");
    SearchMemo expired = new SearchMemo(1, Duration.ZERO);
    expired.put("a", "one");
    assertThat(expired.get("a")).isNull();
    assertThat(SearchMemo.key("source A")).isNotEqualTo(SearchMemo.key("source B"));
  }

  @Test
  void explicitContradictionMustHaveVerifiedSource() {
    var evidence = new KnowledgeEvidence("""
        {"remainingConditions":"curly fur","documents":[{"productId":"A","documentId":"D1",
         "sourceTitle":"Catalog","body":"The animal has a straight coat."}]}
        """);
    String valid = """
        {"assessments":{"A":{"matched":false,"status":"MISMATCH","reason":"Straight coat","evidence":[{"referenceId":"E1"}]}}}
        """;
    assertThat(evidence.resolve(valid)).contains("mismatches", "The animal has a straight coat.");
    assertThatThrownBy(() -> evidence.resolve(valid.replace("E1", "E999")))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> evidence.resolve(valid.replace("[{\"referenceId\":\"E1\"}]", "[]")))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
