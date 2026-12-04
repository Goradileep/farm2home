/* Admin (username + password) and customer (name + mobile number [+ optional OTP]) login pages. */
(function () {
    function showError(form, message) {
        const el = form.querySelector('.form-error');
        if (el) el.textContent = message || '';
    }

    function busy(button, isBusy, label) {
        button.disabled = isBusy;
        if (label) button.textContent = label;
    }

    /* ---------- Admin ---------- */
    const adminForm = document.getElementById('adminLoginForm');
    if (adminForm) {
        adminForm.addEventListener('submit', async e => {
            e.preventDefault();
            showError(adminForm, '');
            if (!adminForm.checkValidity()) { showError(adminForm, 'Enter username and password'); return; }
            const btn = adminForm.querySelector('button[type=submit]');
            busy(btn, true, 'Logging in…');
            try {
                const res = await api('/auth/admin/login', {
                    method: 'POST',
                    body: { username: adminForm.username.value, password: adminForm.password.value }
                });
                location.href = res.redirect;
            } catch (err) {
                showError(adminForm, err.message);
                adminForm.password.value = '';
                busy(btn, false, 'Login');
            }
        });
    }

    /* ---------- Customer ---------- */
    const customerForm = document.getElementById('customerForm');
    const otpForm = document.getElementById('otpForm');
    if (!customerForm) return;

    const resendBtn = document.getElementById('resendOtp');
    const demoBox = document.getElementById('demoOtp');
    let name = '';
    let phone = '';
    let countdown;

    customerForm.phone.addEventListener('input', e => {
        e.target.value = e.target.value.replace(/\D/g, '').slice(0, 10);
    });

    function startResendTimer(seconds) {
        clearInterval(countdown);
        let left = seconds;
        resendBtn.disabled = true;
        resendBtn.textContent = `Resend OTP in ${left}s`;
        countdown = setInterval(() => {
            left--;
            if (left <= 0) {
                clearInterval(countdown);
                resendBtn.disabled = false;
                resendBtn.textContent = 'Resend OTP';
            } else {
                resendBtn.textContent = `Resend OTP in ${left}s`;
            }
        }, 1000);
    }

    /** Logs in directly, or (if the server has OTP switched on) moves to the OTP step. */
    async function login() {
        const res = await api('/auth/customer/login', { method: 'POST', body: { name, phone } });
        if (!res.otpRequired) {
            location.href = res.redirect;
            return;
        }
        document.getElementById('otpPhone').textContent = '+91 ' + phone;
        if (res.demoOtp) {
            demoBox.innerHTML = `Development mode (no SMS sent): your OTP is <strong>${escapeHtml(res.demoOtp)}</strong>`;
            demoBox.classList.remove('hidden');
        } else {
            demoBox.classList.add('hidden');
        }
        customerForm.classList.add('hidden');
        otpForm.classList.remove('hidden');
        otpForm.otp.value = '';
        otpForm.otp.focus();
        startResendTimer(30);
        toast(res.message);
    }

    customerForm.addEventListener('submit', async e => {
        e.preventDefault();
        showError(customerForm, '');
        // form.elements.name (not form.name, which is the <form>'s own name attribute)
        name = customerForm.elements.name.value.trim().replace(/\s+/g, ' ');
        phone = customerForm.phone.value.replace(/\D/g, '');
        if (name.length < 2) {
            showError(customerForm, 'Please enter your name');
            return;
        }
        if (!/^[6-9]\d{9}$/.test(phone)) {
            showError(customerForm, 'Enter a valid 10 digit mobile number');
            return;
        }
        const btn = customerForm.querySelector('button[type=submit]');
        busy(btn, true, 'Logging in…');
        try {
            await login();
        } catch (err) {
            showError(customerForm, err.message);
        } finally {
            busy(btn, false, 'Login');
        }
    });

    otpForm.addEventListener('submit', async e => {
        e.preventDefault();
        showError(otpForm, '');
        const otp = otpForm.otp.value.trim();
        if (!/^\d{6}$/.test(otp)) { showError(otpForm, 'Enter the 6 digit OTP'); return; }
        const btn = otpForm.querySelector('button[type=submit]');
        busy(btn, true, 'Verifying…');
        try {
            const res = await api('/auth/otp/verify', { method: 'POST', body: { name, phone, otp } });
            location.href = res.redirect;
        } catch (err) {
            showError(otpForm, err.message);
            busy(btn, false, 'Verify & login');
        }
    });

    resendBtn.addEventListener('click', async () => {
        showError(otpForm, '');
        try {
            await login();
        } catch (err) {
            showError(otpForm, err.message);
        }
    });

    document.getElementById('changePhone').addEventListener('click', () => {
        clearInterval(countdown);
        otpForm.classList.add('hidden');
        customerForm.classList.remove('hidden');
        customerForm.phone.focus();
    });
})();
