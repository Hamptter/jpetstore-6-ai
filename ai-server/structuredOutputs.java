import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.core.JsonValue;
import com.openai.models.responses.EasyInputMessage;
import com.openai.models.responses.ResponseCreateParams;
import com.openai.models.responses.ResponseFormatTextJsonSchemaConfig;
import com.openai.models.responses.ResponseInputItem;
import com.openai.models.responses.ResponseTextConfig;
import java.util.List;
import java.util.Map;

import java.util.Map;
import java.util.List;
import java.util.Arrays;

// JSON Schema 정의
Map<String, Object> schema =
        Map.of(
                "type", "object",
                "properties",
                Map.ofEntries(
                        Map.entry("CATEGORY", Map.of(
                                "type", List.of("string", "null"),
                                "enum", Arrays.asList("DOGS", "CATS", "SMALLPETS", "FISH", "BIRDS", "REPTILES", null)
                        )),
                        Map.entry("NAME", Map.of(
                                "type", List.of("string", "null")
                        )),
                        Map.entry("COLOR", Map.of(
                                "type", List.of("string", "null")
                                "enum", Arrays.asList("WHITE", "BLACK", "GRAY", "BROWN", "CREAM", "GOLD", "ORANGE",
                                                      "RED", "YELLOW", "GREEN", "BLUE", "PURPLE", "PINK", "BEIGE",
                                                      "SILVER", "TAN", "OTHER", null)
                        )),
                        Map.entry("PATTERN", Map.of(
                                "type", List.of("string", "null")
                                "enum", Arrays.asList("SOLID", "BICOLOR", "TRICOLOR", "STRIPED", "SPOTTED", "PATCHED",
                                                      "MOTTLED", "OTHER", null)
                        )),
                        Map.entry("SIZE_TYPE", Map.of(
                                "type", List.of("string", "null"),
                                "enum", Arrays.asList("SMALL", "MEDIUM", "LARGE", "VARIABLE", null)
                        )),
                        Map.entry("ESTIMATED_AGE_STAGE", Map.of(
                                "type", List.of("string", "null"),
                                "enum", Arrays.asList("ADULT", "JUVENILE", null)
                        )),
                        Map.entry("ACTIVITY_LEVEL", Map.of(
                                "type", List.of("string", "null"),
                                "enum", Arrays.asList("LOW", "MEDIUM", "HIGH", null)
                        )),
                        Map.entry("CARE_LEVEL", Map.of(
                                "type", List.of("string", "null"),
                                "enum", Arrays.asList("EASY", "MODERATE", "HARD", null)
                        )),
                        Map.entry("LISTPRICE_MIN", Map.of(
                                "type", List.of("number", "null"),
                                "minimum", 0
                        )),
                        Map.entry("LISTPRICE_MIN_INCLUSIVE", Map.of(
                                "type", List.of("integer", "null"),
                                "enum", Arrays.asList(0, 1, null)
                        )),
                        Map.entry("LISTPRICE_MAX", Map.of(
                                "type", List.of("number", "null"),
                                "minimum", 0
                        )),
                        Map.entry("LISTPRICE_MAX_INCLUSIVE", Map.of(
                                "type", List.of("integer", "null"),
                                "enum", Arrays.asList(0, 1, null)
                        )),
                        Map.entry("DETAIL_DESCRIPTION", Map.of(
                                "type", List.of("string", "null")
                        ))
                ),
                "required",
                List.of(
                        "CATEGORY",
                        "NAME",
                        "COLOR",
                        "PATTERN",
                        "SIZE_TYPE",
                        "ESTIMATED_AGE_STAGE",
                        "ACTIVITY_LEVEL",
                        "CARE_LEVEL",
                        "LISTPRICE_MIN",
                        "LISTPRICE_MIN_INCLUSIVE",
                        "LISTPRICE_MAX",
                        "LISTPRICE_MAX_INCLUSIVE",
                        "DETAIL_DESCRIPTION"
                ),
                "additionalProperties", false
        );

// API 요청 생성
ResponseCreateParams params =
        ResponseCreateParams.builder()
                .model("gpt-6.2-astra")
                .inputOfResponse(
                        List.of(
                                ResponseInputItem.ofEasyInputMessage(
                                        EasyInputMessage.builder()
                                                .role(EasyInputMessage.Role.SYSTEM)
                                                .content("Extract the event information.")
                                                .build()),
                                ResponseInputItem.ofEasyInputMessage(
                                        EasyInputMessage.builder()
                                                .role(EasyInputMessage.Role.USER)
                                                .content("Alice and Bob are going to a science fair on Friday.") // 사용자 실제 입력값
                                                .build())))
                .text(
                        ResponseTextConfig.builder()
                                .format(
                                        ResponseFormatTextJsonSchemaConfig.builder()
                                                .name("event")
                                                .strict(true)
                                                .schema(
                                                        JsonValue.from(schema)
                                                                .convert(ResponseFormatTextJsonSchemaConfig.Schema.class))
                                                .build())
                                .build())
                .build();

// 호출 및 결과 출력
client.responses().create(params).output().stream()
    .flatMap(item -> item.message().stream())
        .flatMap(message -> message.content().stream())
        .flatMap(content -> content.outputText().stream())
        .forEach(text -> System.out.println(text.text()));