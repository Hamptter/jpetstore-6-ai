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
        </div><%-- /#JpetMainContent --%>

<%-- Right rail keeps the existing return link above the independent AI artwork. --%>
<div id="JpetRightRail">
  <div id="JpetBackLinkSlot"></div>
<aside id="JpetSideAiBanner" aria-label="AI-generated featured pet artwork" hidden>
  <div id="JpetSideAiStatus" class="jpet-side-ai-status" role="status" aria-live="polite" hidden></div>
  <a id="JpetSideAiLink" href="#" aria-label="View recommended pet product" hidden>
    <img id="JpetSideAiImage" alt="AI-generated pet promotion" hidden />
  </a>
</aside>
</div><%-- /#JpetRightRail --%>
</div><%-- /#Content --%>

<div id="Footer">

<c:if test="${not empty recommendationBanner}">
  <div id="RecommendationArea">
    <%@ include file="RecommendationBanner.jsp" %>
  </div>
</c:if>
<div id="Banner"><c:if test="${sessionScope.accountBean != null }">
	<c:if test="${sessionScope.accountBean.authenticated}">
		<c:if test="${sessionScope.accountBean.account.bannerOption}">
          ${sessionScope.accountBean.account.bannerName}
        </c:if>
	</c:if>
</c:if></div>
<div id="PoweredBy">&nbsp;<a href="http://www.mybatis.org">www.mybatis.org</a>
</div>

</div>


<%-- Record only a new user click / search submission; never a reload or browser back/forward. --%>
<script>
(function () {
  function newEventId() {
    if (window.crypto && window.crypto.randomUUID) return window.crypto.randomUUID();
    // Secure random UUID fallback for older browsers.
    if (window.crypto && window.crypto.getRandomValues) {
      var bytes = new Uint8Array(16);
      window.crypto.getRandomValues(bytes);
      bytes[6] = (bytes[6] & 15) | 64;
      bytes[8] = (bytes[8] & 63) | 128;
      var hex = Array.prototype.map.call(bytes, function (b) {
        return ('0' + b.toString(16)).slice(-2);
      }).join('');
      return hex.slice(0, 8) + '-' + hex.slice(8, 12) + '-' + hex.slice(12, 16)
          + '-' + hex.slice(16, 20) + '-' + hex.slice(20);
    }
    return '';
  }
  var forms = document.querySelectorAll('form[data-rec-search="true"]');
  Array.prototype.forEach.call(forms, function (form) {
    form.addEventListener('submit', function () {
      form.elements.recEvent.value = newEventId();
    });
  });
}());
</script>

<script src="${pageContext.request.contextPath}/js/side-ai-banner.js?v=weighted-1" defer></script>
</body>
</html>
