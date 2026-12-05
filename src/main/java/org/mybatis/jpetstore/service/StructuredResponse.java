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

import java.util.LinkedHashSet;
import java.util.Set;

/** Accept exactly one complete expected object, never an empty preamble or conflicting plans. */
final class StructuredResponse {
  static String extract(String text, Set<?> keys) {
    ObjectMapper json = new ObjectMapper();
    Set<String> candidates = new LinkedHashSet<>();
    int start = -1, depth = 0;
    boolean quoted = false, escaped = false;
    for (int i = 0; i < text.length(); i++) {
      char c = text.charAt(i);
      if (start < 0) {
        if (c != '{')
          continue;
        start = i;
        depth = 1;
        quoted = false;
        escaped = false;
        continue;
      }
      if (quoted) {
        if (escaped)
          escaped = false;
        else if (c == '\\')
          escaped = true;
        else if (c == '"')
          quoted = false;
      } else if (c == '"')
        quoted = true;
      else if (c == '{')
        depth++;
      else if (c == '}' && --depth == 0) {
        try {
          JsonNode node = json.readTree(text.substring(start, i + 1));
          Set<String> actual = new LinkedHashSet<>();
          node.fieldNames().forEachRemaining(actual::add);
          if (actual.equals(keys))
            candidates.add(json.writeValueAsString(node));
        } catch (Exception ignored) {
          /* Not a complete structured answer. */ }
        start = -1;
      }
    }
    if (candidates.size() != 1)
      throw new IllegalStateException("Missing or ambiguous structured AI response");
    return candidates.iterator().next();
  }
}
