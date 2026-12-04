<%@ page pageEncoding="UTF-8" %>
<%@ include file="common/header.jspf" %>

<!-- ===== HERO ===== -->
<section class="wl-hero">
    <div class="wl-glow wl-glow-1" aria-hidden="true"></div>
    <div class="wl-glow wl-glow-2" aria-hidden="true"></div>

    <div class="container wl-grid">
        <div class="wl-copy">
            <span class="wl-pill">🌱 Fresh produce · Local farmers · Home delivery</span>
            <h1>Welcome to <span class="wl-brand">Farm<em>2</em>Home</span></h1>
            <p class="wl-lead">Farm-fresh vegetables, fruit, dairy and pantry staples, harvested by local farmers
                and delivered straight to your doorstep. No middlemen, fair prices.</p>

            <ul class="wl-stats">
                <li><strong>10+</strong><span>partner farms</span></li>
                <li><strong>48 hrs</strong><span>farm to door</span></li>
                <li><strong>100%</strong><span>fresh guarantee</span></li>
            </ul>

            <div class="wl-produce" aria-hidden="true">
                <span>🥕</span><span>🍅</span><span>🥭</span><span>🥬</span><span>🍌</span><span>🥛</span><span>🍯</span>
            </div>
        </div>

        <!-- Login choice panel -->
        <div class="wl-panel">
            <h2>Sign in to continue</h2>
            <p class="muted">Choose how you'd like to sign in</p>

            <a class="role-option role-customer" href="${pageContext.request.contextPath}/login/customer">
                <span class="role-icon" aria-hidden="true">🛒</span>
                <span class="role-text"><strong>Login as Customer</strong></span>
                <span class="role-arrow" aria-hidden="true">→</span>
            </a>

            <a class="role-option role-admin" href="${pageContext.request.contextPath}/login/admin">
                <span class="role-icon" aria-hidden="true">🔐</span>
                <span class="role-text"><strong>Login as Admin</strong></span>
                <span class="role-arrow" aria-hidden="true">→</span>
            </a>

            <p class="wl-secure">🔒 Secure sign-in</p>
        </div>
    </div>

    <svg class="wl-wave" viewBox="0 0 1440 80" preserveAspectRatio="none" aria-hidden="true">
        <path d="M0,40 C240,90 480,0 720,30 C960,60 1200,10 1440,40 L1440,80 L0,80 Z"></path>
    </svg>
</section>

<!-- ===== CATEGORIES ===== -->
<section class="container section">
    <div class="section-head">
        <p class="eyebrow">What we deliver</p>
        <h2>Shop by category</h2>
    </div>
    <div class="cat-grid">
        <div class="cat-tile cat-veg"><span>🥦</span><strong>Vegetables</strong><small>Picked this morning</small></div>
        <div class="cat-tile cat-fruit"><span>🥭</span><strong>Fruits</strong><small>Ripe &amp; seasonal</small></div>
        <div class="cat-tile cat-dairy"><span>🥛</span><strong>Dairy</strong><small>Fresh from the farm</small></div>
        <div class="cat-tile cat-grain"><span>🌾</span><strong>Grains</strong><small>Stone-milled staples</small></div>
        <div class="cat-tile cat-honey"><span>🍯</span><strong>Honey &amp; Spices</strong><small>Pure &amp; natural</small></div>
    </div>
</section>

<!-- ===== HOW IT WORKS ===== -->
<section class="wl-how">
    <div class="container">
        <div class="section-head">
            <p class="eyebrow">Simple as 1 · 2 · 3</p>
            <h2>How it works</h2>
        </div>
        <ol class="steps">
            <li>
                <span class="step-num">1</span>
                <span class="step-icon" aria-hidden="true">📱</span>
                <h3>Sign in</h3>
                <p>Just your name and mobile number - no passwords to remember.</p>
            </li>
            <li>
                <span class="step-num">2</span>
                <span class="step-icon" aria-hidden="true">🧺</span>
                <h3>Fill your basket</h3>
                <p>Pick fresh produce straight from our partner farmers.</p>
            </li>
            <li>
                <span class="step-num">3</span>
                <span class="step-icon" aria-hidden="true">🚚</span>
                <h3>Delivered home</h3>
                <p>Follow it from Pending to Approved, Shipped and Delivered. Pay on delivery.</p>
            </li>
        </ol>
    </div>
</section>

<!-- ===== WHY US ===== -->
<section class="container section">
    <div class="features">
        <div class="feature"><span>🚜</span><h3>Direct from farmers</h3><p>Farmers earn more, you pay less.</p></div>
        <div class="feature"><span>🌿</span><h3>Naturally grown</h3><p>Seasonal produce, minimal chemicals.</p></div>
        <div class="feature"><span>💵</span><h3>Cash on delivery</h3><p>Pay only when your order arrives.</p></div>
        <div class="feature"><span>📍</span><h3>Live tracking</h3><p>Know exactly where your order is.</p></div>
    </div>

    <div class="cta-band">
        <div>
            <h2>Ready for fresher groceries?</h2>
            <p>Sign in with your name and mobile number and place your first order in minutes.</p>
        </div>
        <a class="btn btn-sun" href="${pageContext.request.contextPath}/login/customer">Get started →</a>
    </div>
</section>

<%@ include file="common/footer.jspf" %>
</body>
</html>
