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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.mapper.PetNamingMapper;

class PetNamingServiceTest {
  @Test
  void filtersDuplicatesHistoryInvalidNamesAndUnknownFeatureKeys() throws Exception {
    var mapper = mock(PetNamingMapper.class);
    var ai = mock(AiService.class);
    when(mapper.features("DOG-02-01")).thenReturn(Map.of("BREED", "Labrador", "PATTERN", "UNKNOWN"));
    when(mapper.colors("DOG-02-01")).thenReturn(List.of("GOLD"));
    when(ai.generatePetNames(anyString())).thenReturn("""
        {"names":[
          {"name":"Sunny","reason":"Golden coat","featureKeys":["COLORS"]},
          {"name":"sunny","reason":"Duplicate","featureKeys":["COLORS"]},
          {"name":"Mochi","reason":"Previous","featureKeys":[]},
          {"name":"<bad>","reason":"Invalid","featureKeys":[]},
          {"name":"Ghost","reason":"Invented fact","featureKeys":["EYES"]},
          {"name":"Sol","reason":"Sun","featureKeys":["COLORS"]}
        ]}
        """);
    var service = new PetNamingService(mapper, ai);
    var result = service.generate("DOG-02-01", "Sun-inspired", List.of("Funny"), List.of("Mochi"));
    assertEquals(List.of("Sunny", "Sol"), result.stream().map(PetNamingService.Candidate::name).toList());
    var captor = org.mockito.ArgumentCaptor.forClass(String.class);
    verify(ai).generatePetNames(captor.capture());
    var input = new ObjectMapper().readTree(captor.getValue());
    assertEquals("Sun-inspired", input.path("customRequest").asText());
    assertEquals(0, input.path("styles").size());
    assertFalse(input.path("features").has("PATTERN"));
  }

  @Test
  void acceptsUnicodeAndRejectsMarkup() {
    assertEquals("구름", PetNamingService.validName(" 구름 "));
    assertEquals("", PetNamingService.validName("<script>"));
    assertEquals("", PetNamingService.validName("a".repeat(61)));
  }
}
