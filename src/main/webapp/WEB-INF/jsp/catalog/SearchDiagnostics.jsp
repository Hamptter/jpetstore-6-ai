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
<div id="Catalog" style="text-align:left;padding:1rem;max-width:1200px;margin:auto">
  <h2>Search diagnostics</h2>
  <p>Local development view. Latest 100 completed searches; cleared when the server restarts. Times are UTC.</p>
  <p><a href="${pageContext.request.contextPath}/catalog/searchDiagnostics">Refresh</a> |
     <a href="${pageContext.request.contextPath}/catalog">Return to catalog</a></p>
  <p>EXACT / LOCAL: no AI needed. AI_GROUPED: OR between groups, AND inside each group.
     Inspect EFFECTIVE_PLAN, GROUP_DB, RAG_MODEL_RESPONSE, REJECT and FINAL_ITEM_IDS.</p>
  <c:if test="${empty searchTraces}"><p>No searches recorded yet.</p></c:if>
  <c:forEach var="trace" items="${searchTraces}">
    <section id="${trace.id}" style="border:1px solid #ccc;padding:12px;margin:14px 0;background:#fff;color:#222">
      <h3><c:out value="${trace.query}"/></h3>
      <p><c:out value="${trace.status}"/> | <c:out value="${trace.route}"/> |
         Results: ${trace.resultCount} | API calls: ${trace.apiCalls} | ${trace.elapsedMs} ms</p>
      <p><c:out value="${trace.time}"/> | ID: <c:out value="${trace.id}"/></p>
      <details><summary>Conditions and processing details</summary>
        <pre style="white-space:pre-wrap;overflow-wrap:anywhere;font-size:13px"><c:out value="${trace.details}"/></pre>
      </details>
    </section>
  </c:forEach>
</div>
<%@ include file="../common/IncludeBottom.jsp"%>
