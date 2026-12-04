<%@ page pageEncoding="UTF-8" %>
<%@ include file="common/header.jspf" %>

<section class="hero">
    <div class="container hero-inner">
        <div>
            <c:choose>
                <c:when test="${userRole == 'CUSTOMER'}">
                    <p class="eyebrow">Harvested this morning</p>
                    <h1>Welcome to <span class="hl-name"><c:out value="${userName}"/></span> 👋</h1>
                    <p class="hero-sub">Fresh from the farm, at your door tomorrow.</p>
                </c:when>
                <c:otherwise>
                    <p class="eyebrow">Harvested this morning</p>
                    <h1>Fresh from the farm,<br>at your door tomorrow.</h1>
                </c:otherwise>
            </c:choose>
            <p class="lead">Vegetables, fruit, dairy and pantry staples sourced directly from local farmers.
                No middlemen, fair prices, delivered to your home.</p>
            <a href="#shop" class="btn btn-primary">Start shopping</a>
        </div>
        <ul class="hero-points">
            <li><span>🚜</span> Direct from 10+ partner farms</li>
            <li><span>🚚</span> Home delivery within 2 days</li>
            <li><span>💵</span> Cash on delivery</li>
        </ul>
    </div>
</section>

<section id="shop" class="container section">
    <div class="toolbar">
        <h2>Our produce</h2>
        <input id="search" type="search" class="input" placeholder="Search tomatoes, honey…" aria-label="Search products">
    </div>
    <div id="categories" class="chips" role="tablist"></div>
    <div id="products" class="product-grid">
        <p class="muted">Loading products…</p>
    </div>
</section>

<%@ include file="common/footer.jspf" %>
<script src="${pageContext.request.contextPath}/js/shop.js?v=${assetVersion}"></script>
</body>
</html>
