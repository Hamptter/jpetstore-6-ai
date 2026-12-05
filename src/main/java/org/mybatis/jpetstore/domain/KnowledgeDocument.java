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

/** A persisted, attributable passage retrieved for a catalog product. */
public class KnowledgeDocument implements java.io.Serializable {
  private static final long serialVersionUID = 1L;
  private String documentId, productId, topic, body, sourceTitle, sourceUrl;

  public String getDocumentId() {
    return documentId;
  }

  public void setDocumentId(String value) {
    documentId = value;
  }

  public String getProductId() {
    return productId;
  }

  public void setProductId(String value) {
    productId = value;
  }

  public String getTopic() {
    return topic;
  }

  public void setTopic(String value) {
    topic = value;
  }

  public String getBody() {
    return body;
  }

  public void setBody(String value) {
    body = value;
  }

  public String getSourceTitle() {
    return sourceTitle;
  }

  public void setSourceTitle(String value) {
    sourceTitle = value;
  }

  public String getSourceUrl() {
    return sourceUrl;
  }

  public void setSourceUrl(String value) {
    sourceUrl = value;
  }
}
