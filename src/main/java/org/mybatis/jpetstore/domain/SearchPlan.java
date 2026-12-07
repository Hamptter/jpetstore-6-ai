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
package org.mybatis.jpetstore.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/** Disjunction of conjunctions: OR between groups, AND within each group. */
public class SearchPlan {
  @JsonProperty("GROUPS")
  public List<SearchConditions> groups;
  @JsonProperty("UNSUPPORTED_CONDITIONS")
  public List<String> unsupportedConditions;

  /** Ordered attribute priorities; never used as SQL exclusion filters. */
  @JsonProperty("SORT")
  public List<SearchConditions.AttributeCondition> sort = List.of();

  @JsonProperty("PRICE_SORT")
  public String priceSort = "NONE";
}
