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

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.JsonValue;
import com.openai.models.Reasoning;
import com.openai.models.ReasoningEffort;
import com.openai.models.responses.EasyInputMessage;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseFormatTextJsonSchemaConfig;
import com.openai.models.responses.ResponseInputItem;
import com.openai.models.responses.ResponseTextConfig;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class AiService {

  // 1. OpenAI 클라이언트 생성
  private final OpenAIClient client = OpenAIOkHttpClient.fromEnv();

  // 2. 시스템 프롬프트 정의
  private static final String SYSTEM_PROMPT = """
      Extract pet search conditions based on the semantic meaning
      of the user's input.

      Rules:
      1. Extract all user-specified search conditions.

      2. Assign desired attributes to INCLUDE and undesired
         attributes to EXCLUDE.

      3. Use empty arrays when no corresponding conditions exist.

      4. Treat multiple values within an INCLUDE condition as
         alternatives and exclude all values within an EXCLUDE condition.
         Combine separate conditions with AND.

      5. Map user expressions to predefined enum values based on
         semantic equivalence, even if the wording is different.

      6. Distinguish breed and species names from descriptive attributes.
         Normalize breed and species names to their standard English names.

      7. Interpret price constraints using the appropriate operator:
         - GT: greater than
         - GTE: greater than or equal to
         - LT: less than
         - LTE: less than or equal to
         - EQ: equal to

      8. Preserve conditions that cannot be represented by the
         predefined structure in REMAINING_CONDITIONS without
         changing their original meaning.
         Return null if no such conditions exist.

      9. Do not generate redundant conditions or duplicate structured
         conditions in REMAINING_CONDITIONS.

      10. Do not invent, omit, or contradict user-specified conditions.
      """;

  // 3. JSON Schema 정의
  // FIELD에 따라 VALUES에 허용되는 enum을 정의
  private static Map<String, Object> enumCondition(String field, String... values) {

    return Map.of("type", "object", "properties",
        Map.of("FIELD", Map.of("type", "string", "enum", List.of(field)), "VALUES",
            Map.of("type", "array", "items", Map.of("type", "string", "enum", List.of(values)))),
        "required", List.of("FIELD", "VALUES"), "additionalProperties", false);
  }

  // 품종명 조건 Schema
  private static final Map<String, Object> breedCondition = Map.of("type", "object", "properties",
      Map.of("FIELD", Map.of("type", "string", "enum", List.of("BREED_OR_SPECIES_NAME")), "VALUES",
          Map.of("type", "array", "items", Map.of("type", "string"))),
      "required", List.of("FIELD", "VALUES"), "additionalProperties", false);

  // INCLUDE / EXCLUDE 공통 Schema
  private static final Map<String, Object> attributeSchema = Map.of("type", "array", "items", Map.of("anyOf", List.of(

      enumCondition("CATEGORY", "DOGS", "CATS", "SMALLPETS", "FISH", "BIRDS", "REPTILES"),

      breedCondition,

      enumCondition("COLOR", "WHITE", "BLACK", "GRAY", "BROWN", "CREAM", "GOLD", "ORANGE", "RED", "YELLOW", "GREEN",
          "BLUE", "PURPLE", "PINK", "BEIGE", "SILVER", "TAN", "OTHER"),

      enumCondition("PATTERN", "SOLID", "BICOLOR", "TRICOLOR", "STRIPED", "SPOTTED", "PATCHED", "MOTTLED", "OTHER"),

      enumCondition("SIZE_TYPE", "SMALL", "MEDIUM", "LARGE", "VARIABLE"),

      enumCondition("ESTIMATED_AGE_STAGE", "ADULT", "JUVENILE"),

      enumCondition("ACTIVITY_LEVEL", "LOW", "MEDIUM", "HIGH"),

      enumCondition("CARE_LEVEL", "EASY", "MODERATE", "HARD"))));

  // 가격 조건 Schema
  private static final Map<String, Object> priceSchema = Map.of("type", "array", "items",
      Map.of("type", "object", "properties",
          Map.of("OPERATOR", Map.of("type", "string", "enum", List.of("GT", "GTE", "LT", "LTE", "EQ")), "VALUE",
              Map.of("type", "number", "minimum", 0)),
          "required", List.of("OPERATOR", "VALUE"), "additionalProperties", false));

  // 최종 Schema
  private static final Map<String, Object> schema = Map.of("type", "object",

      "properties",
      Map.of("INCLUDE", attributeSchema, "EXCLUDE", attributeSchema, "PRICE", priceSchema, "REMAINING_CONDITIONS",
          Map.of("type", List.of("string", "null"))),

      "required", List.of("INCLUDE", "EXCLUDE", "PRICE", "REMAINING_CONDITIONS"),

      "additionalProperties", false);

  // 4. 자연어 검색 조건 추출 메서드
  public String extractSearchConditions(String naturalLanguage) {

    // API 요청 생성
    ResponseCreateParams params = ResponseCreateParams.builder().model("gpt-6-luna")
        .reasoning(Reasoning.builder().effort(ReasoningEffort.NONE).build())
        .inputOfResponse(List.of(
            ResponseInputItem.ofEasyInputMessage(EasyInputMessage.builder().role(EasyInputMessage.Role.SYSTEM) // Role
                                                                                                               // 설정:
                                                                                                               // 시스템
                .content(SYSTEM_PROMPT) // 시스템 프롬프트 입력
                .build()),
            ResponseInputItem.ofEasyInputMessage(EasyInputMessage.builder().role(EasyInputMessage.Role.USER) // Role 설정:
                                                                                                             // USER
                .content(naturalLanguage) // 자연어 검색어
                .build())))
        .text(ResponseTextConfig.builder().format(ResponseFormatTextJsonSchemaConfig.builder().name("search_conditions") // json파일
                                                                                                                         // 이름?
            .strict(true).schema(JsonValue.from(schema).convert(ResponseFormatTextJsonSchemaConfig.Schema.class))
            .build()).build())
        .build();

    // API 호출 및 JSON 문자열 반환
    return client.responses().create(params).output().stream().flatMap(item -> item.message().stream())
        .flatMap(message -> message.content().stream()).flatMap(content -> content.outputText().stream())
        .map(text -> text.text()) // 다른 클래스로 결과 전달
        .collect(Collectors.joining()); // 다른 클래스로 결과 전달
  }
}
