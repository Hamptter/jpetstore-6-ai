<%--

       Copyright 2010-2026 the original author or authors.

       Licensed under the Apache License, Version 2.0 (the "License");
       you may not use this file except in compliance with the License.
       You may obtain a copy of the License at

          https://www.apache.org/licenses/LICENSE-2.0

       Unless required by applicable law or agreed to in writing, software
       distributed under the License is distributed on an "AS IS" BASIS,
       WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
       See the License for the specific language governing permissions and
       limitations under the License.

--%>
<c:choose>
  <c:when test="${not empty recommendationBanner.categoryId}">
    <c:url var="recommendationProductUrl" value="/catalog/viewCategory">
      <c:param name="categoryId" value="${recommendationBanner.categoryId}" />
    </c:url>
  </c:when>
  <c:otherwise>
    <c:url var="recommendationProductUrl" value="/catalog/viewProduct">
      <c:param name="productId" value="${recommendationBanner.productId}" />
    </c:url>
  </c:otherwise>
</c:choose>
<c:url var="recommendationImageUrl" value="/images/${recommendationBanner.imageFile}" />
<c:url var="recommendationBackgroundUrl" value="/images/recommendation/${recommendationBanner.category}.png" />
<a class="recommendation-card theme-${recommendationBanner.category}" href="${recommendationProductUrl}"
   style="background-image:url('${recommendationBackgroundUrl}')">
  <span class="recommendation-photo${recommendationBanner.modernPhoto ? ' recommendation-photo-modern' : ''}"><img src="${recommendationImageUrl}" alt="" /></span>
  <svg class="recommendation-rays" width="40" height="40" viewBox="0 0 40 40" aria-hidden="true"><path d="M5 28 1 24 M15 15 11 8 M28 10 27 2" fill="none" stroke="currentColor" stroke-width="3" stroke-linecap="round"/></svg>
  <span class="recommendation-copy">
    <span class="recommendation-title"><c:out value="${recommendationBanner.name}" /></span>
    <svg class="recommendation-divider" width="190" height="24" viewBox="0 0 190 24" aria-hidden="true">
      <path d="M3 8 Q42 18 78 12 M112 12 Q148 18 187 8" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"/>
      <g transform="translate(95 11)" stroke="currentColor" stroke-width="1.35" stroke-linejoin="round" stroke-linecap="round">
        <c:choose>
          <c:when test="${recommendationBanner.category == 'dogs'}">
            <!-- Dog bone -->
            <path d="M-12 -2 Q-17 -8 -19 -3 Q-20 0 -17 2 Q-20 5 -17 8 Q-14 10 -11 5 L11 5 Q14 10 17 8 Q20 5 17 2 Q20 0 19 -3 Q17 -8 12 -2 Z" fill="none"/>
          </c:when>
          <c:when test="${recommendationBanner.category == 'cats'}">
            <!-- Yarn ball: contained in the divider gap, never overlaps the title/tagline -->
            <circle cx="0" cy="0" r="8.2" fill="none"/>
            <path d="M-6 -5 Q3 -7 7 3 M-8 -1 Q2 -1 4 8 M-5 6 Q-3 -4 4 -7 M-7 3 Q1 3 6 -4 M7 6 q6 1 6 -3" fill="none"/>
          </c:when>
          <c:when test="${recommendationBanner.category == 'fish'}">
            <!-- Air bubbles -->
            <circle cx="-7" cy="4" r="3.3" fill="none"/><circle cx="3" cy="-4" r="5.2" fill="none"/><circle cx="10" cy="6" r="2.2" fill="none"/>
          </c:when>
          <c:when test="${recommendationBanner.category == 'birds'}">
            <!-- Feather -->
            <path d="M-11 9 Q-8 -12 11 -8 Q14 4 -11 9 Z M-11 9 Q-1 -1 10 -8 M-4 2 L-5 -5 M3 -3 L9 -1" fill="none"/>
          </c:when>
          <c:when test="${recommendationBanner.category == 'reptiles'}">
            <!-- Scale diamonds -->
            <path d="M-13 0 L-8 -6 L-3 0 L-8 6 Z M-2 0 L3 -6 L8 0 L3 6 Z M9 0 L13 -4 L17 0 L13 4 Z" fill="none"/>
          </c:when>
          <c:when test="${recommendationBanner.category == 'smallpets'}">
            <!-- Seeds, not sprouts -->
            <ellipse cx="-9" cy="2" rx="3" ry="5" transform="rotate(-23 -9 2)" fill="none"/>
            <ellipse cx="0" cy="-2" rx="3.2" ry="5.5" transform="rotate(18 0 -2)" fill="none"/>
            <ellipse cx="9" cy="2" rx="3" ry="5" transform="rotate(-23 9 2)" fill="none"/>
          </c:when>
          <c:otherwise><circle r="4" fill="none"/></c:otherwise>
        </c:choose>
      </g>
    </svg>
    <span class="recommendation-tagline"><c:out value="${recommendationBanner.tagline}" /></span>
  </span>
</a>
