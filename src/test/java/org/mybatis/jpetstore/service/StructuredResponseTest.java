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

import java.util.Set;

import org.junit.jupiter.api.Test;

class StructuredResponseTest {
  @Test
  void emptyPreambleDoesNotHideFinalPlan() {
    assertThat(StructuredResponse.extract("{} \n[final]\n{\"GROUPS\":[],\"UNSUPPORTED_CONDITIONS\":[]}",
        Set.of("GROUPS", "UNSUPPORTED_CONDITIONS"))).contains("GROUPS");
  }

  @Test
  void quotedBracesAreNotObjectBoundaries() {
    assertThat(StructuredResponse.extract("{\"matches\":[{\"reason\":\"literal } and { text\"}]}", Set.of("matches")))
        .contains("literal } and { text");
  }

  @Test
  void conflictingOrMissingPlansFailClosed() {
    assertThatThrownBy(() -> StructuredResponse.extract("{\"matches\":[]}{\"matches\":[1]}", Set.of("matches")))
        .isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> StructuredResponse.extract("{}", Set.of("matches")))
        .isInstanceOf(IllegalStateException.class);
  }
}
