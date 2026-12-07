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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.mybatis.jpetstore.domain.Item;

/** Conservative positive evidence for a small set of explicit coat queries. No breed-level substitution. */
final class ItemAppearancePolicy {
  private static final Pattern CURLS = Pattern.compile(
      "\\b(?:curly (?:fur|hair|coat)|curled fur|(?:tight|dense|loose|thick|black|gray|grey|charcoal-gray) curls)\\b",
      Pattern.CASE_INSENSITIVE);
  private static final Pattern DARK = Pattern.compile(
      "\\b(?:black|charcoal(?:-gray|-grey)?|dark (?:gray|grey|brown|black))(?: and (?:black|charcoal(?:-gray|-grey)?|dark (?:gray|grey|brown|black)))?(?: (?:dense|thick|short|long|curly|wavy|smooth|soft|shiny|silky))* (?:coat|fur|hair|curls)\\b",
      Pattern.CASE_INSENSITIVE);
  private static final Pattern NEGATIVE = Pattern.compile("\\b(?:no|not|without|rather than|instead of|non-curly)\\b",
      Pattern.CASE_INSENSITIVE);

  static List<Item> select(String condition, List<Item> candidates) {
    if (condition == null)
      return null;
    String key = condition.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ").replaceFirst("[.!]$", "");
    boolean curly = List
        .of("curly fur", "curly coat", "curly hair", "dark color and curly fur", "dark color and curly coat")
        .contains(key);
    boolean dark = List.of("dark color", "dark coat", "dark color and curly fur", "dark color and curly coat")
        .contains(key);
    if (!curly && !dark)
      return null;
    List<Item> result = new ArrayList<>();
    for (Item item : candidates) {
      String body = item.getDetailDescription();
      if (body == null || body.isBlank())
        continue;
      String curlyEvidence = curly ? evidence(body, CURLS) : null;
      String darkEvidence = dark ? evidence(body, DARK) : null;
      if (curly && curlyEvidence == null) {
        String contrary = evidence(body, Pattern
            .compile("\\b(?:straight (?:fur|hair|coat)|(?:fur|hair|coat) is straight)\\b", Pattern.CASE_INSENSITIVE));
        if (contrary != null) {
          item.setSearchMatchStatus("MISMATCH");
          item.setSearchReason("The recorded item description indicates a straight coat.");
          item.setSearchEvidence(
              List.of(new Item.SearchEvidence("Catalog item appearance (image-derived)", "", contrary)));
        }
      }
      if ((curly && curlyEvidence == null) || (dark && darkEvidence == null))
        continue;
      List<Item.SearchEvidence> refs = new ArrayList<>();
      if (curly)
        refs.add(new Item.SearchEvidence("Catalog item appearance (image-derived)", "", curlyEvidence));
      if (dark && !java.util.Objects.equals(curlyEvidence, darkEvidence))
        refs.add(new Item.SearchEvidence("Catalog item appearance (image-derived)", "", darkEvidence));
      item.setSearchReason(
          "Matching coat appearance is recorded in this item's image-derived catalog description; not independently verified.");
      item.setSearchEvidence(refs);
      result.add(item);
    }
    return result;
  }

  private static String evidence(String body, Pattern pattern) {
    for (String sentence : body.split("(?<=[.!?])\\s+")) {
      if (!NEGATIVE.matcher(sentence).find() && pattern.matcher(sentence).find())
        return sentence;
    }
    return null;
  }
}
