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
package org.mybatis.jpetstore.web.controllers;

/** Offline test implementation. No external AI requests are made. */
public class TestBannerTaglineProvider implements BannerTaglineProvider {
  @Override
  public String generate(String productId, String productName, String productFacts) {
    return defaultTagline(productId);
  }

  static String defaultTagline(String productId) {
    switch (productId) {
      case "K9-BD-01":
        return "A gentle companion with a big heart and a lovable personality.";
      case "K9-PO-02":
        return "Bright, affectionate, and full of playful energy.";
      case "K9-DL-01":
        return "Spirited and lively, with a truly distinctive charm.";
      case "K9-RT-01":
        return "A loyal friend bringing warmth to every family.";
      case "K9-RT-02":
        return "Friendly, devoted, and eager for adventure.";
      case "K9-CW-01":
        return "A tiny companion with a wonderfully bold spirit.";
      case "FL-DSH-01":
        return "Playful, curious, and full of unmistakable charm.";
      case "FL-DLH-02":
        return "A gentle soul with a graceful charm.";
      case "FI-SW-01":
        return "Graceful movements bring quiet beauty to your aquarium.";
      case "FI-SW-02":
        return "A striking swimmer with a bold aquatic presence.";
      case "FI-FW-01":
        return "Elegant colors and peaceful movement for your pond.";
      case "FI-FW-02":
        return "Bring a little sparkle and serenity to your space.";
      case "AV-CB-01":
        return "Colorful, clever, and full of lively personality.";
      case "AV-SB-02":
        return "A cheerful little companion to brighten your day.";
      case "RP-SN-01":
        return "A fascinating creature with a wild, striking beauty.";
      case "RP-LI-02":
        return "Discover calm beauty in a remarkable green companion.";
      default:
        return "Discover a remarkable companion.";
    }
  }
}
