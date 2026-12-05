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
<style>
    #pagination {
        display: flex;
        justify-content: center;
        align-items: center;
        gap: 6px;
        margin: 25px 0;
    }

    #pagination button {
        padding: 8px 12px;
        border: 1px solid #cccccc;
        border-radius: 4px;
        background-color: white;
        color: #333333;
        cursor: pointer;
    }

    #pagination button:hover:not(:disabled) {
        background-color: #eeeeee;
    }

    #pagination button.active {
        background-color: #333333;
        color: white;
        font-weight: bold;
    }

    #pagination button:disabled {
        color: #bbbbbb;
        cursor: default;
    }
</style>

<%@ include file="../common/IncludeTop.jsp"%>

<div id="BackLink">
    <a href="${pageContext.request.contextPath}/catalog">
        Return to Main Menu
    </a>
</div>

<div id="Catalog">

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
        <c:when test="${empty itemList}">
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
            <p>${fn:length(itemList)} items found.</p>
            <c:if test="${searchType ne 'IMAGE'}">
                <p>Breed tendencies do not guarantee individual traits.</p>
            </c:if>
        </c:otherwise>
    </c:choose>

    <table>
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

        <c:forEach var="item" items="${itemList}">
            <tr class="search-item">

                <!-- 사진 -->
                <td>
                    <a href="${pageContext.request.contextPath}/catalog/viewItem?itemId=${item.itemId}">
                        <img src="${pageContext.request.contextPath}/${item.imagePath}"
                             alt="${item.product.name}"
                             loading="lazy"
                             style="width: 150px; height: 150px; object-fit: cover;">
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

            <td style="min-width:230px;max-width:360px;text-align:left">
                  <c:choose>
                    <c:when test="${not empty item.searchReason}">
                      <p><c:out value="${item.searchReason}"/></p>
                      <details><summary>Retrieved evidence</summary>
                        <c:forEach var="evidence" items="${item.searchEvidence}">
                          <p><c:out value="${evidence.quote}"/><br/>
                          <c:choose>
                            <c:when test="${not empty evidence.sourceUrl}"><a href="<c:out value='${evidence.sourceUrl}'/>" target="_blank" rel="noopener noreferrer"><c:out value="${evidence.sourceTitle}"/></a></c:when>
                            <c:otherwise><c:out value="${evidence.sourceTitle}"/></c:otherwise>
                          </c:choose></p>
                        </c:forEach>
                      </details>
                    </c:when>
                    <c:otherwise>Matches recorded catalog filters.</c:otherwise>
                  </c:choose>
                </td>
            </tr>
        </c:forEach>

        <c:if test="${empty itemList}">
            <tr>
                <td colspan="12">No items found.</td>
            </tr>
        </c:if>

    </table>
    <div id="pagination"></div>
</div>

<script>
    const itemsPerPage = 7;
    const items = document.querySelectorAll(".search-item");
    const totalPages = Math.ceil(items.length / itemsPerPage);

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

    // 처음에는 1페이지 표시
    showPage(1);
</script>

<%@ include file="../common/IncludeBottom.jsp"%>