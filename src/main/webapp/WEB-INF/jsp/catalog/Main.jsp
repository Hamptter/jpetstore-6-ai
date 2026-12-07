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
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/catalog-orbit.css?v=20261205-4" />

<div id="Welcome">
    <div id="WelcomeContent">
        <c:if test="${sessionScope.accountBean != null }">
            <c:if test="${sessionScope.accountBean.authenticated}">
                Welcome ${sessionScope.accountBean.account.firstName}!
            </c:if>
        </c:if>
    </div>
</div>

<div id="Main">
    <div id="Sidebar">
        <div id="SidebarContent">
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=FISH"><img src="${pageContext.request.contextPath}/images/fish_icon.gif" /></a> <br />
            Saltwater, Freshwater <br />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=DOGS"><img src="${pageContext.request.contextPath}/images/dogs_icon.gif" /></a> <br />
            Various Breeds <br />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=CATS"><img src="${pageContext.request.contextPath}/images/cats_icon.gif" /></a> <br />
            Various Breeds, Exotic Varieties <br />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=REPTILES"><img src="${pageContext.request.contextPath}/images/reptiles_icon.gif" /></a> <br />
            Lizards, Turtles, Snakes <br />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=BIRDS"><img src="${pageContext.request.contextPath}/images/birds_icon.gif" /></a> <br />
            Exotic Varieties <br />
            <a class="smallpets-category-label" href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=SMALLPETS">Small Pets</a> <br />
            Rabbits, Hamsters and More
        </div>
    </div>

    <div id="MainImage">
        <div id="MainImageContent">
            <div class="catalog-orbit" aria-label="Browse pet categories">
                <svg class="catalog-orbit-lines" viewBox="0 0 440 420" aria-hidden="true" focusable="false">
                    <g stroke="#202020" stroke-width="2" fill="none">
                        <path d="M132 190 L45 225 M168 228 L105 304 M197 247 L166 366 M243 247 L274 366 M272 228 L335 304 M308 190 L395 225" />
                    </g>
                </svg>
                <a class="catalog-animal catalog-parrot" href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=BIRDS" aria-label="Birds" title="Birds"></a>
                <a class="catalog-animal catalog-fish" href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=FISH" aria-label="Fish" title="Fish"></a>
                <a class="catalog-animal catalog-dog" href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=DOGS" aria-label="Dogs" title="Dogs"></a>
                <a class="catalog-animal catalog-reptile" href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=REPTILES" aria-label="Reptiles" title="Reptiles"></a>
                <a class="catalog-hamster" href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=SMALLPETS" aria-label="Small Pets" title="Small Pets">
                    <span class="catalog-hamster-frame"><img src="${pageContext.request.contextPath}/images/smallpets-hamster.png" alt="Small Pets: hamster" /></span>
                </a>
                <a class="catalog-animal catalog-cat" href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=CATS" aria-label="Cats" title="Cats"></a>
                <a class="catalog-animal catalog-bird" href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=BIRDS" aria-label="Birds" title="Birds"></a>
            </div>
        </div>
    </div>

    <div id="Separator">&nbsp;</div>
</div>

<%@ include file="../common/IncludeBottom.jsp"%>
