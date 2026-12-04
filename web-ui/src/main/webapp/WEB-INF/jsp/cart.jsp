<%@ page pageEncoding="UTF-8" %>
<%@ include file="common/header.jspf" %>

<section class="container section">
    <h1 class="page-title">${title}</h1>

    <div class="cart-layout">
        <div class="card">
            <div id="cartItems"></div>
        </div>

        <aside class="card checkout">
            <h2>Delivery details</h2>
            <form id="checkoutForm" novalidate>
                <fieldset class="fieldset">
                    <legend>Contact</legend>
                    <label>Full name *
                        <input class="input" name="customerName" required minlength="2" maxlength="50" autocomplete="name"
                               value="<c:out value='${userName}'/>">
                    </label>
                    <label>Mobile number
                        <input class="input" name="phone" value="${userId}" readonly>
                    </label>
                    <label>Email (Gmail) *
                        <input class="input" name="email" type="email" required maxlength="100" autocomplete="email"
                               placeholder="yourname@gmail.com">
                    </label>
                </fieldset>

                <fieldset class="fieldset">
                    <legend>Delivery address</legend>
                    <label>House / Flat no., Building, Street *
                        <input class="input" name="addressLine1" required maxlength="150" autocomplete="address-line1"
                               placeholder="12-3/A, Green Residency, MG Road">
                    </label>
                    <label>Area / Landmark
                        <input class="input" name="addressLine2" maxlength="150" autocomplete="address-line2"
                               placeholder="Near City Bus Stand">
                    </label>
                    <div class="row">
                        <label>City *
                            <input class="input" name="city" required maxlength="60" autocomplete="address-level2">
                        </label>
                        <label>Pincode *
                            <input class="input" name="pincode" required pattern="[1-9][0-9]{5}" maxlength="6"
                                   inputmode="numeric" autocomplete="postal-code" placeholder="500001">
                        </label>
                    </div>
                    <label>State *
                        <select class="input" name="state" required autocomplete="address-level1">
                            <option value="">Select state</option>
                            <c:forEach var="s" items="${states}">
                                <option value="${s}">${s}</option>
                            </c:forEach>
                        </select>
                    </label>
                </fieldset>
                <p id="checkoutError" class="form-error" role="alert"></p>
                <div class="summary">
                    <span>Total</span>
                    <strong id="cartTotal">₹0</strong>
                </div>
                <p class="muted small">Payment: cash on delivery</p>
                <button type="submit" class="btn btn-primary btn-block" id="placeOrderBtn">Place order</button>
            </form>
        </aside>
    </div>

    <div id="orderSuccess" class="card success hidden"></div>
</section>

<%@ include file="common/footer.jspf" %>
<script src="${pageContext.request.contextPath}/js/cart.js?v=${assetVersion}"></script>
</body>
</html>
