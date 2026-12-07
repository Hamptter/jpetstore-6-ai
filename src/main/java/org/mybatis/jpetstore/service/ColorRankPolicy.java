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

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.mybatis.jpetstore.domain.Item;

final class ColorRankPolicy {
  private static final Set<String> COLORS = Set.of("WHITE", "BLACK", "GRAY", "BROWN", "CREAM", "GOLD", "ORANGE", "RED",
      "YELLOW", "GREEN", "BLUE", "PURPLE", "PINK", "BEIGE", "SILVER", "TAN", "OTHER");

  static int score(Item item, List<String> wanted, boolean exact) {
    String label = item.getAttribute1();
    if (label == null)
      return exact ? 100 : 0;
    var recorded = Arrays.stream(label.split(";", 2)[0].split("/"))
        .map(s -> s.trim().toUpperCase(Locale.ROOT).replace("GREY", "GRAY")).filter(COLORS::contains).distinct()
        .toList();
    if (recorded.isEmpty())
      return exact ? 100 : 0;
    int sum = 0;
    for (String color : recorded) {
      int best = 0;
      for (String target : wanted)
        best = Math.max(best, similarity(color, target));
      sum += best;
    }
    int estimate = sum / recorded.size();
    // The first coat description sometimes distinguishes the main coat from later markings.
    // This is a conservative language heuristic, not a measured pixel fraction.
    String description = item.getDetailDescription();
    if (description != null) {
      var main = java.util.regex.Pattern.compile("(?i)\\b(?:has|have)\\s+([^.!?;]{1,80}?)\\b(?:fur|coat|hair)\\b")
          .matcher(description.split("[.!?]", 2)[0]);
      if (main.find()) {
        String phrase = main.group(1).toUpperCase(Locale.ROOT).replace("GREY", "GRAY");
        var primary = recorded.stream()
            .filter(c -> java.util.regex.Pattern.compile("\\b" + c + "\\b").matcher(phrase).find()).toList();
        if (!primary.isEmpty()) {
          int primarySum = 0;
          for (String c : primary) {
            int best = 0;
            for (String target : wanted)
              best = Math.max(best, similarity(c, target));
            primarySum += best;
          }
          estimate = (estimate + 2 * (primarySum / primary.size())) / 3;
        }
      }
    }
    return exact ? Math.max(1, estimate) : Math.min(60, estimate);
  }

  private static int similarity(String a, String b) {
    if (a.equals(b))
      return 100;
    if (pair(a, b, "WHITE", "CREAM"))
      return 65;
    if (pair(a, b, "WHITE", "BEIGE") || pair(a, b, "WHITE", "SILVER"))
      return 35;
    if (pair(a, b, "GRAY", "SILVER") || pair(a, b, "BROWN", "TAN") || pair(a, b, "CREAM", "BEIGE"))
      return 65;
    if (pair(a, b, "BLACK", "GRAY") || pair(a, b, "GOLD", "YELLOW") || pair(a, b, "ORANGE", "GOLD"))
      return 30;
    return 0;
  }

  private static boolean pair(String a, String b, String x, String y) {
    return (a.equals(x) && b.equals(y)) || (a.equals(y) && b.equals(x));
  }
}
