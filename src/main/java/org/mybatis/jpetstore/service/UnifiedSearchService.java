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

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.Product;
import org.mybatis.jpetstore.domain.SearchConditions;
import org.mybatis.jpetstore.domain.SearchPlan;
import org.mybatis.jpetstore.mapper.ItemMapper;
import org.mybatis.jpetstore.mapper.SearchCatalogMapper;
import org.springframework.stereotype.Service;

@Service
public class UnifiedSearchService {
  private final ItemMapper items;
  private final SearchCatalogMapper catalog;
  private final AiService ai;
  private final RagSearchService rag;
  private final SearchDiagnostics diagnostics;
  private final ObjectMapper json = new ObjectMapper();
  private static final Map<String, String> CATEGORIES = Map.ofEntries(Map.entry("dog", "DOGS"),
      Map.entry("dogs", "DOGS"), Map.entry("개", "DOGS"), Map.entry("강아지", "DOGS"), Map.entry("cat", "CATS"),
      Map.entry("cats", "CATS"), Map.entry("고양이", "CATS"), Map.entry("bird", "BIRDS"), Map.entry("birds", "BIRDS"),
      Map.entry("새", "BIRDS"), Map.entry("fish", "FISH"), Map.entry("물고기", "FISH"), Map.entry("reptile", "REPTILES"),
      Map.entry("reptiles", "REPTILES"), Map.entry("파충류", "REPTILES"), Map.entry("small pets", "SMALLPETS"),
      Map.entry("smallpets", "SMALLPETS"), Map.entry("소동물", "SMALLPETS"));
  private static final Map<String, Set<String>> ENUMS = Map.of("CATEGORY",
      Set.of("DOGS", "CATS", "BIRDS", "FISH", "REPTILES", "SMALLPETS"), "COLOR",
      Set.of("WHITE", "BLACK", "GRAY", "BROWN", "CREAM", "GOLD", "ORANGE", "RED", "YELLOW", "GREEN", "BLUE", "PURPLE",
          "PINK", "BEIGE", "SILVER", "TAN", "OTHER"),
      "PATTERN", Set.of("SOLID", "BICOLOR", "TRICOLOR", "STRIPED", "SPOTTED", "PATCHED", "MOTTLED", "OTHER"),
      "SIZE_TYPE", Set.of("SMALL", "MEDIUM", "LARGE", "VARIABLE"), "ESTIMATED_AGE_STAGE", Set.of("ADULT", "JUVENILE"),
      "ACTIVITY_LEVEL", Set.of("LOW", "MEDIUM", "HIGH"), "CARE_LEVEL", Set.of("EASY", "MODERATE", "HARD"));

  public UnifiedSearchService(ItemMapper items, SearchCatalogMapper catalog, AiService ai, RagSearchService rag,
      SearchDiagnostics diagnostics) {
    this.items = items;
    this.catalog = catalog;
    this.ai = ai;
    this.rag = rag;
    this.diagnostics = diagnostics;
  }

  public static class Result {
    private final List<Item> items;
    private final String traceId, error;

    Result(List<Item> items, String traceId, String error) {
      this.items = items;
      this.traceId = traceId;
      this.error = error;
    }

    public List<Item> getItems() {
      return items;
    }

    public String getTraceId() {
      return traceId;
    }

    public String getError() {
      return error;
    }
  }

  public Result search(String input) {
    SearchDiagnostics.Trace trace = new SearchDiagnostics.Trace(input);
    try {
      if (input == null || input.isBlank() || input.length() > 1000) {
        trace.status = "INVALID_INPUT";
        return new Result(List.of(), trace.id, "Enter a pet search of 1 to 1000 characters.");
      }
      String query = input.trim();
      List<Product> products = catalog.getSearchProducts();
      SearchPlan plan = localPlan(query, products, trace);
      String exactItem = null;
      if (plan == null) {
        exactItem = catalog.getSearchItemIds().stream().filter(id -> id.equalsIgnoreCase(query)).findFirst()
            .orElse(null);
        if (exactItem != null) {
          plan = plan(group());
          trace.route = "EXACT_ITEM";
        }
      }
      if (plan == null) {
        trace.route = "AI_GROUPED";
        trace.apiCalls++;
        String response = ai.extractSearchPlan(json.writeValueAsString(Map.of("query", query, "products", products)));
        trace.add("EXTRACTED_PLAN", SearchDiagnostics.redact(response));
        plan = json.readValue(response, SearchPlan.class);
      }
      validate(plan);
      if (!plan.unsupportedConditions.isEmpty()) {
        trace.add("UNSUPPORTED", plan.unsupportedConditions);
        trace.status = "UNSUPPORTED";
        return new Result(List.of(), trace.id,
            "This request contains conditions the catalog cannot support. Please rephrase or remove them.");
      }
      preserveSingleExplicitCategory(query, plan, trace);
      trace.add("EFFECTIVE_PLAN", json.readTree(json.writeValueAsString(plan)));
      LinkedHashMap<String, Item> union = new LinkedHashMap<>();
      int groupIndex = 0;
      for (SearchConditions group : plan.groups) {
        groupIndex++;
        List<Item> candidates = items.searchItemListByAi(group);
        if (exactItem != null) {
          String id = exactItem;
          candidates = candidates.stream().filter(i -> id.equals(i.getItemId())).toList();
        }
        trace.add("GROUP_" + groupIndex + "_DB",
            Map.of("count", candidates.size(), "itemIds", candidates.stream().map(Item::getItemId).toList()));
        // Each branch keeps its own residual requirements; one branch must not veto another.
        List<Item> matches = rag.select(query, group.remainingConditions, candidates, trace, groupIndex);
        for (Item item : matches) {
          union.putIfAbsent(item.getItemId(), item);
        }
      }
      trace.resultCount = union.size();
      trace.status = union.isEmpty() ? "NO_MATCH" : "OK";
      trace.add("FINAL_ITEM_IDS", new ArrayList<>(union.keySet()));
      return new Result(new ArrayList<>(union.values()), trace.id, null);
    } catch (Exception e) {
      trace.status = "ERROR";
      trace.add("ERROR",
          Map.of("type", e.getClass().getSimpleName(), "reason",
              e instanceof InvalidPlanException ? "Invalid or contradictory search plan; no broad fallback performed."
                  : "Search stage failed. Credentials and upstream error messages are not recorded."));
      return new Result(List.of(), trace.id,
          e instanceof InvalidPlanException
              ? "The search conditions could not be interpreted reliably. Please rephrase your request."
              : "Search is temporarily unavailable. Check the local search diagnostics and server API configuration.");
    } finally {
      diagnostics.finish(trace);
    }
  }

  private SearchPlan localPlan(String query, List<Product> products, SearchDiagnostics.Trace trace) {
    String normalized = query.toLowerCase(Locale.ROOT).trim().replaceAll("\\s+", " ");
    String category = CATEGORIES.get(normalized);
    if (category != null) {
      trace.route = "EXACT_CATEGORY";
      return plan(group(condition("CATEGORY", category)));
    }
    if (Set.of("pets", "all pets").contains(normalized)) {
      trace.route = "ALL_PETS";
      return plan(group());
    }
    for (Product p : products) {
      if (p.getName().equalsIgnoreCase(query) || p.getProductId().equalsIgnoreCase(query)) {
        trace.route = "EXACT_PRODUCT";
        return plan(group(condition("BREED_OR_SPECIES_NAME", p.getName())));
      }
    }
    // A deliberately complete small grammar; any extra words fall through to AI instead of being discarded.
    var match = Pattern.compile(
        "^(dogs?|cats?|birds?) (?:without|excluding|with no) ([a-z]+(?: (?:or|and) [a-z]+)*)(?: (?:fur|feathers|coats?))?$",
        Pattern.CASE_INSENSITIVE).matcher(normalized);
    if (match.matches()) {
      String[] colors = match.group(2).toUpperCase(Locale.ROOT).split(" (?:OR|AND) ");
      if (java.util.Arrays.stream(colors).allMatch(ENUMS.get("COLOR")::contains)) {
        SearchConditions g = group(condition("CATEGORY", CATEGORIES.get(match.group(1))));
        // "without white and cream" is ambiguous (neither vs not both); let AI retain the intended grouping.
        if (match.group(2).contains(" and ")) {
          return null;
        }
        g.exclude = List.of(condition("COLOR", colors));
        trace.route = "LOCAL_COLOR_EXCLUSION";
        return plan(g);
      }
    }
    return null;
  }

  private static SearchConditions group(SearchConditions.AttributeCondition... include) {
    SearchConditions g = new SearchConditions();
    g.include = new ArrayList<>(List.of(include));
    g.exclude = List.of();
    g.price = List.of();
    return g;
  }

  private static SearchConditions.AttributeCondition condition(String field, String... values) {
    var c = new SearchConditions.AttributeCondition();
    c.field = field;
    c.values = List.of(values);
    return c;
  }

  private static SearchPlan plan(SearchConditions group) {
    SearchPlan p = new SearchPlan();
    p.groups = List.of(group);
    p.unsupportedConditions = List.of();
    return p;
  }

  private static void validate(SearchPlan plan) {
    if (plan == null || plan.groups == null || plan.unsupportedConditions == null || plan.groups.size() > 8
        || (plan.groups.isEmpty() && plan.unsupportedConditions.isEmpty())) {
      throw new InvalidPlanException();
    }
    for (SearchConditions g : plan.groups) {
      if (g == null || g.include == null || g.exclude == null || g.price == null
          || g.include.size() + g.exclude.size() > 16 || g.price.size() > 8) {
        throw new InvalidPlanException();
      }
      List<SearchConditions.AttributeCondition> all = new ArrayList<>(g.include);
      all.addAll(g.exclude);
      for (var c : all) {
        if (c == null || c.field == null || c.values == null || c.values.isEmpty() || c.values.size() > 20) {
          throw new InvalidPlanException();
        }
        if (!"BREED_OR_SPECIES_NAME".equals(c.field) && !ENUMS.containsKey(c.field)) {
          throw new InvalidPlanException();
        }
        for (String value : c.values) {
          if (value == null || value.isBlank() || value.length() > 150
              || (ENUMS.containsKey(c.field) && !ENUMS.get(c.field).contains(value))) {
            throw new InvalidPlanException();
          }
        }
      }
      for (var p : g.price) {
        if (p == null || p.operator == null || !Set.of("GT", "GTE", "LT", "LTE", "EQ").contains(p.operator)
            || p.value == null || p.value.signum() < 0) {
          throw new InvalidPlanException();
        }
      }
      if (g.remainingConditions != null && g.remainingConditions.length() > 2000) {
        throw new InvalidPlanException();
      }
    }
  }

  private static void preserveSingleExplicitCategory(String query, SearchPlan plan, SearchDiagnostics.Trace trace) {
    // Guard only unambiguous positive English category mentions. Never infer categories from negated mentions.
    var matcher = Pattern.compile("(?i)\\b(dogs?|cats?|birds?|fish|reptiles?)\\b").matcher(query);
    Set<String> found = new LinkedHashSet<>();
    int first = -1;
    while (matcher.find()) {
      found.add(CATEGORIES.get(matcher.group().toLowerCase(Locale.ROOT)));
      if (first < 0) {
        first = matcher.start();
      }
    }
    if (found.size() != 1 || (plan.groups.size() > 1 && Pattern.compile("(?i)\\bor\\b").matcher(query).find())) {
      return;
    }
    String prefix = query.substring(0, first).toLowerCase(Locale.ROOT);
    if (Pattern.compile("\\b(no|not|without|except|excluding|don't|avoid|unlike)\\b").matcher(prefix).find()) {
      return;
    }
    // A mention such as "pets that can live with dogs" is not a request FOR dogs.
    String targetPrefix = prefix.trim()
        .replaceFirst("^(?:please\\s+)?(?:(?:find|show|give)\\s+me(?:\\s+|$)|i\\s+(?:want|need)(?:\\s+|$))?", "");
    Set<String> modifiers = Set.of("a", "an", "some", "the", "short", "long", "curly", "fur", "coat", "haired",
        "coated", "small", "large", "big", "quiet", "active", "white", "black", "brown", "cream", "green", "blue",
        "red", "yellow", "gray", "gold");
    if (!targetPrefix.isBlank()
        && java.util.Arrays.stream(targetPrefix.split("[\\s-]+")).anyMatch(word -> !modifiers.contains(word))) {
      return;
    }
    var target = Pattern.compile("(?i)\\b(dogs?|cats?|birds?|fish|reptiles?)\\b").matcher(query);
    if (target.find()
        && Pattern.compile("(?i)^[- ](?:friendly|compatible|safe)\\b").matcher(query.substring(target.end())).find()) {
      return;
    }
    String category = found.iterator().next();
    for (SearchConditions g : plan.groups) {
      boolean present = false;
      for (var c : g.include) {
        if ("CATEGORY".equals(c.field)) {
          if (!c.values.equals(List.of(category))) {
            throw new InvalidPlanException();
          }
          present = true;
        }
      }
      if (!present) {
        var fixed = new ArrayList<>(g.include);
        fixed.add(condition("CATEGORY", category));
        g.include = fixed;
        trace.add("CATEGORY_GUARD", "Restored explicit category " + category + " omitted by extraction.");
      }
    }
  }

  private static class InvalidPlanException extends RuntimeException {
    private static final long serialVersionUID = 1L;
  }
}
