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

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

@Service
public class ImageEmbeddingService {

  private final RestTemplate restTemplate = new RestTemplate();

  private static final String PYTHON_SERVER_URL = "http://127.0.0.1:8000/embedding";

  public List<Double> getEmbedding(MultipartFile file) throws IOException {

    // 1. 이미지 파일을 전송 가능한 형태로 변환
    ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
      @Override
      public String getFilename() {
        return file.getOriginalFilename();
      }
    };

    // 2. 요청 Body 구성
    MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
    body.add("file", resource);

    // 3. 요청 Header 구성
    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.MULTIPART_FORM_DATA);

    // 4. HTTP 요청 객체 생성
    HttpEntity<MultiValueMap<String, Object>> request = new HttpEntity<>(body, headers);

    // 5. Python 서버로 POST 요청
    ResponseEntity<Map> response = restTemplate.postForEntity(PYTHON_SERVER_URL, request, Map.class);

    // 6. 응답에서 임베딩 추출
    Map responseBody = response.getBody();

    if (responseBody == null || responseBody.get("embedding") == null) {
      throw new IllegalStateException("Embedding response is empty.");
    }

    List<Double> embedding = (List<Double>) responseBody.get("embedding");

    return embedding;
  }
}
