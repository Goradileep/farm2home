<%@ page pageEncoding="UTF-8" %>
<%@ include file="common/header.jspf" %>

<section class="container section auth-wrap">
    <div class="card auth-card">
        <a class="back-link" href="${pageContext.request.contextPath}/">← Back</a>
        <div class="auth-icon" aria-hidden="true">🛒</div>
        <h1>Customer login</h1>

        <!-- Step 1: name + mobile number -->
        <form id="customerForm" class="auth-form" novalidate>
            <label>Your name
                <input class="input" name="name" required minlength="2" maxlength="50" autocomplete="name"
                       placeholder="e.g. Priya Sharma" autofocus>
            </label>
            <label>Mobile number
                <div class="phone-input">
                    <span>+91</span>
                    <input class="input" name="phone" required pattern="[6-9][0-9]{9}" maxlength="10"
                           inputmode="numeric" autocomplete="tel-national" placeholder="98765 43210">
                </div>
            </label>
            <p class="form-error" role="alert"></p>
            <button class="btn btn-primary btn-block" type="submit">Login</button>
        </form>

        <!-- Step 2: only shown when OTP verification is switched on (auth-service setting) -->
        <form id="otpForm" class="auth-form hidden" novalidate>
            <p class="muted">Enter the OTP sent to <strong id="otpPhone"></strong>
                <button type="button" class="link-btn" id="changePhone">Change</button></p>
            <div id="demoOtp" class="demo-otp hidden"></div>
            <label>OTP
                <input class="input otp-input" name="otp" required pattern="[0-9]{6}" maxlength="6"
                       inputmode="numeric" autocomplete="one-time-code" placeholder="••••••">
            </label>
            <p class="form-error" role="alert"></p>
            <button class="btn btn-primary btn-block" type="submit">Verify &amp; login</button>
            <button class="btn btn-ghost btn-block" type="button" id="resendOtp" disabled>Resend OTP</button>
        </form>
    </div>
</section>

<%@ include file="common/footer.jspf" %>
<script src="${pageContext.request.contextPath}/js/login.js?v=${assetVersion}"></script>
</body>
</html>
