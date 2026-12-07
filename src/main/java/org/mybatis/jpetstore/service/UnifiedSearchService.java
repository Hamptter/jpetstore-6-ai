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
  private final SearchMemo planMemo = new SearchMemo(128, java.time.Duration.ofMinutes(10));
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
    private List<Item> relatedItems = List.of();
    private final String traceId, error;

    public List<Item> getRelatedItems() {
      return relatedItems;
    }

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
      if (plan == null) {
        plan = SearchIntentPolicy.parse(query);
        if (plan != null)
          trace.route = "LOCAL_STRUCTURED_V2";
      }
      String exactItem = null;
      String memoKey = null;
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
        var catalogNames = products.stream().map(product -> Map.of("productId", product.getProductId(), "name",
            product.getName(), "categoryId", product.getCategoryId())).toList();
        String request = json.writeValueAsString(Map.of("query", query, "products", catalogNames));
        memoKey = SearchMemo.key(request);
        String response = planMemo.get(memoKey);
        if (response == null) {
          trace.apiCalls++;
          response = ai.extractSearchPlan(request);
        } else {
          trace.add("PLAN_CACHE_HIT", true);
        }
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
      LinkedHashMap<String, Item> related = new LinkedHashMap<>();
      Map<String, Integer> exactScores = new java.util.HashMap<>();
      Map<String, Integer> relatedScores = new java.util.HashMap<>();
      int groupIndex = 0;
      boolean allowRelated = allowRelated(query);
      for (SearchConditions group : plan.groups) {
        groupIndex++;
        List<Item> candidates = items.searchItemListByAi(group).stream().map(UnifiedSearchService::copyItem).toList();
        if (exactItem != null) {
          String id = exactItem;
          candidates = candidates.stream().filter(i -> id.equals(i.getItemId())).toList();
        }
        trace.add("GROUP_" + groupIndex + "_DB",
            Map.of("count", candidates.size(), "itemIds", candidates.stream().map(Item::getItemId).toList()));
        List<Item> matches;
        try {
          matches = matchRequired(query, group.remainingConditions, candidates, trace, groupIndex);
        } catch (SearchUnavailableException ex) {
          if (candidates.isEmpty() || group.remainingConditions == null || !allowRelated
              || !allowRelated(group.remainingConditions)
              || (group.include.isEmpty() && group.exclude.isEmpty() && group.price.isEmpty())) {
            throw ex;
          }
          trace.add("GROUP_" + groupIndex + "_EVIDENCE_UNAVAILABLE", true);
          matches = List.of();
        }
        Set<String> matched = matches.stream().map(Item::getItemId).collect(java.util.stream.Collectors.toSet());
        List<Item> displayed = allowRelated
            && (group.remainingConditions == null || allowRelated(group.remainingConditions)) ? candidates : matches;
        Map<String, Integer> groupScores = preferenceScores(query, group, displayed, trace, groupIndex);
        for (Item item : displayed) {
          boolean exact = matched.contains(item.getItemId());
          item.setSearchFilterSummary(filterSummary(group));
          if (exact) {
            item.setSearchMatchStatus("MATCH");
            retain(union, exactScores, item, groupScores.getOrDefault(item.getItemId(), 0));
          } else {
            if (!"MISMATCH".equals(item.getSearchMatchStatus())) {
              item.setSearchMatchStatus("UNKNOWN");
              item.setSearchReason(
                  "Recorded filters match, but the additional required condition is not established by catalog evidence.");
            }
            retain(related, relatedScores, item, groupScores.getOrDefault(item.getItemId(), 0));
          }
        }
      }
      union.keySet().forEach(related::remove);
      List<Item> ranked = new ArrayList<>(union.values());
      List<Item> alternatives = new ArrayList<>(related.values());
      List<Set<String>> priorities = new ArrayList<>();
      if (!ranked.isEmpty() || !alternatives.isEmpty()) {
        for (var c : plan.sort)
          priorities.add(attributeMatches(c));
      }
      SearchPlan finalPlan = plan;
      ranked.sort((a, b) -> compare(a, b, priorities, exactScores, finalPlan, false));
      alternatives.sort((a, b) -> compare(a, b, priorities, relatedScores, finalPlan, true));
      annotateSort(ranked, finalPlan, priorities);
      annotateSort(alternatives, finalPlan, priorities);
      trace.resultCount = ranked.size();
      trace.status = ranked.isEmpty() ? "NO_MATCH" : "OK";
      trace.add("PREFERENCE_SCORES", exactScores);
      trace.add("RELATED_ITEM_IDS", alternatives.stream().map(Item::getItemId).toList());
      trace.add("FINAL_ITEM_IDS", ranked.stream().map(Item::getItemId).toList());
      if (memoKey != null && planMemo.get(memoKey) == null)
        planMemo.put(memoKey, json.writeValueAsString(plan));
      Result result = new Result(ranked, trace.id, null);
      result.relatedItems = alternatives;
      return result;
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

  private List<Item> matchRequired(String query, String condition, List<Item> candidates, SearchDiagnostics.Trace trace,
      int groupIndex) {
    if (!candidates.isEmpty() && condition != null) {
      String level = switch (condition) {
        case "easy to care for" -> "EASY";
        case "moderately difficult to care for" -> "MODERATE";
        case "hard to care for", "difficult to care for" -> "HARD";
        default -> null;
      };
      if (level != null) {
        Set<String> recorded = attributeMatches(condition("CARE_LEVEL", level));
        List<Item> exact = candidates.stream().filter(item -> recorded.contains(item.getItemId())).toList();
        if (!exact.isEmpty()) {
          trace.add("GROUP_" + groupIndex + "_CATALOG_CARE_LEVEL", level);
          return exact;
        }
      }
    }
    List<Item> local = ItemAppearancePolicy.select(condition, candidates);
    if (local != null) {
      trace.add("GROUP_" + groupIndex + "_ITEM_EVIDENCE", local.stream().map(Item::getItemId).toList());
      return local;
    }
    return rag.select(query, condition, candidates, trace, groupIndex);
  }

  private Set<String> attributeMatches(SearchConditions.AttributeCondition c) {
    return items.searchItemListByAi(group(c)).stream().map(Item::getItemId)
        .collect(java.util.stream.Collectors.toSet());
  }

  private Map<String, Integer> preferenceScores(String query, SearchConditions g, List<Item> matches,
      SearchDiagnostics.Trace trace, int groupIndex) {
    Map<String, Integer> scores = new java.util.HashMap<>();
    Map<String, List<String>> notes = new java.util.HashMap<>();
    if (matches.isEmpty())
      return scores;
    for (var c : g.preferences) {
      Set<String> ids = attributeMatches(c);
      for (Item item : matches) {
        boolean exact = ids.contains(item.getItemId());
        int score = "COLOR".equals(c.field) ? ColorRankPolicy.score(item, c.values, exact) : exact ? 100 : 0;
        scores.merge(item.getItemId(), score, Integer::sum);
        notes.computeIfAbsent(item.getItemId(), k -> new ArrayList<>())
            .add(c.field + " " + c.values + ": "
                + (exact ? "recorded match" : score > 0 ? "similar recorded color" : "not recorded")
                + ("COLOR".equals(c.field) ? " (catalog color score " + score + "/100)" : ""));
      }
    }
    for (String condition : g.preferredConditions) {
      List<Item> copies = matches.stream().map(UnifiedSearchService::copyItem).toList();
      Set<String> ids = Set.of();
      boolean available = true;
      try {
        List<Item> supported = RagSearchService.hasRecordedPreference(condition)
            ? rag.withRecordedPreference(condition, copies)
            : matchRequired(query, condition, copies, trace, groupIndex);
        ids = supported.stream().map(Item::getItemId).collect(java.util.stream.Collectors.toSet());
      } catch (SearchUnavailableException ex) {
        available = false;
        trace.add("PREFERENCE_EVALUATION_UNAVAILABLE", groupIndex);
      }
      for (Item item : matches) {
        boolean hit = ids.contains(item.getItemId());
        if (hit)
          scores.merge(item.getItemId(), 100, Integer::sum);
        notes.computeIfAbsent(item.getItemId(), k -> new ArrayList<>()).add(condition + ": "
            + (hit ? "supported" : available ? "not established by catalog evidence" : "evaluation unavailable"));
      }
    }
    for (Item item : matches) {
      List<String> n = notes.get(item.getItemId());
      if (n != null)
        item.setSearchPreferenceSummary(String.join("; ", n));
    }
    return scores;
  }

  private static boolean allowRelated(String query) {
    // Do not display relaxed candidates for requests containing explicit negative language.
    // SQL exclusions remain mandatory for all other requests as well.
    return !Pattern.compile(
        "(?i)\\b(?:no|not|never|without|except|excluding|exclude|avoid|don.t|cannot|can.t|mustn.t|non)\\b|제외|싫|없는|않|아닌|금지")
        .matcher(query).find();
  }

  private static void retain(Map<String, Item> target, Map<String, Integer> scores, Item item, int score) {
    String id = item.getItemId();
    Item previous = target.get(id);
    int old = scores.getOrDefault(id, -1);
    if (previous == null
        || ("MISMATCH".equals(previous.getSearchMatchStatus()) && "UNKNOWN".equals(item.getSearchMatchStatus()))
        || (java.util.Objects.equals(previous.getSearchMatchStatus(), item.getSearchMatchStatus()) && score > old)) {
      target.put(id, item);
      scores.put(id, score);
    }
  }

  private static int compare(Item a, Item b, List<Set<String>> priorities, Map<String, Integer> scores, SearchPlan plan,
      boolean related) {
    if (!"NONE".equals(plan.priceSort)) {
      int cmp = java.util.Comparator.nullsLast(java.util.Comparator.<java.math.BigDecimal>naturalOrder())
          .compare(a.getListPrice(), b.getListPrice());
      if (cmp != 0)
        return "DESC".equals(plan.priceSort) && a.getListPrice() != null && b.getListPrice() != null ? -cmp : cmp;
    }
    for (int i = 0; i < priorities.size(); i++) {
      var c = plan.sort.get(i);
      boolean am = priorities.get(i).contains(a.getItemId()), bm = priorities.get(i).contains(b.getItemId());
      int cmp = Boolean.compare(bm, am);
      if (cmp != 0)
        return cmp;
      if ("COLOR".equals(c.field)) {
        cmp = Integer.compare(ColorRankPolicy.score(b, c.values, bm), ColorRankPolicy.score(a, c.values, am));
        if (cmp != 0)
          return cmp;
      }
    }
    if (related) {
      int cmp = Boolean.compare("MISMATCH".equals(a.getSearchMatchStatus()),
          "MISMATCH".equals(b.getSearchMatchStatus()));
      if (cmp != 0)
        return cmp;
    }
    int cmp = Integer.compare(scores.getOrDefault(b.getItemId(), 0), scores.getOrDefault(a.getItemId(), 0));
    return cmp != 0 ? cmp : a.getItemId().compareTo(b.getItemId());
  }

  private static void annotateSort(List<Item> items, SearchPlan plan, List<Set<String>> priorities) {
    for (Item item : items) {
      List<String> notes = new ArrayList<>();
      if (item.getSearchPreferenceSummary() != null)
        notes.add(item.getSearchPreferenceSummary());
      if (!"NONE".equals(plan.priceSort))
        notes.add("Price sort: " + plan.priceSort);
      for (int i = 0; i < priorities.size(); i++) {
        var condition = plan.sort.get(i);
        boolean exact = priorities.get(i).contains(item.getItemId());
        notes.add("Sort " + condition.field + " " + condition.values + ": "
            + (exact ? "recorded match" : "not an exact match") + ("COLOR".equals(condition.field)
                ? " (catalog color score " + ColorRankPolicy.score(item, condition.values, exact) + "/100)" : ""));
      }
      if (!notes.isEmpty())
        item.setSearchPreferenceSummary(String.join("; ", notes));
    }
  }

  private static String filterSummary(SearchConditions group) {
    List<String> parts = new ArrayList<>();
    for (var c : group.include)
      parts.add(c.field + " " + c.values);
    for (var c : group.exclude)
      parts.add("Exclude " + c.field + " " + c.values);
    for (var c : group.price)
      parts.add("Price " + c.operator + " " + c.value);
    if (group.remainingConditions != null && !group.remainingConditions.isBlank())
      parts.add("Additional requirement: " + group.remainingConditions);
    return String.join("; ", parts);
  }

  // MyBatis can reuse the same Item across OR groups or repeated statements. Keep evaluation metadata request-local.
  private static Item copyItem(Item i) {
    Item c = new Item();
    c.setItemId(i.getItemId());
    c.setProduct(i.getProduct());
    c.setListPrice(i.getListPrice());
    c.setUnitCost(i.getUnitCost());
    c.setSupplierId(i.getSupplierId());
    c.setStatus(i.getStatus());
    c.setAttribute1(i.getAttribute1());
    c.setAttribute2(i.getAttribute2());
    c.setAttribute3(i.getAttribute3());
    c.setAttribute4(i.getAttribute4());
    c.setAttribute5(i.getAttribute5());
    c.setQuantity(i.getQuantity());
    c.setImagePath(i.getImagePath());
    c.setDetailDescription(i.getDetailDescription());
    c.setEstimatedAgeStage(i.getEstimatedAgeStage());
    return c;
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
    String reptileFamily = switch (normalized) {
      case "snake", "snakes" -> "snake|python|boa|viper|cobra|anaconda";
      case "lizard", "lizards" -> "lizard|gecko|bearded dragon|iguana|chameleon|skink";
      case "turtle", "turtles", "tortoise", "tortoises" -> "turtle|tortoise";
      default -> null;
    };
    if (reptileFamily != null) {
      String[] species = products.stream().filter(p -> "REPTILES".equals(p.getCategoryId())).map(Product::getName)
          .filter(name -> name.toLowerCase(Locale.ROOT).matches(".*(?:" + reptileFamily + ")s?\\b.*"))
          .toArray(String[]::new);
      if (species.length > 0) {
        trace.route = "LOCAL_SPECIES_ALIAS";
        return plan(group(condition("CATEGORY", "REPTILES"), condition("BREED_OR_SPECIES_NAME", species)));
      }
    }
    if (normalized.length() >= 3 && normalized.matches("[a-z]+(?: [a-z]+)*")) {
      Pattern nameFragment = Pattern.compile("\\b" + Pattern.quote(normalized), Pattern.CASE_INSENSITIVE);
      String[] matchingNames = products.stream().map(Product::getName).filter(name -> nameFragment.matcher(name).find())
          .distinct().toArray(String[]::new);
      if (matchingNames.length > 0 && matchingNames.length <= 20) {
        trace.route = "LOCAL_PRODUCT_FRAGMENT";
        return plan(group(condition("BREED_OR_SPECIES_NAME", matchingNames)));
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
    if (plan.sort == null || plan.sort.size() > 8)
      throw new InvalidPlanException();
    for (var c : plan.sort)
      validateAttribute(c);
    if (plan.priceSort == null || !Set.of("NONE", "ASC", "DESC").contains(plan.priceSort))
      throw new InvalidPlanException();
    for (SearchConditions g : plan.groups) {
      if (g == null || g.include == null || g.exclude == null || g.price == null || g.preferences == null
          || g.preferredConditions == null || g.preferences.size() > 8 || g.preferredConditions.size() > 4
          || g.include.size() + g.exclude.size() > 16 || g.price.size() > 8) {
        throw new InvalidPlanException();
      }
      List<SearchConditions.AttributeCondition> all = new ArrayList<>(g.include);
      all.addAll(g.exclude);
      all.addAll(g.preferences);
      for (var c : all)
        validateAttribute(c);
      for (String preferred : g.preferredConditions) {
        if (preferred == null || preferred.isBlank() || preferred.length() > 500)
          throw new InvalidPlanException();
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

  private static void validateAttribute(SearchConditions.AttributeCondition c) {
    if (c == null || c.field == null || c.values == null || c.values.isEmpty() || c.values.size() > 20
        || (!"BREED_OR_SPECIES_NAME".equals(c.field) && !ENUMS.containsKey(c.field)))
      throw new InvalidPlanException();
    for (String value : c.values) {
      if (value == null || value.isBlank() || value.length() > 150
          || (ENUMS.containsKey(c.field) && !ENUMS.get(c.field).contains(value)))
        throw new InvalidPlanException();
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
