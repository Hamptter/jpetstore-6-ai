<%@ page pageEncoding="UTF-8" %>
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
<%@ include file="../common/IncludeTop.jsp"%>

<div id="BackLink">
    <a href="${pageContext.request.contextPath}/catalog">
        Return to Main Menu
    </a>
</div>

<div id="Catalog" class="search-results-page">
    <c:set var="tieredSearch" value="${naturalSearch or searchType eq 'IMAGE'}"/>

    <h2>Search Results</h2>
    <c:if test="${showSearchDiagnostics}">
      <p><a href="${pageContext.request.contextPath}/catalog/searchDiagnostics#${searchTraceId}">Inspect this search (local)</a></p>
    </c:if>

    <c:choose>
        <c:when test="${searchType eq 'IMAGE'}">
            <p>Search:</p>
            <img src="data:<c:out value='${searchImageType}'/>;base64,<c:out value='${searchImage}'/>"
                 alt="Search image"
                 style="max-width: 180px;
                    max-height: 180px;
                    object-fit: contain;" />
        </c:when>

        <c:otherwise>
            <p>Search: <c:out value="${searchQuery}"/></p>
        </c:otherwise>
    </c:choose>
    <c:choose>
      <c:when test="${not empty searchError}"><p role="alert"><c:out value="${searchError}"/></p></c:when>
        <c:when test="${empty itemList and empty relatedItems}">
            <c:choose>
                <c:when test="${searchType eq 'IMAGE'}">
                    <p>No matching items were found.</p>
                </c:when>
                <c:otherwise>
                    <p>No supported matches were found. Some requested details may not be recorded in our catalog.</p>
                </c:otherwise>
            </c:choose>
        </c:when>
        <c:otherwise>
            <c:choose>
              <c:when test="${tieredSearch}">
                <p class="search-result-count">${fn:length(itemList)} exact matches<c:if test="${not empty relatedItems}"> &middot; ${fn:length(relatedItems)} related matches</c:if></p>
              </c:when>
              <c:otherwise><p class="search-result-count">${fn:length(itemList)} items found.</p></c:otherwise>
            </c:choose>
            <c:if test="${searchType ne 'IMAGE'}">
                <p>Breed tendencies do not guarantee individual traits.</p>
            </c:if>
        </c:otherwise>
    </c:choose>

    <c:if test="${tieredSearch and empty searchError and (not empty itemList or not empty relatedItems)}">
      <div class="search-result-tabs" role="group" aria-label="Search result type"
           data-image-search="${searchType eq 'IMAGE'}">
        <button type="button" id="exactTab" aria-pressed="true">Exact matches (${fn:length(itemList)})</button>
        <button type="button" id="relatedTab" aria-pressed="false">Related matches (${fn:length(relatedItems)})</button>
        <span id="resultTierNote" role="status" aria-live="polite"></span>
      </div>
      <c:choose>
        <c:when test="${searchType eq 'IMAGE'}">
          <p class="search-result-help">Exact matches have strong visual evidence for the catalog breed or species. Related matches are visually similar, with uncertain identification.</p>
        </c:when>
        <c:otherwise>
          <p class="search-result-help">Related matches meet the recorded filters, but other requirements may not be confirmed. Color similarity is estimated from catalog descriptions, not measured from photos.</p>
        </c:otherwise>
      </c:choose>
    </c:if>
    <div class="search-result-table-wrap" tabindex="0" role="region" aria-label="Search results table">
    <table class="search-result-table">
        <tr>
            <th>Image</th>
            <th>Item ID</th>
            <th>Product ID</th>
            <th>Category</th>
            <th>Name</th>
            <th>Color &amp; Pattern</th>
            <th>Size</th>
            <th>Age Stage</th>
            <th>Activity Level</th>
            <th>Care Level</th>
            <th>List Price</th>
            <th>Why this matches</th>
        </tr>

        <c:forEach var="item" items="${tieredSearch ? displayItems : itemList}">
            <tr class="search-item" data-tier="${item.searchMatchStatus eq 'MATCH' ? 'exact' : 'related'}">

                <!-- 사진 -->
                <td>
                    <a href="${pageContext.request.contextPath}/catalog/viewItem?itemId=${item.itemId}">
                        <img src="${pageContext.request.contextPath}/${item.imagePath}"
                             alt="${item.product.name}"
                             loading="lazy"
                             class="search-pet-photo">
                    </a>
                </td>

                <!-- Item ID -->
                <td>
                    <b>
                        <a href="${pageContext.request.contextPath}/catalog/viewItem?itemId=${item.itemId}">
                                ${item.itemId}
                        </a>
                    </b>
                </td>

                <!-- Product ID -->
                <td>
                    <a href="${pageContext.request.contextPath}/catalog/viewProduct?productId=${item.product.productId}">
                            ${item.product.productId}
                    </a>
                </td>

                <!-- Category -->
                <td>${item.product.categoryId}</td>

                <!-- Name -->
                <td>${item.product.name}</td>

                <!-- Color & Pattern -->
                <td>${item.attribute1}</td>

                <!-- Size -->
                <td>${item.product.sizeType}</td>

                <!-- Age Stage -->
                <td>${item.estimatedAgeStage}</td>

                <!-- Activity Level -->
                <td>${item.product.activityLevel}</td>

                <!-- Care Level -->
                <td>${item.product.careLevel}</td>

                <!-- List Price -->
                <td>
                    <fmt:formatNumber
                            value="${item.listPrice}"
                            pattern="$#,##0.00"/>
                </td>

            <td class="search-match-cell">
                  <c:if test="${naturalSearch}">
                    <p class="search-match-label"><strong><c:choose>
                      <c:when test="${item.searchMatchStatus eq 'MATCH'}">Exact match</c:when>
                      <c:when test="${item.searchMatchStatus eq 'MISMATCH'}">Related - conflicting evidence</c:when>
                      <c:otherwise>Related - additional requirement unverified</c:otherwise>
                    </c:choose></strong></p>
                    <c:if test="${not empty item.searchFilterSummary}"><p class="search-match-meta"><small>Search criteria: <c:out value="${item.searchFilterSummary}"/></small></p></c:if>
                    <c:if test="${not empty item.searchPreferenceSummary}"><p class="search-match-meta"><small>Preferences: <c:out value="${item.searchPreferenceSummary}"/></small></p></c:if>
                  </c:if>
                  <c:choose>
                    <c:when test="${not empty item.searchReason}">
                      <p class="search-match-reason"><c:out value="${item.searchReason}"/></p>
                      <c:if test="${not empty item.searchEvidence}">
                      <details class="search-match-evidence"><summary>Retrieved evidence</summary>
                        <c:forEach var="evidence" items="${item.searchEvidence}">
                          <p><c:out value="${evidence.quote}"/><br/>
                          <c:choose>
                            <c:when test="${not empty evidence.sourceUrl}"><a href="<c:out value='${evidence.sourceUrl}'/>" target="_blank" rel="noopener noreferrer"><c:out value="${evidence.sourceTitle}"/></a></c:when>
                            <c:otherwise><c:out value="${evidence.sourceTitle}"/></c:otherwise>
                          </c:choose></p>
                        </c:forEach>
                      </details>
                      </c:if>
                    </c:when>
                    <c:otherwise>Matches recorded catalog filters.</c:otherwise>
                  </c:choose>
                </td>
            </tr>
        </c:forEach>

        <c:if test="${empty itemList and empty relatedItems}">
            <tr>
                <td colspan="12">No items found.</td>
            </tr>
        </c:if>

    </table>
    </div>
    <div id="pagination"></div>
</div>

<script>
    const itemsPerPage = 7;
    const allItems = Array.from(document.querySelectorAll(".search-item"));
    const exactTab = document.getElementById("exactTab");
    const relatedTab = document.getElementById("relatedTab");
    let items = allItems;
    let totalPages = Math.ceil(items.length / itemsPerPage);

    let currentPage = 1;

    function showPage(page) {
        if (page < 1 || page > totalPages) {
            return;
        }

        currentPage = page;

        const start = (page - 1) * itemsPerPage;
        const end = start + itemsPerPage;

        // 현재 페이지에 해당하는 상품만 표시
        items.forEach((item, index) => {
            if (index >= start && index < end) {
                item.style.display = "";
            } else {
                item.style.display = "none";
            }
        });

        renderPagination();
    }

    function renderPagination() {
        const pagination = document.getElementById("pagination");

        pagination.innerHTML = "";

        // 페이지가 1개 이하라면 페이지 번호 표시하지 않음
        if (totalPages <= 1) {
            return;
        }

        // 이전 페이지 버튼
        createPageButton(
            "Previous",
            currentPage - 1,
            currentPage === 1
        );

        // 페이지 번호 버튼
        for (let i = 1; i <= totalPages; i++) {
            createPageButton(i, i, false);
        }

        // 다음 페이지 버튼
        createPageButton(
            "Next",
            currentPage + 1,
            currentPage === totalPages
        );
    }

    function createPageButton(label, page, disabled) {
        const button = document.createElement("button");

        button.type = "button";
        button.textContent = label;
        button.disabled = disabled;

        if (label === currentPage) {
            button.classList.add("active");
        }

        button.addEventListener("click", () => {
            showPage(page);
        });

        document.getElementById("pagination").appendChild(button);
    }

    function chooseTier(tier) {
        items = allItems.filter(row => row.dataset.tier === tier);
        allItems.forEach(row => row.style.display = "none");
        totalPages = Math.ceil(items.length / itemsPerPage);
        currentPage = 1;
        exactTab.setAttribute("aria-pressed", String(tier === "exact"));
        relatedTab.setAttribute("aria-pressed", String(tier === "related"));
        const imageSearch = exactTab.parentElement.dataset.imageSearch === "true";
        document.getElementById("resultTierNote").textContent = items.length === 0 ? "No items in this group." :
          imageSearch ? (tier === "exact" ? "Strong visual matches." : "Visually similar candidates.") :
          tier === "exact" ? "All required conditions are supported by the recorded catalog." : "Additional conditions may be unverified or contradicted.";
        if (totalPages > 0) showPage(1); else renderPagination();
    }
    if (exactTab && relatedTab) {
        exactTab.addEventListener("click", () => chooseTier("exact"));
        relatedTab.addEventListener("click", () => chooseTier("related"));
        chooseTier(allItems.some(row => row.dataset.tier === "exact") ? "exact" : "related");
    } else showPage(1);
</script>

<%@ include file="../common/IncludeBottom.jsp"%>
