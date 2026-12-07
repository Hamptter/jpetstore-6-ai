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
import java.util.Map;
import java.util.regex.Pattern;

import org.mybatis.jpetstore.domain.SearchConditions;
import org.mybatis.jpetstore.domain.SearchPlan;

/** A narrow, whole-query grammar. Unrecognized or ambiguous clauses fall through to AI. */
final class SearchIntentPolicy {
  private static final String COLOR = "white|black|gray|grey|brown|cream|gold|orange|red|yellow|green|blue|purple|pink|beige|silver|tan";
  private static final String ANIMAL = "dogs?|cats?|birds?|fish|reptiles?";
  private static final Pattern MAIN = Pattern.compile(
      "^(?:a |an )?(?:(small to medium|small|medium|large)(?:[ -]sized)? )?(" + ANIMAL + ")(?: with ((?:" + COLOR
          + ")(?: or (?:" + COLOR + "))*) (?:fur|coat|feathers))?(?: with (curly fur|curly coat|curly hair))?$");
  private static final Pattern DARK = Pattern.compile(
      "^(?:a |an )?dark(?: color| colored| coloured)? (" + ANIMAL + ") with (?:curly fur|curly coat|curly hair)$");
  private static final Pattern CURLY = Pattern
      .compile("^(?:a |an )?(?:(" + COLOR + ") )?(" + ANIMAL + ") with (?:curly fur|curly coat|curly hair)$");
  private static final Pattern SORT = Pattern
      .compile(",?\\s+(?:sort |show me |show )(" + COLOR + ")(?: one| ones| (dogs?|cats?|birds?))? first$");
  private static final Pattern PREFER = Pattern
      .compile("(?:,?\\s+and|,)?\\s+(?:i )?prefer (" + COLOR + "|curly)(?: one| ones| fur| coat)?$");
  private static final Map<String, String> CATEGORY = Map.ofEntries(Map.entry("dog", "DOGS"), Map.entry("dogs", "DOGS"),
      Map.entry("cat", "CATS"), Map.entry("cats", "CATS"), Map.entry("bird", "BIRDS"), Map.entry("birds", "BIRDS"),
      Map.entry("fish", "FISH"), Map.entry("reptile", "REPTILES"), Map.entry("reptiles", "REPTILES"));

  static SearchPlan parse(String input) {
    String text = input.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ").replaceFirst("[.!]$", "");
    SearchConditions g = new SearchConditions();
    g.include = new ArrayList<>();
    g.exclude = List.of();
    g.price = List.of();
    SearchPlan plan = new SearchPlan();
    plan.groups = List.of(g);
    plan.unsupportedConditions = List.of();
    var priceSort = Pattern.compile(
        ",?\\s+(?:sort by (?:lowest|highest) price|(?:cheapest|most expensive) first|sort by price (?:ascending|descending))$")
        .matcher(text);
    if (priceSort.find()) {
      String suffix = priceSort.group();
      plan.priceSort = suffix.contains("highest") || suffix.contains("expensive") || suffix.contains("descending")
          ? "DESC" : "ASC";
      text = text.substring(0, priceSort.start()).trim();
    }
    String sortCategory = null;
    var sort = SORT.matcher(text);
    if (sort.find()) {
      plan.sort = List.of(attr("COLOR", color(sort.group(1))));
      if (sort.group(2) != null)
        sortCategory = CATEGORY.get(sort.group(2));
      text = text.substring(0, sort.start()).trim();
    }
    var prefer = PREFER.matcher(text);
    if (prefer.find()) {
      if (prefer.group(1).equals("curly"))
        g.preferredConditions = List.of("curly fur");
      else
        g.preferences = List.of(attr("COLOR", color(prefer.group(1))));
      text = text.substring(0, prefer.start()).trim();
    }
    var dark = DARK.matcher(text);
    if (dark.matches()) {
      if (sortCategory != null && !sortCategory.equals(CATEGORY.get(dark.group(1))))
        return null;
      g.include.add(attr("CATEGORY", CATEGORY.get(dark.group(1))));
      g.remainingConditions = "dark color and curly fur";
      return plan;
    }
    var curly = CURLY.matcher(text);
    if (curly.matches()) {
      if (sortCategory != null && !sortCategory.equals(CATEGORY.get(curly.group(2))))
        return null;
      g.include.add(attr("CATEGORY", CATEGORY.get(curly.group(2))));
      if (curly.group(1) != null)
        g.include.add(attr("COLOR", color(curly.group(1))));
      g.remainingConditions = "curly fur";
      return plan;
    }
    var m = MAIN.matcher(text);
    if (!m.matches())
      return null;
    if (sortCategory != null && !sortCategory.equals(CATEGORY.get(m.group(2))))
      return null;
    if (m.group(1) == null && m.group(3) == null && m.group(4) == null && plan.sort.isEmpty()
        && "NONE".equals(plan.priceSort) && g.preferences.isEmpty() && g.preferredConditions.isEmpty())
      return null;
    g.include.add(attr("CATEGORY", CATEGORY.get(m.group(2))));
    if (m.group(1) != null) {
      g.include.add(m.group(1).equals("small to medium") ? attr("SIZE_TYPE", "SMALL", "MEDIUM")
          : attr("SIZE_TYPE", m.group(1).toUpperCase(Locale.ROOT)));
    }
    if (m.group(3) != null)
      g.include.add(attr("COLOR",
          java.util.Arrays.stream(m.group(3).split(" or ")).map(SearchIntentPolicy::color).toArray(String[]::new)));
    if (m.group(4) != null)
      g.remainingConditions = "curly fur";
    return plan;
  }

  private static String color(String s) {
    return s.equals("grey") ? "GRAY" : s.toUpperCase(Locale.ROOT);
  }

  private static SearchConditions.AttributeCondition attr(String field, String... values) {
    var c = new SearchConditions.AttributeCondition();
    c.field = field;
    c.values = List.of(values);
    return c;
  }
}
