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
  private static final String SIZE = "small|medium|large";
  private static final List<String> SIZE_ORDER = List.of("SMALL", "MEDIUM", "LARGE");
  private static final String LOW_ACTIVITY = "calm|relaxed|laid-back";
  private static final Pattern SUBJECTIVE_PREFIX = Pattern.compile(
      "^(?:a |an )?(?:(?:cute|adorable|pretty|beautiful|handsome|friendly|affectionate|gentle|playful|sociable|"
          + LOW_ACTIVITY + ") )+");
  private static final Pattern MAIN = Pattern.compile("^(?:a |an )?(?:(" + SIZE + ")(?: (?:to|through) (" + SIZE
      + "))?(?:[ -]sized)? )?(" + ANIMAL + "|pets?)(?: with ((?:" + COLOR + ")(?: or (?:" + COLOR
      + "))*) (fur|coats?|feathers|color|colour))?(?: with (curly fur|curly coat|curly hair))?$");
  private static final Pattern DARK = Pattern.compile(
      "^(?:a |an )?dark(?: color| colored| coloured)? (" + ANIMAL + ") with (?:curly fur|curly coat|curly hair)$");
  private static final Pattern CURLY = Pattern
      .compile("^(?:a |an )?(?:(" + COLOR + ") )?(" + ANIMAL + ") with (?:curly fur|curly coat|curly hair)$");
  private static final Pattern SORT = Pattern
      .compile(",?\\s+(?:sort |show me |show )(" + COLOR + ")(?: one| ones| (" + ANIMAL + "))? first$");
  private static final Pattern REQUEST_START = Pattern.compile(
      "^(?:please )?(?:find me |find |show me |show |recommend me |recommend |suggest me |suggest |i'm looking for |i am looking for )");
  private static final Pattern CARE = Pattern.compile(
      "(?:,? (?:and|but))? (?:(?:that )?(?:is|are) )?(easy|moderately difficult|difficult|hard) to (?:care for|look after)$");
  private static final Pattern COLOR_EXCLUSION = Pattern
      .compile("(?:,? (?:and|but))? (?:not |without |excluding )((?:" + COLOR + ")(?:[- ]colou?red)?" + "(?: or (?:"
          + COLOR + ")(?:[- ]colou?red)?)*)" + "(?: (?:fur|coats?|feathers))?$");
  private static final Pattern PREFER = Pattern.compile("(?:,?\\s+and|,)?\\s+(?:i )?prefer (?:a |an )?(" + COLOR
      + "|curly|" + LOW_ACTIVITY + ")(?: one| ones| fur| coat)?$");
  private static final Map<String, String> CATEGORY = Map.ofEntries(Map.entry("dog", "DOGS"), Map.entry("dogs", "DOGS"),
      Map.entry("cat", "CATS"), Map.entry("cats", "CATS"), Map.entry("bird", "BIRDS"), Map.entry("birds", "BIRDS"),
      Map.entry("fish", "FISH"), Map.entry("reptile", "REPTILES"), Map.entry("reptiles", "REPTILES"));

  static SearchPlan parse(String input) {
    String text = REQUEST_START
        .matcher(input.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ").replaceFirst("[.!?]$", ""))
        .replaceFirst("");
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
      else if (prefer.group(1).matches(LOW_ACTIVITY))
        g.preferences = List.of(attr("ACTIVITY_LEVEL", "LOW"));
      else
        g.preferences = List.of(attr("COLOR", color(prefer.group(1))));
      text = text.substring(0, prefer.start()).trim();
    }
    // Consume only recognized suffix clauses. An unrecognized remainder still falls through to AI.
    var exclusion = COLOR_EXCLUSION.matcher(text);
    if (exclusion.find()) {
      var colors = java.util.Arrays.stream(exclusion.group(1).split(" or "))
          .map(value -> value.replaceFirst("[- ]colou?red$", "")).map(SearchIntentPolicy::color).toArray(String[]::new);
      g.exclude = List.of(attr("COLOR", colors));
      text = text.substring(0, exclusion.start()).trim();
    }
    var care = CARE.matcher(text);
    if (care.find()) {
      g.remainingConditions = care.group(1) + " to care for";
      text = text.substring(0, care.start()).trim();
    }
    var dark = DARK.matcher(text);
    if (dark.matches()) {
      if (sortCategory != null && !sortCategory.equals(CATEGORY.get(dark.group(1))))
        return null;
      g.include.add(attr("CATEGORY", CATEGORY.get(dark.group(1))));
      appendRequirement(g, "dark color and curly fur");
      return plan;
    }
    var curly = CURLY.matcher(text);
    if (curly.matches()) {
      if (sortCategory != null && !sortCategory.equals(CATEGORY.get(curly.group(2))))
        return null;
      g.include.add(attr("CATEGORY", CATEGORY.get(curly.group(2))));
      if (curly.group(1) != null)
        g.include.add(attr("COLOR", color(curly.group(1))));
      appendRequirement(g, "curly fur");
      return plan;
    }
    var subjective = SUBJECTIVE_PREFIX.matcher(text);
    boolean hasSubjectivePrefix = subjective.find();
    // A subjective adjective supplies no catalog predicate on its own.
    var m = MAIN.matcher(hasSubjectivePrefix ? text.substring(subjective.end()) : text);
    if (!m.matches())
      return null;
    if (sortCategory != null && !sortCategory.equals(CATEGORY.get(m.group(3))))
      return null;
    if (!hasSubjectivePrefix && m.group(1) == null && m.group(4) == null && m.group(6) == null && plan.sort.isEmpty()
        && "NONE".equals(plan.priceSort) && g.preferences.isEmpty() && g.preferredConditions.isEmpty()
        && g.remainingConditions == null && g.exclude.isEmpty())
      return null;
    String category = CATEGORY.get(m.group(3));
    if (category != null) {
      g.include.add(attr("CATEGORY", category));
    } else if ("feathers".equals(m.group(5))) {
      g.include.add(attr("CATEGORY", "BIRDS"));
    } else if ("fur".equals(m.group(5)) || m.group(6) != null) {
      g.include.add(attr("CATEGORY", "DOGS", "CATS", "SMALLPETS"));
    }
    if (m.group(1) != null) {
      int start = SIZE_ORDER.indexOf(m.group(1).toUpperCase(Locale.ROOT));
      int end = m.group(2) == null ? start : SIZE_ORDER.indexOf(m.group(2).toUpperCase(Locale.ROOT));
      if (end < start)
        return null;
      g.include.add(attr("SIZE_TYPE", SIZE_ORDER.subList(start, end + 1).toArray(String[]::new)));
    }
    if (m.group(4) != null)
      g.include.add(attr("COLOR",
          java.util.Arrays.stream(m.group(4).split(" or ")).map(SearchIntentPolicy::color).toArray(String[]::new)));
    if (m.group(6) != null)
      appendRequirement(g, "curly fur");
    if (hasSubjectivePrefix) {
      var cues = new ArrayList<>(g.preferredConditions);
      boolean requiresLowActivity = false;
      for (String word : subjective.group().trim().split(" ")) {
        requiresLowActivity |= word.matches(LOW_ACTIVITY);
        String cue = "cute".equals(word) || "adorable".equals(word) ? "round face" : word;
        if (RagSearchService.hasRecordedPreference(cue) && !cues.contains(cue))
          cues.add(cue);
      }
      g.preferredConditions = cues;
      if (requiresLowActivity)
        g.include.add(attr("ACTIVITY_LEVEL", "LOW"));
    }
    return plan;
  }

  private static void appendRequirement(SearchConditions group, String requirement) {
    group.remainingConditions = group.remainingConditions == null ? requirement
        : group.remainingConditions + " and " + requirement;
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
