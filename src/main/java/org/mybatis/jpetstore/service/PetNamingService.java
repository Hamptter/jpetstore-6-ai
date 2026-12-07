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

import com.fasterxml.jackson.databind.ObjectMapper;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.mybatis.jpetstore.mapper.PetNamingMapper;
import org.springframework.stereotype.Service;

@Service
public class PetNamingService {
  private final PetNamingMapper mapper;
  private final AiService ai;
  private final ObjectMapper json = new ObjectMapper();
  private static final Set<String> STYLES = Set.of("Cute", "Unique", "Elegant", "Funny", "Simple", "Nature-inspired",
      "Appearance-based", "Personality-based");

  public PetNamingService(PetNamingMapper mapper, AiService ai) {
    this.mapper = mapper;
    this.ai = ai;
  }

  public record Candidate(String name, String reason, List<String> featureKeys) {
  }

  public static String validName(String value) {
    if (value == null)
      return "";
    String name = Normalizer.normalize(value.strip(), Normalizer.Form.NFKC);
    return name.length() <= 60 && name.matches("[\\p{L}\\p{M}\\p{N}][\\p{L}\\p{M}\\p{N} '\\-]{0,59}") ? name : "";
  }

  public List<Candidate> generate(String itemId, String preference, List<String> styles, List<String> excluded)
      throws Exception {
    Map<String, Object> features = new LinkedHashMap<>();
    Map<String, Object> raw = mapper.features(itemId);
    if (raw == null)
      throw new IllegalArgumentException("Unknown item");
    raw.forEach((k, v) -> {
      if (v != null && !v.toString().isBlank() && !v.toString().equalsIgnoreCase("UNKNOWN")) {
        features.put(k, v);
      }
    });
    List<String> colors = mapper.colors(itemId).stream().filter(c -> !c.equalsIgnoreCase("UNKNOWN")).toList();
    if (!colors.isEmpty())
      features.put("COLORS", colors);
    String request = preference == null ? "" : preference.strip();
    if (request.length() > 500)
      throw new IllegalArgumentException("Preference too long");
    List<String> chosen = request.isEmpty() && styles != null
        ? styles.stream().filter(s -> s != null && STYLES.contains(s)).distinct().toList() : List.of();
    List<String> history = excluded == null ? List.of()
        : excluded.stream().map(PetNamingService::validName).filter(n -> !n.isEmpty()).distinct().limit(100).toList();
    var input = Map.of("features", features, "customRequest", request, "styles", chosen, "excludedNames", history);
    var result = json.readTree(ai.generatePetNames(json.writeValueAsString(input)));
    Set<String> seen = new HashSet<>();
    history.forEach(n -> seen.add(n.toLowerCase(Locale.ROOT)));
    List<Candidate> candidates = new ArrayList<>();
    for (var node : result.path("names")) {
      String name = validName(node.path("name").asText());
      String reason = node.path("reason").asText().strip();
      if (name.isEmpty() || reason.isEmpty() || reason.length() > 350)
        continue;
      List<String> keys = new ArrayList<>();
      boolean supported = true;
      for (var key : node.path("featureKeys")) {
        if (!features.containsKey(key.asText())) {
          supported = false;
          break;
        }
        if (!keys.contains(key.asText()))
          keys.add(key.asText());
      }
      if (!supported || !seen.add(name.toLowerCase(Locale.ROOT)))
        continue;
      candidates.add(new Candidate(name, reason, keys));
    }
    // Preserve the model's preference order; favor feature-grounded candidates only when no custom preference exists.
    if (request.isEmpty() && chosen.isEmpty()) {
      candidates.sort(java.util.Comparator.comparingInt((Candidate c) -> c.featureKeys().isEmpty() ? 1 : 0));
    }
    return candidates.stream().limit(5).toList();
  }
}
