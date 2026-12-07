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

import java.math.BigDecimal;
import java.util.List;

public class SearchConditions {

  @JsonProperty("INCLUDE")
  public List<AttributeCondition> include;

  @JsonProperty("EXCLUDE")
  public List<AttributeCondition> exclude;

  @JsonProperty("PRICE")
  public List<PriceCondition> price;

  @JsonProperty("REMAINING_CONDITIONS")
  public String remainingConditions;

  @JsonProperty("PREFERENCES")
  public List<AttributeCondition> preferences = List.of();

  @JsonProperty("PREFERRED_CONDITIONS")
  public List<String> preferredConditions = List.of();

  // 속성 조건
  public static class AttributeCondition {

    @JsonProperty("FIELD")
    public String field;

    @JsonProperty("VALUES")
    public List<String> values;
  }

  // 가격 조건
  public static class PriceCondition {

    @JsonProperty("OPERATOR")
    public String operator;

    @JsonProperty("VALUE")
    public BigDecimal value;
  }
}