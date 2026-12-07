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

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PetNamingMapper {
  @Select("SELECT P.NAME AS BREED, P.CATEGORY AS CATEGORY, P.SIZE_TYPE AS SIZE_TYPE, "
      + "P.ACTIVITY_LEVEL AS BREED_ACTIVITY, I.PATTERN AS PATTERN, I.ESTIMATED_AGE_STAGE AS AGE_STAGE, "
      + "CAST(P.DETAIL_DESCRIPTION AS VARCHAR(4000)) AS BREED_DESCRIPTION, "
      + "CAST(I.DETAIL_DESCRIPTION AS VARCHAR(4000)) AS APPEARANCE "
      + "FROM ITEM I JOIN PRODUCT P ON I.PRODUCTID=P.PRODUCTID WHERE I.ITEMID=#{id}")
  Map<String, Object> features(@Param("id") String id);

  @Select("SELECT COLOR FROM ITEM_COLOR WHERE ITEMID=#{id} ORDER BY COLOR")
  List<String> colors(@Param("id") String id);
}
