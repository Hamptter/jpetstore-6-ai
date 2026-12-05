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

import org.mybatis.jpetstore.domain.Item;
import org.mybatis.jpetstore.mapper.ItemMapper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageSearchService {

  private final ImageEmbeddingService imageEmbeddingService;
  private final ItemMapper itemMapper;

  private final ObjectMapper objectMapper = new ObjectMapper();

  public ImageSearchService(ImageEmbeddingService imageEmbeddingService, ItemMapper itemMapper) {

    this.imageEmbeddingService = imageEmbeddingService;
    this.itemMapper = itemMapper;
  }

  // 이미지 검색
  public List<Item> searchItemsByImage(MultipartFile file) throws IOException {

    // 1. 사용자 이미지 임베딩 추출
    List<Double> queryEmbedding = imageEmbeddingService.getEmbedding(file);

    // 2. DB에 저장된 상품 조회
    List<Item> items = itemMapper.getItemsWithImageEmbedding();

    // 3. 각 상품의 유사도 계산
    for (Item item : items) {

      // DB 문자열을 숫자 리스트로 변환
      List<Double> itemEmbedding = objectMapper.readValue(item.getItemImageEmbedding(),
          new TypeReference<List<Double>>() {
          });

      // 코사인 유사도 계산
      double similarity = cosineSimilarity(queryEmbedding, itemEmbedding);

      // 상품 객체에 유사도 저장
      item.setImageSimilarity(similarity);
    }

    // 4. 유사도 내림차순 정렬
    items.sort(Comparator.comparingDouble(Item::getImageSimilarity).reversed());

    // 5. 유사도 0.5 이상인 상품을 최대 3개 반환
    return items.stream().filter(item -> item.getImageSimilarity() >= 0.5).limit(3).toList();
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