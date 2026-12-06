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
<%@ page pageEncoding="UTF-8" %>
<%@ include file="../common/IncludeTop.jsp"%>

<div id="BackLink"><a href="${pageContext.request.contextPath}/catalog">Return to Main Menu</a></div>

    <div id="Catalog">Please confirm the information below and then press continue...

        <table>
            <tr>
                <th align="center" colspan="2">
                    <font size="4"><b>Order</b></font>
                    <br />
                    <font size="3"><b>${order.formattedOrderDate}</b></font>
                </th>
            </tr>

            <tr>
                <th colspan="2">Billing Address</th>
            </tr>
            <tr>
                <td>First name:</td>
                <td><c:out value="${order.billToFirstName}" /></td>
            </tr>
            <tr>
                <td>Last name:</td>
                <td><c:out value="${order.billToLastName}" /></td>
            </tr>
            <tr>
                <td>Address 1:</td>
                <td><c:out value="${order.billAddress1}" /></td>
            </tr>
            <tr>
                <td>Address 2:</td>
                <td><c:out value="${order.billAddress2}" /></td>
            </tr>
            <tr>
                <td>City:</td>
                <td><c:out value="${order.billCity}" /></td>
            </tr>
            <tr>
                <td>State:</td>
                <td><c:out value="${order.billState}" /></td>
            </tr>
            <tr>
                <td>Zip:</td>
                <td><c:out value="${order.billZip}" /></td>
            </tr>
            <tr>
                <td>Country:</td>
                <td><c:out value="${order.billCountry}" /></td>
            </tr>
            <tr>
                <th colspan="2">Shipping Address</th>
            </tr>
            <tr>
                <td>First name:</td>
                <td><c:out value="${order.shipToFirstName}" /></td>
            </tr>
            <tr>
                <td>Last name:</td>
                <td><c:out value="${order.shipToLastName}" /></td>
            </tr>
            <tr>
                <td>Address 1:</td>
                <td><c:out value="${order.shipAddress1}" /></td>
            </tr>
            <tr>
                <td>Address 2:</td>
                <td><c:out value="${order.shipAddress2}" /></td>
            </tr>
            <tr>
                <td>City:</td>
                <td><c:out value="${order.shipCity}" /></td>
            </tr>
            <tr>
                <td>State:</td>
                <td><c:out value="${order.shipState}" /></td>
            </tr>
            <tr>
                <td>Zip:</td>
                <td><c:out value="${order.shipZip}" /></td>
            </tr>
            <tr>
                <td>Country:</td>
                <td><c:out value="${order.shipCountry}" /></td>
            </tr>

        </table>

        <form method="post" accept-charset="UTF-8" action="${pageContext.request.contextPath}/order/new">
            <input type="hidden" name="confirmed" value="true" />
            <c:if test="${not empty order.lineItems}">
                <section id="pet-naming" data-endpoint="${pageContext.request.contextPath}/order/pet-names"
                         data-token="<c:out value='${order.namingToken}'/>"
                         class="pet-naming-card">
                    <header class="pet-naming-header">
                        <span class="pet-naming-mark"><svg class="pet-naming-paw" viewBox="0 0 40 40" width="32" height="32" aria-hidden="true" focusable="false"><ellipse cx="9" cy="14" rx="4" ry="5" transform="rotate(-25 9 14)"/><ellipse cx="16" cy="8" rx="4" ry="5"/><ellipse cx="25" cy="8" rx="4" ry="5"/><ellipse cx="32" cy="14" rx="4" ry="5" transform="rotate(25 32 14)"/><path d="M20 17 C14 17 7 25 8 30 C9 37 15 34 20 32 C25 34 31 37 32 30 C33 25 26 17 20 17 Z"/></svg></span>
                        <div>
                            <span class="pet-naming-eyebrow">A little personal touch</span>
                            <h2>Name Your New Companions <span class="pet-naming-optional">Optional</span></h2>
                            <p>Give each pet a special name, or continue without naming.</p>
                        </div>
                    </header>
                    <label for="naming-pet" class="pet-naming-label">Select your pet</label>
                    <select id="naming-pet">
                        <c:forEach var="line" items="${order.lineItems}">
                            <c:if test="${line.quantity gt 0}">
                                <c:forEach var="petIndex" begin="1" end="${line.quantity}">
                                    <c:url var="petImage" value="/${line.item.imagePath}"/>
                                    <option value="${line.lineNumber}:${petIndex}"
                                            data-image="<c:out value='${empty line.item.imagePath ? "" : petImage}'/>"
                                            data-breed="<c:out value='${line.item.product.name}'/>"
                                            data-description="<c:out value='${line.item.attribute1} ${line.item.attribute2} ${line.item.estimatedAgeStage}'/>">
                                        <c:out value="${line.item.product.name}"/> - <c:out value="${line.itemId}"/> (#${petIndex})
                                    </option>
                                </c:forEach>
                            </c:if>
                        </c:forEach>
                    </select>
                    <div class="pet-naming-profile">
                        <img id="naming-photo" alt="Selected pet" width="100" hidden/>
                        <span id="naming-placeholder" class="pet-naming-mark" hidden><svg class="pet-naming-paw" viewBox="0 0 40 40" width="32" height="32" aria-hidden="true" focusable="false"><ellipse cx="9" cy="14" rx="4" ry="5" transform="rotate(-25 9 14)"/><ellipse cx="16" cy="8" rx="4" ry="5"/><ellipse cx="25" cy="8" rx="4" ry="5"/><ellipse cx="32" cy="14" rx="4" ry="5" transform="rotate(25 32 14)"/><path d="M20 17 C14 17 7 25 8 30 C9 37 15 34 20 32 C25 34 31 37 32 30 C33 25 26 17 20 17 Z"/></svg></span>
                        <div class="pet-naming-profile-info">
                            <strong id="naming-breed"></strong>
                            <p id="naming-description"></p>
                        </div>
                    </div>
                    <label class="pet-naming-label" for="naming-preference">What kind of name are you looking for?</label>
                    <textarea id="naming-preference" maxlength="500" rows="3"
                              placeholder="e.g. Something warm, cozy and inspired by autumn"></textarea>
                    <fieldset id="naming-styles">
                        <legend>Or choose styles if you are not sure</legend>
                        <c:forEach var="style" items="${fn:split('Cute,Unique,Elegant,Funny,Simple,Nature-inspired,Appearance-based,Personality-based', ',')}">
                            <label class="pet-naming-chip"><input type="checkbox" value="${style}"/><span><c:out value="${style}"/></span></label>
                        </c:forEach>
                    </fieldset>
                    <button id="naming-generate" type="button" class="pet-naming-primary">Generate Names</button>
                    <p id="naming-status" role="status" aria-live="polite"></p>
                    <div id="naming-results" aria-label="Suggested names"></div>
                    <div class="pet-naming-chosen">
                        <label class="pet-naming-label" for="naming-name">Your pet's name</label>
                        <div class="pet-naming-name-row">
                            <input id="naming-name" type="text" maxlength="60" placeholder="Choose or enter a name"/>
                            <button id="naming-clear" type="button" class="pet-naming-secondary">Clear</button>
                        </div>
                        <p class="pet-naming-hint">You can edit any suggestion or leave this blank.</p>
                        <div class="pet-naming-progress-row">
                            <p id="naming-summary" aria-live="polite"></p>
                            <progress id="naming-progress" value="0" max="1" aria-label="Pets named"></progress>
                        </div>
                        <div id="naming-values"></div>
                    </div>
                </section>
                <script src="${pageContext.request.contextPath}/js/pet-naming.js" defer></script>
            </c:if>
            <input type="submit" class="Button" id="pet-naming-confirm" value="Confirm Order" />
        </form>
    </div>

<%@ include file="../common/IncludeBottom.jsp"%>
