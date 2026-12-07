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
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" language="java"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt"%>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>

<html lang="en">

<head>
    <link rel="StyleSheet" href="${pageContext.request.contextPath}/css/jpetstore.css" type="text/css" media="screen" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/pet-naming.css" type="text/css" media="screen" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/recommendation.css" type="text/css" media="screen" />
    <meta name="generator" content="HTML Tidy for Linux/x86 (vers 1st November 2002), see www.w3.org" />
    <title>JPetStore Demo</title>
    <meta content="text/html; charset=UTF-8" http-equiv="Content-Type" />
    <meta http-equiv="Cache-Control" content="max-age=0" />
    <meta http-equiv="Cache-Control" content="no-cache" />
    <meta http-equiv="expires" content="0" />
    <meta http-equiv="Expires" content="Tue, 01 Jan 1980 1:00:00 GMT" />
    <meta http-equiv="Pragma" content="no-cache" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/final-layout.css?v=1" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/unified-search.css?v=1" />
    <script defer src="${pageContext.request.contextPath}/js/unified-search.js?v=1"></script>
    <script defer src="${pageContext.request.contextPath}/js/weighted-rec-events.js?v=1"></script>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/search-results-polish.css?v=1" />
</head>

<body>

    <div id="Header">

        <div id="Logo">
            <div id="LogoContent"><a href="${pageContext.request.contextPath}/catalog"><img src="${pageContext.request.contextPath}/images/logo-topbar.gif" /></a></div>
        </div>

        <div id="Menu">
            <div id="MenuContent">
                <a href="${pageContext.request.contextPath}/cart"><img align="middle" name="img_cart" src="${pageContext.request.contextPath}/images/cart.gif" /></a>
                <img align="middle" src="${pageContext.request.contextPath}/images/separator.gif" />
                <c:choose>
                    <c:when test="${sessionScope.accountBean == null || !sessionScope.accountBean.authenticated}">
                        <a href="${pageContext.request.contextPath}/account">Sign In</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/account/signoff">Sign Out</a>
                        <img align="middle" src="${pageContext.request.contextPath}/images/separator.gif" />
                        <a href="${pageContext.request.contextPath}/account/edit">My Account</a>
                    </c:otherwise>
                </c:choose>
                <img align="middle" src="${pageContext.request.contextPath}/images/separator.gif" />
                <a href="${pageContext.request.contextPath}/help.html">?</a>
            </div>
        </div>

                <div id="Search">
            <div id="SearchContent">
                <form id="unifiedTextSearch" method="get"
                      action="${pageContext.request.contextPath}/catalog/search"
                      data-rec-search="true">

                    <input type="hidden" name="recEvent" value="" />

                    <div class="unified-search-input">
                        <input type="text" name="q" id="petSearchInput"
                               placeholder="Describe the pet you want..."
                               aria-label="Search pets" maxlength="1000"
                               value="<c:out value='${searchType eq "IMAGE" ? "" : searchQuery}'/>" />

                        <button type="button" id="imageSearchToggle"
                                aria-label="Search by image"
                                aria-controls="imageSearchPanel"
                                aria-expanded="false">
                            <svg viewBox="0 0 24 24" width="20" height="20"
                                 fill="none" stroke="currentColor" stroke-width="1.7">
                                <rect x="3" y="4" width="18" height="16" rx="3"/>
                                <circle cx="8.5" cy="9" r="1.5"/>
                                <path d="M4 17l5-5 4 4 3-3 5 5"/>
                            </svg>
                        </button>
                    </div>

                    <input type="submit" value="Search" />
                </form>

                <div id="imageSearchPanel" hidden>
                    <div class="image-panel-heading">
                        <strong>Search by image</strong>
                        <button type="button" id="closeImagePanel"
                                aria-label="Close">&times;</button>
                    </div>

                    <form id="imageSearchForm" data-rec-search="true" method="post"
                          action="${pageContext.request.contextPath}/catalog/searchItemsByImage"
                          enctype="multipart/form-data">

                        <input type="hidden" name="recEvent" value="" />
                        <input type="file" id="petImageFile"
                               name="file" accept="image/*" hidden required />

                        <button type="button" id="petDropZone">
                            <span class="drop-icon">&#128247;</span>
                            <strong>Drag &amp; drop a pet photo</strong>
                            <span>or click to browse</span>
                        </button>

                        <div id="petImagePreview" hidden>
                            <img id="petPreviewPhoto" alt="Selected pet photo" />
                            <div class="preview-info">
                                <span id="petPreviewName"></span>
                                <button type="button" id="removePetImage">
                                    Remove
                                </button>
                            </div>
                            <input type="submit" value="Search by image" />
                        </div>

                        <span id="petImageError" role="alert"></span>
                    </form>
                </div>
            </div>
        </div>
        <div id="QuickLinks">
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=FISH"><img src="${pageContext.request.contextPath}/images/sm_fish.gif" /></a>
            <img src="${pageContext.request.contextPath}/images/separator.gif" />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=DOGS"><img src="${pageContext.request.contextPath}/images/sm_dogs.gif" /></a>
            <img src="${pageContext.request.contextPath}/images/separator.gif" />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=REPTILES"><img src="${pageContext.request.contextPath}/images/sm_reptiles.gif" /></a>
            <img src="${pageContext.request.contextPath}/images/separator.gif" />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=CATS"><img src="${pageContext.request.contextPath}/images/sm_cats.gif" /></a>
            <img src="${pageContext.request.contextPath}/images/separator.gif" />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=BIRDS"><img src="${pageContext.request.contextPath}/images/sm_birds.gif" /></a>
            <img src="${pageContext.request.contextPath}/images/separator.gif" alt="" />
            <a href="${pageContext.request.contextPath}/catalog/viewCategory?categoryId=SMALLPETS"><img src="${pageContext.request.contextPath}/images/sm_smallpets.gif" alt="Small Pets" /></a>
            <img src="${pageContext.request.contextPath}/images/separator.gif" alt="" />
            <a href="${pageContext.request.contextPath}/catalog/all"><img src="${pageContext.request.contextPath}/images/sm_all.gif" alt="All Products" /></a>
        </div>

    </div>

    <div id="Content">
        <div id="JpetMainContent">
        <c:if test="${not empty message}">
            <ul class="messages"><li>${message}</li></ul>
        </c:if>
