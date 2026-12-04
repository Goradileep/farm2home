<%@ page pageEncoding="UTF-8" %>
<%@ include file="common/header.jspf" %>

<section class="container section auth-wrap">
    <div class="card auth-card">
        <a class="back-link" href="${pageContext.request.contextPath}/">← Back</a>
        <div class="auth-icon" aria-hidden="true">🔐</div>
        <h1>Admin login</h1>
        <p class="muted">Enter the username and password configured in <code>password.properties</code>.</p>

        <form id="adminLoginForm" class="auth-form" novalidate>
            <label>Username
                <input class="input" name="username" required autocomplete="username" autofocus>
            </label>
            <label>Password
                <input class="input" name="password" type="password" required autocomplete="current-password">
            </label>
            <p id="loginError" class="form-error" role="alert"></p>
            <button class="btn btn-primary btn-block" type="submit">Login</button>
        </form>
    </div>
</section>

<%@ include file="common/footer.jspf" %>
<script src="${pageContext.request.contextPath}/js/login.js?v=${assetVersion}"></script>
</body>
</html>
