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

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PetWelcomeTest {
  @Test
  void namesIndividualPetsIncludingMultipleOfSameItem() {
    var order = new Order();
    var line = new LineItem();
    line.setLineNumber(1);
    line.setQuantity(3);
    order.addLineItem(line);
    assertEquals("Your 3 new companions are on their way to you!", order.getPetWelcomeMessage());
    order.getPetNames().put("1:2", "Sunny");
    order.getPetNames().put("1:3", "Mochi");
    assertEquals("Sunny and 2 other companions are on their way to you!", order.getPetWelcomeMessage());
    line.setQuantity(2);
    assertEquals("Sunny and one other companion are on their way to you!", order.getPetWelcomeMessage());
    line.setQuantity(1);
    assertEquals("Your new companion is on the way to you!", order.getPetWelcomeMessage());
    order.getPetNames().put("1:1", "Pearl");
    assertEquals("Pearl is on the way to you!", order.getPetWelcomeMessage());
  }
}
