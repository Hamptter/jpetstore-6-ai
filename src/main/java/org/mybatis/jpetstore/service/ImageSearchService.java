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

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Logger;

import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.mapper.ItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageSearchService {
  private static final Logger LOG = Logger.getLogger(ImageSearchService.class.getName());
  private static final double MIN_SIMILARITY = 0.50;
  private static final double STRONG_SIMILARITY = 0.70;
  private static final double NEAR_DUPLICATE_SIMILARITY = 0.97;
  private static final double PRODUCT_MARGIN = 0.04;
  private static final double CATEGORY_REFERENCE_MIN = 0.65;
  private static final double CATEGORY_REFERENCE_MARGIN = 0.08;
  private static final double RELATED_WINDOW = 0.12;
  private static final int RESULTS_PER_TIER = 3;

  public record Result(List<Item> exact, List<Item> related) {
  }

  private final ImageEmbeddingService imageEmbeddingService;
  private final ItemMapper itemMapper;

  private final ObjectMapper objectMapper = new ObjectMapper();
  private final Map<String, List<Double>> productEmbeddings;

  public ImageSearchService(ImageEmbeddingService imageEmbeddingService, ItemMapper itemMapper) {

    this.imageEmbeddingService = imageEmbeddingService;
    this.itemMapper = itemMapper;
    this.productEmbeddings = loadProductEmbeddings();
  }

  private Map<String, List<Double>> loadProductEmbeddings() {
    try (var input = getClass().getResourceAsStream("/product-image-embeddings.json")) {
      if (input != null)
        return objectMapper.readValue(input, new TypeReference<Map<String, List<Double>>>() {
        });
    } catch (IOException ex) {
      LOG.warning("Product image references could not be loaded; using item image references.");
    }
    return Map.of();
  }

  // 이미지 검색
  public Result searchItemsByImage(MultipartFile file) throws IOException {

    // 1. 사용자 이미지 임베딩 추출
    List<Double> queryEmbedding = imageEmbeddingService.getEmbedding(file);

    // 2. DB에 저장된 상품 조회
    List<Item> items = itemMapper.getImageSearchItems();
    var productScores = new java.util.HashMap<String, Double>();
    productEmbeddings
        .forEach((productId, vector) -> productScores.put(productId, cosineSimilarity(queryEmbedding, vector)));

    // 3. 각 상품의 유사도 계산
    for (Item item : items) {

      // DB 문자열을 숫자 리스트로 변환
      String embedding = item.getItemImageEmbedding();
      if (embedding == null) {
        item.setImageSimilarity(-1);
      } else {
        List<Double> itemEmbedding = objectMapper.readValue(embedding, new TypeReference<List<Double>>() {
        });
        item.setImageSimilarity(cosineSimilarity(queryEmbedding, itemEmbedding));
      }
    }

    return rank(items, productScores);
  }

  static Result rank(List<Item> scoredItems) {
    return rank(scoredItems, Map.of());
  }

  static Result rank(List<Item> scoredItems, Map<String, Double> productScores) {
    java.util.function.ToDoubleFunction<Item> score = item -> Math.max(item.getImageSimilarity(),
        productScores.getOrDefault(item.getProduct().getProductId(), -1.0));
    var order = Comparator.comparingDouble(score).reversed()
        .thenComparing(Comparator.comparingDouble(Item::getImageSimilarity).reversed()).thenComparing(Item::getItemId);
    var candidates = scoredItems.stream()
        .filter(item -> Double.isFinite(score.applyAsDouble(item)) && score.applyAsDouble(item) >= MIN_SIMILARITY)
        .sorted(order).toList();
    if (candidates.isEmpty())
      return new Result(List.of(), List.of());

    Item leader = candidates.get(0);
    double best = score.applyAsDouble(leader);
    var product = leader.getProduct();
    double competingProduct = candidates.stream()
        .filter(item -> !Objects.equals(item.getProduct().getProductId(), product.getProductId())).mapToDouble(score)
        .findFirst().orElse(0);
    boolean agreement = candidates.stream().sorted(Comparator.comparingDouble(Item::getImageSimilarity).reversed())
        .limit(RESULTS_PER_TIER).filter(item -> item.getImageSimilarity() >= best - RELATED_WINDOW)
        .filter(item -> Objects.equals(item.getProduct().getProductId(), product.getProductId())).count() >= 2;
    boolean nearDuplicate = best >= NEAR_DUPLICATE_SIMILARITY && best - competingProduct >= 0.01;
    double strongestItemScore = candidates.stream()
        .filter(item -> Objects.equals(item.getProduct().getProductId(), product.getProductId()))
        .mapToDouble(Item::getImageSimilarity).max().orElse(-1);
    boolean confident = nearDuplicate
        || (agreement && strongestItemScore >= STRONG_SIMILARITY && best - competingProduct >= PRODUCT_MARGIN);
    double competingCategoryReference = scoredItems.stream()
        .filter(item -> !Objects.equals(item.getProduct().getCategoryId(), product.getCategoryId()))
        .mapToDouble(item -> productScores.getOrDefault(item.getProduct().getProductId(), -1.0)).max().orElse(-1);
    double referenceScore = productScores.getOrDefault(product.getProductId(), -1.0);
    boolean supportedCategory = confident || agreement || (referenceScore >= CATEGORY_REFERENCE_MIN
        && competingCategoryReference >= 0 && referenceScore - competingCategoryReference >= CATEGORY_REFERENCE_MARGIN);
    var exact = confident
        ? candidates.stream().filter(item -> Objects.equals(item.getProduct().getProductId(), product.getProductId()))
            .filter(item -> score.applyAsDouble(item) >= Math.max(STRONG_SIMILARITY, best - RELATED_WINDOW))
            .limit(RESULTS_PER_TIER).toList()
        : List.<Item>of();
    // Once the leading product is supported by the nearest photos, cross-category resemblance is not useful.
    var related = candidates.stream().filter(item -> !exact.contains(item))
        .filter(item -> score.applyAsDouble(item) >= best - RELATED_WINDOW)
        .filter(
            item -> !supportedCategory || Objects.equals(item.getProduct().getCategoryId(), product.getCategoryId()))
        .limit(RESULTS_PER_TIER).toList();
    exact.forEach(item -> {
      item.setSearchMatchStatus("MATCH");
      item.setSearchReason("Strong visual match to this catalog breed or species.");
    });
    related
        .forEach(item -> item.setSearchReason("Visually similar catalog photo. The breed or species is unconfirmed."));
    return new Result(exact, related);
  }

  // 정규화된 벡터의 코사인 유사도 계산 (내적)
  private double cosineSimilarity(List<Double> a, List<Double> b) {

    // 임베딩 차원 확인
    if (a.size() != 512 || b.size() != 512) {
      throw new IllegalStateException("Invalid embedding dimension.");
    }

    // 내적 계산
    double dotProduct = 0.0;

    for (int i = 0; i < a.size(); i++) {
      dotProduct += a.get(i) * b.get(i);
    }

    return dotProduct;
  }
}
