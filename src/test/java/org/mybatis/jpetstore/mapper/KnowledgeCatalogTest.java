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
package org.mybatis.jpetstore.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.domain.SearchConditions;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

class KnowledgeCatalogTest {
  @Test
  void fullCatalogSupportsGroundedRetrievalAndPreservesItemImages() throws Exception {
    var db = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.HSQL)
        .setScriptEncoding("UTF-8").ignoreFailedDrops(true).addScript("database/jpetstore-hsqldb-schema.sql")
        .addScript("database/jpetstore-hsqldb-dataload.sql").addScript("database/jpetstore-traits-schema.sql")
        .addScript("database/jpetstore-traits-dataload.sql").addScript("database/jpetstore-knowledge-schema.sql")
        .addScript("database/jpetstore-knowledge-dataload.sql").build();
    try {
      var jdbc = new JdbcTemplate(db);
      assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM PRODUCT", Integer.class)).isEqualTo(47);
      assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM ITEM", Integer.class)).isEqualTo(104);
      assertThat(jdbc.queryForObject("SELECT COUNT(DISTINCT PRODUCTID) FROM PRODUCT_KNOWLEDGE", Integer.class))
          .isEqualTo(47);
      assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM PRODUCT_KNOWLEDGE", Integer.class)).isEqualTo(188);
      assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM PRODUCT_TRAIT_SCORE", Integer.class)).isEqualTo(486);
      assertThat(jdbc.queryForObject(
          "SELECT COUNT(*) FROM PRODUCT_TRAIT_SCORE WHERE PRODUCTID IN ('DOG-15','CAT-01','CAT-05')", Integer.class))
              .isZero();
      var factory = new SqlSessionFactoryBean();
      factory.setDataSource(db);
      factory.setTypeAliasesPackage("org.mybatis.jpetstore.domain");
      var sessionFactory = factory.getObject();
      sessionFactory.getConfiguration().addMapper(KnowledgeMapper.class);
      sessionFactory.getConfiguration().addMapper(ItemMapper.class);
      try (var session = sessionFactory.openSession()) {
        var knowledge = session.getMapper(KnowledgeMapper.class);
        var docs = knowledge.findByProductIds(List.of("DOG-03"));
        assertThat(docs).hasSize(4).allMatch(d -> "DOG-03".equals(d.getProductId()));
        assertThat(docs).anyMatch(d -> d.getBody().contains("Curly coat"));
        assertThat(knowledge.findByProductIds(List.of())).isEmpty();
        var conditions = new SearchConditions();
        var cat = new SearchConditions.AttributeCondition();
        cat.field = "CATEGORY";
        cat.values = List.of("CATS");
        var exclusion = new SearchConditions.AttributeCondition();
        exclusion.field = "BREED_OR_SPECIES_NAME";
        exclusion.values = List.of("Siamese");
        conditions.include = List.of(cat);
        conditions.exclude = List.of(exclusion);
        conditions.price = List.of();
        var items = session.getMapper(ItemMapper.class).searchItemListByAi(conditions);
        assertThat(items).isNotEmpty().allMatch(
            i -> "CATS".equals(i.getProduct().getCategoryId()) && !"CAT-05".equals(i.getProduct().getProductId()));
        for (var i : items) {
          var detail = session.getMapper(ItemMapper.class).getItem(i.getItemId());
          assertThat(detail.getImagePath()).isEqualTo(i.getImagePath()).isNotBlank();
        }
      }
    } finally {
      db.shutdown();
    }
  }
}
