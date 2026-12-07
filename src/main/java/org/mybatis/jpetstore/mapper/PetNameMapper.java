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

import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PetNameMapper {
  @Insert("INSERT INTO ORDER_PET_NAME (ORDERID, LINENUM, PET_INDEX, PET_NAME) VALUES (#{orderId},#{line},#{index},#{name})")
  void insert(@Param("orderId") int orderId, @Param("line") int line, @Param("index") int index,
      @Param("name") String name);

  @Select("SELECT LINENUM, PET_INDEX, PET_NAME FROM ORDER_PET_NAME WHERE ORDERID=#{orderId} ORDER BY LINENUM,PET_INDEX")
  List<Map<String, Object>> list(@Param("orderId") int orderId);
}
