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

        <form method="post" action="${pageContext.request.contextPath}/order/new">
            <input type="hidden" name="confirmed" value="true" />
            <c:if test="${not empty order.lineItems}">
                <section id="pet-naming" data-endpoint="${pageContext.request.contextPath}/order/pet-names"
                         data-token="<c:out value='${order.namingToken}'/>"
                         style="margin:20px auto;padding:16px;max-width:620px;border:1px solid #bbb;border-radius:8px;text-align:left">
                    <h2>Name Your New Companions (Optional)</h2>
                    <p>Choose a pet and give them a name, or continue without naming.</p>
                    <label for="naming-pet">Select a pet</label>
                    <select id="naming-pet">
                        <c:forEach var="line" items="${order.lineItems}">
                            <c:if test="${line.quantity gt 0}">
                                <c:forEach var="petIndex" begin="1" end="${line.quantity}">
                                    <c:url var="petImage" value="/${line.item.imagePath}"/>
                                    <option value="${line.lineNumber}:${petIndex}"
                                            data-image="<c:out value='${empty line.item.imagePath ? "" : petImage}'/>"
                                            data-description="<c:out value='${line.item.attribute1} ${line.item.attribute2} ${line.item.estimatedAgeStage}'/>">
                                        <c:out value="${line.item.product.name}"/> — <c:out value="${line.itemId}"/> (#${petIndex})
                                    </option>
                                </c:forEach>
                            </c:if>
                        </c:forEach>
                    </select>
                    <div style="margin:12px 0">
                        <img id="naming-photo" alt="Selected pet" width="100" hidden/>
                        <p id="naming-description"></p>
                    </div>
                    <label for="naming-preference">What kind of name are you looking for?</label><br/>
                    <textarea id="naming-preference" maxlength="500" rows="3" style="width:95%"
                              placeholder="e.g. A mysterious name inspired by winter"></textarea>
                    <fieldset id="naming-styles">
                        <legend>Or choose styles if you are not sure</legend>
                        <c:forEach var="style" items="${fn:split('Cute,Unique,Elegant,Funny,Simple,Nature-inspired,Appearance-based,Personality-based', ',')}">
                            <label style="display:inline-block;margin:4px"><input type="checkbox" value="${style}"/> <c:out value="${style}"/></label>
                        </c:forEach>
                    </fieldset>
                    <button id="naming-generate" type="button">Generate Names</button>
                    <p id="naming-status" role="status" aria-live="polite"></p>
                    <div id="naming-results"></div>
                    <label for="naming-name">Your pet's name</label>
                    <input id="naming-name" type="text" maxlength="60" placeholder="Choose or enter a name"/>
                    <p id="naming-summary" aria-live="polite"></p>
                    <div id="naming-values"></div>
                </section>
                <script src="${pageContext.request.contextPath}/js/pet-naming.js" defer></script>
            </c:if>
            <input type="submit" class="Button" value="Confirm" />
        </form>
    </div>

<%@ include file="../common/IncludeBottom.jsp"%>
