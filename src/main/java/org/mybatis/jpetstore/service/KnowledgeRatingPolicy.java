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

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.domain.KnowledgeDocument;

/** Narrow, whole-condition rules. Unrecognized or compound requests still go through grounded AI. */
final class KnowledgeRatingPolicy {
  static List<Item> select(String remaining, List<Item> candidates, List<KnowledgeDocument> documents) {
    String condition = remaining.toLowerCase(Locale.ROOT).trim().replaceAll("[.!]+$", "").trim();
    String trait;
    boolean high;
    if (condition.matches("(very |highly )?(active|energetic)|(high|very high) (energy|activity)( level)?")) {
      trait = "Energy Level";
      high = true;
    } else if (condition.matches("(low|very low) energy( level)?")) {
      trait = "Energy Level";
      high = false;
    } else if (condition.matches("easy (to groom|grooming)")) {
      trait = "Easy to Groom";
      high = true;
    } else {
      return null;
    }
    Pattern rating = Pattern.compile("(?i)(?:^|[;:]\\s*)" + Pattern.quote(trait) + "\\s*=\\s*([1-5])/5");
    List<Item> result = new ArrayList<>();
    for (Item item : candidates) {
      List<Item.SearchEvidence> evidence = new ArrayList<>();
      boolean conflict = false;
      for (KnowledgeDocument doc : documents) {
        if (!item.getProduct().getProductId().equals(doc.getProductId()))
          continue;
        var matcher = rating.matcher(doc.getBody());
        while (matcher.find()) {
          int score = Integer.parseInt(matcher.group(1));
          if (high ? score >= 4 : score <= 2) {
            String quote = matcher.group().replaceFirst("^[;:]\\s*", "");
            String url = doc.getSourceUrl();
            evidence.add(new Item.SearchEvidence(doc.getSourceTitle(),
                url != null && url.startsWith("https://") ? url : "", quote));
          } else
            conflict = true;
        }
      }
      if (!conflict && !evidence.isEmpty()) {
        item.setSearchReason("Breed-level " + trait + " rating meets the catalog search threshold ("
            + (high ? "4–5" : "1–2") + " out of 5). This is a breed tendency, not a guarantee for this individual.");
        item.setSearchEvidence(evidence);
        result.add(item);
      }
    }
    return result;
  }
}
