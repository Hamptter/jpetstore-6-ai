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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.LinkedHashMap;

final class SearchMemo {
  private record Entry(String value, long written) {
  }

  private final int limit;
  private final long ttl;
  private final LinkedHashMap<String, Entry> entries = new LinkedHashMap<>(16, .75f, true);

  SearchMemo(int limit, Duration ttl) {
    this.limit = limit;
    this.ttl = ttl.toNanos();
  }

  synchronized String get(String key) {
    Entry e = entries.get(key);
    if (e == null)
      return null;
    if (System.nanoTime() - e.written() >= ttl) {
      entries.remove(key);
      return null;
    }
    return e.value();
  }

  synchronized void put(String key, String value) {
    entries.put(key, new Entry(value, System.nanoTime()));
    while (entries.size() > limit)
      entries.remove(entries.keySet().iterator().next());
  }

  static String key(String input) {
    try {
      String model = System.getenv("OPENAI_MODEL");
      return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
          .digest(("search-v2\n" + model + "\n" + input).getBytes(StandardCharsets.UTF_8)));
    } catch (java.security.NoSuchAlgorithmException e) {
      throw new IllegalStateException(e);
    }
  }
}
