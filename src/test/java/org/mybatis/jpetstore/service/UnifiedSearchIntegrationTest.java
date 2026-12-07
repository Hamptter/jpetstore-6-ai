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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.mapper.ItemMapper;
import org.mybatis.jpetstore.mapper.KnowledgeMapper;
import org.mybatis.jpetstore.mapper.SearchCatalogMapper;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

class UnifiedSearchIntegrationTest {
  static EmbeddedDatabase db;
  static org.apache.ibatis.session.SqlSession session;
  AiService ai;
  SearchDiagnostics diagnostics;
  UnifiedSearchService service;
  ObjectMapper json = new ObjectMapper();

  @BeforeAll
  static void database() throws Exception {
    db = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.HSQL)
        .setScriptEncoding("UTF-8").ignoreFailedDrops(true).addScript("database/jpetstore-hsqldb-schema.sql")
        .addScript("database/jpetstore-hsqldb-dataload.sql").addScript("database/jpetstore-traits-schema.sql")
        .addScript("database/jpetstore-traits-dataload.sql").addScript("database/jpetstore-knowledge-schema.sql")
        .addScript("database/jpetstore-knowledge-dataload.sql").build();
    var factory = new SqlSessionFactoryBean();
    factory.setDataSource(db);
    factory.setTypeAliasesPackage("org.mybatis.jpetstore.domain");
    var sf = factory.getObject();
    sf.getConfiguration().addMapper(ItemMapper.class);
    sf.getConfiguration().addMapper(KnowledgeMapper.class);
    sf.getConfiguration().addMapper(SearchCatalogMapper.class);
    session = sf.openSession();
  }

  @AfterAll
  static void close() {
    session.close();
    db.shutdown();
  }

  @BeforeEach
  void setup() {
    ai = mock(AiService.class);
    diagnostics = new SearchDiagnostics();
    service = new UnifiedSearchService(session.getMapper(ItemMapper.class),
        session.getMapper(SearchCatalogMapper.class), ai,
        new RagSearchService(session.getMapper(KnowledgeMapper.class), ai), diagnostics);
  }

  private Map<String, Object> attr(String field, String... values) {
    return Map.of("FIELD", field, "VALUES", List.of(values));
  }

  private Map<String, Object> group(List<?> include, List<?> exclude, List<?> price, String remaining) {
    var g = new java.util.LinkedHashMap<String, Object>();
    g.put("INCLUDE", include);
    g.put("EXCLUDE", exclude);
    g.put("PRICE", price);
    g.put("REMAINING_CONDITIONS", remaining);
    return g;
  }

  private void plan(List<?> groups) throws Exception {
    when(ai.extractSearchPlan(anyString()))
        .thenReturn(json.writeValueAsString(Map.of("GROUPS", groups, "UNSUPPORTED_CONDITIONS", List.of())));
  }

  private List<String> colors(Item i) {
    return new JdbcTemplate(db).queryForList("SELECT COLOR FROM ITEM_COLOR WHERE ITEMID=?", String.class,
        i.getItemId());
  }

  @Test
  void simpleCategoriesAndExactIdsNeverCallAi() {
    var dogs = service.search("dogs");
    assertThat(dogs.getError()).isNull();
    assertThat(dogs.getItems()).isNotEmpty().allMatch(i -> "DOGS".equals(i.getProduct().getCategoryId()));
    assertThat(service.search("고양이").getItems()).isNotEmpty()
        .allMatch(i -> "CATS".equals(i.getProduct().getCategoryId()));
    assertThat(service.search("Labrador Retriever").getItems())
        .allMatch(i -> "DOG-02".equals(i.getProduct().getProductId()));
    assertThat(service.search("DOG-02-01").getItems()).extracting(Item::getItemId).containsExactly("DOG-02-01");
    verifyNoInteractions(ai);
  }

  @Test
  void catalogNameFragmentsMatchAtWordBoundariesWithoutAi() {
    assertThat(service.search("inu").getItems()).isNotEmpty()
        .allMatch(item -> "Shiba Inu".equals(item.getProduct().getName()));
    assertThat(service.search("labr").getItems()).isNotEmpty()
        .allMatch(item -> "Labrador Retriever".equals(item.getProduct().getName()));
    assertThat(service.search("dwarf rabbit").getItems()).isNotEmpty()
        .allMatch(item -> "Netherland Dwarf Rabbit".equals(item.getProduct().getName()));
    verifyNoInteractions(ai);
  }

  @Test
  void unavailableEvidenceKeepsVerifiedDatabaseMatchesAsRelatedOnly() throws Exception {
    plan(List.of(group(List.of(attr("CATEGORY", "CATS"), attr("COLOR", "GRAY")), List.of(), List.of(),
        "likes sitting on laps")));
    when(ai.evaluateKnowledge(anyString())).thenThrow(new IllegalStateException("unavailable"));

    var result = service.search("find a grey cat that likes sitting on laps");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isEmpty();
    assertThat(result.getRelatedItems()).isNotEmpty().allMatch(item -> "CATS".equals(item.getProduct().getCategoryId()))
        .allMatch(item -> colors(item).contains("GRAY"));
  }

  @Test
  void genericPetRequestsKeepColorAndActivityRequired() {
    var brown = service.search("recommend me a calm pet with brown fur");
    assertThat(brown.getError()).isNull();
    assertThat(brown.getItems()).isNotEmpty()
        .allMatch(item -> List.of("DOGS", "CATS", "SMALLPETS").contains(item.getProduct().getCategoryId()))
        .allMatch(item -> colors(item).contains("BROWN"))
        .allMatch(item -> "LOW".equals(item.getProduct().getActivityLevel()));

    var birds = service.search("suggest a relaxed pet with green or yellow feathers");
    assertThat(birds.getError()).isNull();
    assertThat(birds.getItems()).allMatch(item -> "BIRDS".equals(item.getProduct().getCategoryId()))
        .allMatch(item -> "LOW".equals(item.getProduct().getActivityLevel()))
        .allMatch(item -> colors(item).stream().anyMatch(List.of("GREEN", "YELLOW")::contains));
    verifyNoInteractions(ai);
  }

  @Test
  void calmDogFiltersActivityUnlessTheQueryExplicitlySaysPrefer() {
    var required = service.search("recommend me a calm dog");
    assertThat(required.getError()).isNull();
    assertThat(required.getItems()).isNotEmpty().allMatch(item -> "LOW".equals(item.getProduct().getActivityLevel()));
    var preferred = service.search("show me dogs, I prefer a calm one");
    assertThat(preferred.getError()).isNull();
    assertThat(preferred.getItems()).hasSameSizeAs(service.search("dogs").getItems());
    assertThat(preferred.getItems().get(0).getProduct().getActivityLevel()).isEqualTo("LOW");
    verifyNoInteractions(ai);
  }

  @Test
  void dogsWithoutWhiteOrCreamIsLocalAndNeverLeaksOtherCategories() {
    var result = service.search("dogs without white or cream fur");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isNotEmpty();
    assertThat(result.getItems()).allMatch(i -> "DOGS".equals(i.getProduct().getCategoryId())
        && !colors(i).contains("WHITE") && !colors(i).contains("CREAM"));
    assertThat(diagnostics.recent().get(0).getApiCalls()).isZero();
    verifyNoInteractions(ai);
  }

  @Test
  void whiteDogsOrGreenBirdsKeepsAttributeBindings() throws Exception {
    plan(List.of(group(List.of(attr("CATEGORY", "DOGS"), attr("COLOR", "WHITE")), List.of(), List.of(), null),
        group(List.of(attr("CATEGORY", "BIRDS"), attr("COLOR", "GREEN")), List.of(), List.of(), null)));
    var result = service.search("white dogs or green birds");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isNotEmpty();
    assertThat(result.getItems()).anyMatch(i -> "DOGS".equals(i.getProduct().getCategoryId()))
        .anyMatch(i -> "BIRDS".equals(i.getProduct().getCategoryId()));
    assertThat(result.getItems())
        .allMatch(i -> ("DOGS".equals(i.getProduct().getCategoryId()) && colors(i).contains("WHITE"))
            || ("BIRDS".equals(i.getProduct().getCategoryId()) && colors(i).contains("GREEN")));
    verify(ai, never()).evaluateKnowledge(anyString());
  }

  @Test
  void multipleFiltersAndBreedExclusionAreAllEnforced() throws Exception {
    plan(List.of(group(List.of(attr("CATEGORY", "DOGS"), attr("COLOR", "BLACK", "BROWN")),
        List.of(attr("BREED_OR_SPECIES_NAME", "Poodle")), List.of(Map.of("OPERATOR", "LT", "VALUE", 101)), null)));
    var result = service.search("black or brown dogs under 101 dollars, but no Poodles");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isNotEmpty()
        .allMatch(i -> "DOGS".equals(i.getProduct().getCategoryId()) && !"DOG-03".equals(i.getProduct().getProductId())
            && i.getListPrice().intValue() < 101 && (colors(i).contains("BLACK") || colors(i).contains("BROWN")));
  }

  @Test
  void missingDogCategoryIsRestoredBeforeDatabaseQuery() throws Exception {
    plan(List.of(group(List.of(), List.of(attr("COLOR", "WHITE")), List.of(), null)));
    var result = service.search("find me dogs that are not white");
    assertThat(result.getItems()).isNotEmpty()
        .allMatch(i -> "DOGS".equals(i.getProduct().getCategoryId()) && !colors(i).contains("WHITE"));
    assertThat(diagnostics.recent().get(0).getDetails()).contains("CATEGORY_GUARD");
  }

  @Test
  void residualForOneOrBranchCannotVetoAnotherBranch() throws Exception {
    plan(List.of(group(List.of(attr("CATEGORY", "DOGS"), attr("COLOR", "WHITE")), List.of(), List.of(), null),
        group(List.of(attr("CATEGORY", "BIRDS"), attr("COLOR", "GREEN")), List.of(), List.of(), "quiet")));
    when(ai.evaluateKnowledge(anyString())).thenAnswer(invocation -> {
      var input = json.readTree((String) invocation.getArgument(0));
      assertThat(input.has("originalQuery")).isFalse();
      assertThat(input.get("remainingConditions").asText()).isEqualTo("quiet");
      return "{\"matches\":[]}";
    });
    var result = service.search("a white dog or a quiet green bird");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isNotEmpty().allMatch(i -> "DOGS".equals(i.getProduct().getCategoryId()));
    assertThat(diagnostics.recent().get(0).getApiCalls()).isEqualTo(2);
  }

  @Test
  void shortFurAndWhiteExclusionUseDifferentStages() throws Exception {
    plan(List.of(group(List.of(attr("CATEGORY", "DOGS")), List.of(attr("COLOR", "WHITE")), List.of(), "short coat")));
    when(ai.evaluateKnowledge(anyString())).thenReturn(
        """
            {"matches":[{"productId":"DOG-02","reason":"Short coat in catalog description.","evidence":[{"documentId":"DOG-02-CAT-1","quote":"Short dense coat and athletic build."}]}]}
            """);
    var result = service.search("find me a short fur dog, but i don't like one with white fur");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).hasSize(4)
        .allMatch(i -> "DOG-02".equals(i.getProduct().getProductId()) && !colors(i).contains("WHITE"));
    assertThat(diagnostics.recent().get(0).getDetails()).contains("GROUP_1_DB", "GROUP_1_RAG_RESULT", "FINAL_ITEM_IDS");
  }

  @Test
  void overlappingOrBranchesReturnEachItemOnce() throws Exception {
    var g = group(List.of(attr("CATEGORY", "DOGS")), List.of(), List.of(), null);
    plan(List.of(g, g));
    var result = service.search("dogs or dogs");
    assertThat(result.getItems()).isNotEmpty();
    assertThat(result.getItems().stream().map(Item::getItemId).distinct().count()).isEqualTo(result.getItems().size());
  }

  @Test
  void invalidFieldFailsClosedAndShowsDiagnostic() throws Exception {
    plan(List.of(group(List.of(attr("NOT_A_FIELD", "DOGS")), List.of(), List.of(), null)));
    var result = service.search("please find a dog");
    assertThat(result.getItems()).isEmpty();
    assertThat(result.getError()).isNotNull();
    assertThat(diagnostics.recent().get(0).getStatus()).isEqualTo("ERROR");
  }

  @Test
  void apiFailureDoesNotLeakCredentialsOrFallback() {
    when(ai.extractSearchPlan(anyString()))
        .thenThrow(new IllegalArgumentException("Incorrect API key sk-private-example"));
    var result = service.search("a very quiet pet");
    assertThat(result.getItems()).isEmpty();
    assertThat(result.getError()).doesNotContain("sk-private");
    assertThat(diagnostics.recent().get(0).getDetails()).doesNotContain("sk-private");
  }

  @Test
  void unsupportedRequestsDoNotMatchEverything() throws Exception {
    when(ai.extractSearchPlan(anyString()))
        .thenReturn("{\"GROUPS\":[],\"UNSUPPORTED_CONDITIONS\":[\"No catalog request\"]}");
    var result = service.search("write a poem");
    assertThat(result.getItems()).isEmpty();
    assertThat(result.getError()).isNotNull();
  }

  @Test
  void negativeCategoryDoesNotBecomePositive() throws Exception {
    plan(List.of(group(List.of(), List.of(attr("CATEGORY", "DOGS")), List.of(), null)));
    var result = service.search("pets but no dogs");
    assertThat(result.getItems()).isNotEmpty().noneMatch(i -> "DOGS".equals(i.getProduct().getCategoryId()));
  }

  @Test
  void categoryMentionInCompatibilityRequestIsNotForcedAsTarget() throws Exception {
    plan(List.of(group(List.of(attr("CATEGORY", "CATS")), List.of(), List.of(), null)));
    var result = service.search("pets that can live with dogs");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isNotEmpty().allMatch(i -> "CATS".equals(i.getProduct().getCategoryId()));
  }

  @Test
  void colorPreferencesAndSortKeepAllNineCandidates() {
    String base = "small to medium sized cat with white or grey fur";
    var normal = service.search(base);
    assertThat(normal.getError()).isNull();
    assertThat(normal.getItems()).hasSize(9);
    for (String suffix : List.of(" and i prefer white one, show me white one first", ", sort white cats first")) {
      var result = service.search(base + suffix);
      assertThat(result.getError()).isNull();
      assertThat(result.getItems()).hasSize(9);
      assertThat(result.getItems().subList(0, 3)).allMatch(i -> colors(i).contains("WHITE"));
      assertThat(result.getItems().subList(3, 9))
          .allMatch(i -> colors(i).contains("GRAY") && !colors(i).contains("WHITE"));
    }
    var curly = service.search(base + " and i prefer curly one");
    assertThat(curly.getError()).isNull();
    assertThat(curly.getItems()).hasSize(9);
    verifyNoInteractions(ai);
  }

  @Test
  void repeatedDarkCurlySearchUsesActualItemDescriptions() {
    for (int i = 0; i < 10; i++) {
      var result = service.search("dark color dog with curly fur");
      assertThat(result.getError()).isNull();
      assertThat(result.getItems()).extracting(Item::getItemId).containsExactly("DOG-03-02", "DOG-03-04");
    }
    verifyNoInteractions(ai);
  }

  @Test
  void hardCurlyAndSmallCatAreNotRelaxed() {
    assertThat(service.search("small cat").getItems()).isEmpty();
    assertThat(service.search("grey cat with curly fur").getItems()).isEmpty();
    verifyNoInteractions(ai);
  }

  @Test
  void aiGroupPreferencesAndGlobalSortNeverFilterRequiredMatches() throws Exception {
    var g = group(List.of(attr("CATEGORY", "CATS"), attr("SIZE_TYPE", "MEDIUM"), attr("COLOR", "WHITE", "GRAY")),
        List.of(), List.of(), null);
    g.put("PREFERENCES", List.of(attr("COLOR", "GRAY")));
    g.put("PREFERRED_CONDITIONS", List.of("curly fur"));
    when(ai.extractSearchPlan(anyString())).thenReturn(json.writeValueAsString(
        Map.of("GROUPS", List.of(g), "UNSUPPORTED_CONDITIONS", List.of(), "SORT", List.of(attr("COLOR", "WHITE")))));
    var result = service.search("find a suitable medium cat in white or gray; favor gray but list white first");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).hasSize(9);
    assertThat(result.getItems().subList(0, 3)).allMatch(i -> colors(i).contains("WHITE"));
    verify(ai, never()).evaluateKnowledge(anyString());
  }

  @Test
  void v2WhiteSortPrefersSingleRecordedWhiteAndKeepsNine() {
    String query = "small to medium sized cat with white or grey fur, sort white cats first";
    var result = service.search(query);
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).hasSize(9);
    assertThat(result.getItems().get(0).getItemId()).isEqualTo("CAT-04-01");
    assertThat(result.getItems().subList(0, 3)).allMatch(i -> colors(i).contains("WHITE"));
    assertThat(result.getRelatedItems()).isEmpty();
    var ids = result.getItems().stream().map(Item::getItemId).toList();
    for (int repeat = 0; repeat < 9; repeat++) {
      assertThat(service.search(query).getItems()).extracting(Item::getItemId).containsExactlyElementsOf(ids);
    }
    assertThat(service.search("adorable small through medium-sized cats with white or gray coats, sort white first")
        .getItems()).extracting(Item::getItemId).containsExactlyElementsOf(ids);
    verifyNoInteractions(ai);
  }

  @Test
  void subjectiveAdjectivesKeepStableCategoryResultsWithoutInventingTraits() {
    var expected = service.search("dogs").getItems().stream().map(Item::getItemId).toList();
    assertThat(expected).isNotEmpty();
    for (int repeat = 0; repeat < 10; repeat++) {
      var result = service.search("cute dog");
      assertThat(result.getError()).isNull();
      assertThat(result.getItems()).extracting(Item::getItemId).containsExactlyElementsOf(expected);
    }
    assertThat(service.search("an adorable dog").getItems()).extracting(Item::getItemId)
        .containsExactlyElementsOf(expected);
    verifyNoInteractions(ai);
  }

  @Test
  void subjectiveCatPreferenceUsesRecordedEvidenceAndKeepsCats() {
    var baseline = service.search("cats").getItems().stream().map(Item::getItemId).toList();
    for (int repeat = 0; repeat < 10; repeat++) {
      var result = service.search("cute cat");
      assertThat(result.getError()).isNull();
      assertThat(result.getItems()).extracting(Item::getItemId).containsExactlyInAnyOrderElementsOf(baseline);
      assertThat(result.getItems().get(0).getProduct().getName()).isEqualTo("British Shorthair");
    }
    verifyNoInteractions(ai);
  }

  @Test
  void snakeAliasReturnsOnlyCatalogSnakesWithoutAi() {
    var result = service.search("snake");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems().stream().map(i -> i.getProduct().getName()).distinct().toList())
        .containsExactlyInAnyOrder("Corn Snake", "Ball Python");
    verifyNoInteractions(ai);
  }

  @Test
  void catalogCareAndColorExclusionsCombineWithoutModelCalls() {
    var harder = service.search("Show me dogs that are hard to look after and without cream fur.");
    assertThat(harder.getError()).isNull();
    assertThat(harder.getItems()).isNotEmpty().allMatch(i -> "DOGS".equals(i.getProduct().getCategoryId()))
        .allMatch(i -> !colors(i).contains("CREAM"));
    verifyNoInteractions(ai);
  }

  @Test
  void missingCareLevelUsesEvidenceWithoutAnotherModelCallToParseTheQuery() {
    when(ai.evaluateKnowledge(anyString())).thenReturn("{\"matches\":[]}");
    var result = service.search("Find me a cat that is easy to care for, but not cream-colored.");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isEmpty();
    verify(ai, never()).extractSearchPlan(anyString());
    verify(ai, org.mockito.Mockito.atLeastOnce()).evaluateKnowledge(anyString());
  }

  @Test
  void otherPreferencesAndSpeciesUseTheSameLocalPolicies() {
    var baseline = service.search("cats").getItems().stream().map(Item::getItemId).toList();
    var playful = service.search("playful cat");
    assertThat(playful.getError()).isNull();
    assertThat(playful.getItems()).extracting(Item::getItemId).containsExactlyInAnyOrderElementsOf(baseline);
    assertThat(playful.getItems().get(0).getSearchPreferenceSummary()).contains("playful: supported");
    assertThat(service.search("lizard").getItems().stream().map(i -> i.getProduct().getName()).distinct().toList())
        .containsExactlyInAnyOrder("Leopard Gecko", "Crested Gecko", "Bearded Dragon");
    verifyNoInteractions(ai);
  }

  @Test
  void v2UnverifiedRequiredCoatIsRelatedNotExact() {
    var result = service.search("grey cat with curly fur");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isEmpty();
    assertThat(result.getRelatedItems()).isNotEmpty().allMatch(i -> colors(i).contains("GRAY")
        && "CATS".equals(i.getProduct().getCategoryId()) && !"MATCH".equals(i.getSearchMatchStatus()));
    verifyNoInteractions(ai);
  }

  @Test
  void v2RepeatedAiPlanIsCachedWithoutCachingItemLists() throws Exception {
    plan(List.of(group(List.of(attr("CATEGORY", "CATS")), List.of(), List.of(), null)));
    var first = service.search("please find a suitable feline");
    var second = service.search("please find a suitable feline");
    assertThat(first.getError()).isNull();
    assertThat(second.getError()).isNull();
    assertThat(second.getItems()).extracting(Item::getItemId)
        .containsExactlyElementsOf(first.getItems().stream().map(Item::getItemId).toList());
    assertThat(diagnostics.recent().get(0).getDetails()).contains("PLAN_CACHE_HIT");
    verify(ai, org.mockito.Mockito.times(1)).extractSearchPlan(anyString());
  }

  @Test
  void v2NegativeRequestDoesNotDisplayRelaxedCandidates() throws Exception {
    plan(List.of(group(List.of(attr("CATEGORY", "CATS")), List.of(attr("COLOR", "WHITE")), List.of(), "curly fur")));
    var result = service.search("cats without white fur but with curly fur");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isEmpty();
    assertThat(result.getRelatedItems()).isEmpty();
  }

  @Test
  void v2PriceSortUsesRealPricesAndDoesNotFilter() {
    var result = service.search("dogs, sort by lowest price");
    assertThat(result.getError()).isNull();
    assertThat(result.getItems()).isNotEmpty();
    assertThat(result.getItems().stream().map(Item::getListPrice).toList()).isSorted();
    verifyNoInteractions(ai);
  }

  @Test
  void activeBreedsUseStoredScoresAndRetainBlackExclusion() {
    when(ai.extractSearchPlan(anyString())).thenReturn(
        """
            {"GROUPS":[{"INCLUDE":[{"FIELD":"CATEGORY","VALUES":["DOGS"]}],
            "EXCLUDE":[{"FIELD":"COLOR","VALUES":["BLACK"]}],"PRICE":[],"REMAINING_CONDITIONS":"very active"}],"UNSUPPORTED_CONDITIONS":[]}
            """);
    var result = service.search("active dogs without black fur");
    assertThat(result.getItems()).isNotEmpty();
    assertThat(result.getItems()).extracting(i -> i.getProduct().getProductId()).contains("DOG-01", "DOG-02");
    assertThat(result.getItems()).allSatisfy(i -> assertThat(i.getSearchEvidence()).isNotEmpty());
    verify(ai, never()).evaluateKnowledge(anyString());
  }
}
