package org.mybatis.jpetstore.service;

import static org.assertj.core.api.Assertions.*;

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
