<%@ include file="../common/IncludeTop.jsp"%>
<div id="BackLink"><a href="${pageContext.request.contextPath}/catalog">Return to Main Menu</a></div>
<div id="Catalog" class="all-products-view">
  <h2>All Products</h2>
  <p>Explore all <c:out value="${productList.size()}" /> animal breeds and species.</p>
  <div class="all-products-grid">
    <c:forEach var="product" items="${productList}">
      <a class="all-product-tile" href="${pageContext.request.contextPath}/catalog/viewProduct?productId=${product.productId}">
        <c:choose>
          <c:when test="${not empty productImages[product.productId]}">
            <img class="all-product-photo" src="${pageContext.request.contextPath}/images/${productImages[product.productId]}" alt="" loading="lazy" />
          </c:when>
          <c:otherwise><span class="all-product-photo no-photo">&#128062;</span></c:otherwise>
        </c:choose>
        <span class="all-product-name"><c:out value="${product.name}" /></span>
        <span class="all-product-category"><c:out value="${product.categoryId}" /></span>
      </a>
    </c:forEach>
  </div>
</div>
<%@ include file="../common/IncludeBottom.jsp"%>
