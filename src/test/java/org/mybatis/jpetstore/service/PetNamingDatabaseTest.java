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

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.mybatis.jpetstore.mapper.PetNameMapper;
import org.mybatis.jpetstore.mapper.PetNamingMapper;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

class PetNamingDatabaseTest {
  @Test
  void catalogFactsAndIndividualNamesUseRealHsqlSchema() throws Exception {
    var db = new EmbeddedDatabaseBuilder().generateUniqueName(true).setType(EmbeddedDatabaseType.HSQL)
        .setScriptEncoding("UTF-8").addScript("database/jpetstore-hsqldb-schema.sql")
        .addScript("database/jpetstore-hsqldb-dataload.sql").addScript("database/jpetstore-pet-naming-schema.sql")
        .build();
    try {
      var jdbc = new JdbcTemplate(db);
      var factory = new SqlSessionFactoryBean();
      factory.setDataSource(db);
      var sf = factory.getObject();
      sf.getConfiguration().addMapper(PetNamingMapper.class);
      sf.getConfiguration().addMapper(PetNameMapper.class);
      jdbc.update(
          "INSERT INTO LINEITEM (ORDERID, LINENUM, ITEMID, QUANTITY, UNITPRICE) VALUES (999,1,'DOG-02-01',2,100)");
      try (var session = sf.openSession(true)) {
        var facts = session.getMapper(PetNamingMapper.class);
        assertNotNull(facts.features("DOG-02-01").get("BREED"));
        assertFalse(facts.colors("DOG-02-01").isEmpty());
        var names = session.getMapper(PetNameMapper.class);
        names.insert(999, 1, 1, "Sunny");
        names.insert(999, 1, 2, "Mochi");
        assertEquals(2, names.list(999).size());
        assertEquals("Mochi", names.list(999).get(1).get("PET_NAME"));
      }
    } finally {
      db.shutdown();
    }
  }
}
