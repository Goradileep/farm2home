/* Basket page: edit quantities and place the order (POST /api/orders -> order-service). */
(function () {
    const list = document.getElementById('cartItems');
    const totalEl = document.getElementById('cartTotal');
    const form = document.getElementById('checkoutForm');
    const button = document.getElementById('placeOrderBtn');
    const success = document.getElementById('orderSuccess');

    function render() {
        const items = Cart.items();
        totalEl.textContent = money(Cart.total());
        button.disabled = items.length === 0;

        if (!items.length) {
            list.innerHTML = `
                <div class="empty">
                    <div class="big">🧺</div>
                    <p>Your basket is empty.</p>
                    <a class="btn btn-primary" href="/shop">Browse produce</a>
                </div>`;
            return;
        }
        list.innerHTML = items.map(i => `
            <div class="cart-item">
                <div class="emoji">${productVisual(i)}</div>
                <div>
                    <div class="name">${escapeHtml(i.name)}</div>
                    <div class="muted small">${money(i.price)} / ${escapeHtml(i.unit)}</div>
                </div>
                <div class="qty">
                    <button data-dec="${i.productId}" aria-label="Decrease">−</button>
                    <span>${i.quantity}</span>
                    <button data-inc="${i.productId}" aria-label="Increase">+</button>
                </div>
                <div class="line-total">${money(i.price * i.quantity)}</div>
            </div>`).join('');
    }

    list.addEventListener('click', e => {
        const inc = e.target.closest('[data-inc]');
        const dec = e.target.closest('[data-dec]');
        if (!inc && !dec) return;
        const id = Number((inc || dec).dataset.inc || (inc || dec).dataset.dec);
        const item = Cart.items().find(i => i.productId === id);
        if (inc && item.quantity >= item.stock) {
            toast('Only ' + item.stock + ' ' + item.unit + ' available', true);
            return;
        }
        Cart.setQty(id, item.quantity + (inc ? 1 : -1));
        render();
    });

    /* Remember the customer's details so the next checkout is pre-filled (this browser only). */
    const SAVED_KEY = 'farm2home.checkout.' + (document.body.dataset.user || 'guest');
    const SAVED_FIELDS = ['email', 'addressLine1', 'addressLine2', 'city', 'state', 'pincode'];
    const errorEl = document.getElementById('checkoutError');

    function prefill() {
        let saved = null;
        try { saved = JSON.parse(localStorage.getItem(SAVED_KEY)); } catch (e) { /* storage blocked */ }
        if (!saved) return;
        SAVED_FIELDS.forEach(f => { if (saved[f] && !form.elements[f].value) form.elements[f].value = saved[f]; });
    }

    function remember(data) {
        const saved = {};
        SAVED_FIELDS.forEach(f => { saved[f] = data[f]; });
        try { localStorage.setItem(SAVED_KEY, JSON.stringify(saved)); } catch (e) { /* storage blocked */ }
    }

    form.elements.pincode.addEventListener('input', e => {
        e.target.value = e.target.value.replace(/\D/g, '').slice(0, 6);
    });

    form.addEventListener('submit', async e => {
        e.preventDefault();
        errorEl.textContent = '';
        if (!form.checkValidity()) {
            form.reportValidity();
            return;
        }
        const data = Object.fromEntries(new FormData(form));
        const body = {
            customerName: data.customerName.trim(),
            phone: data.phone,
            email: data.email.trim(),
            addressLine1: data.addressLine1.trim(),
            addressLine2: data.addressLine2.trim(),
            city: data.city.trim(),
            state: data.state,
            pincode: data.pincode.trim(),
            items: Cart.items().map(i => ({ productId: i.productId, quantity: i.quantity }))
        };
        button.disabled = true;
        button.textContent = 'Placing order…';
        try {
            const order = await api('/orders', { method: 'POST', body });
            remember(data);
            Cart.clear();
            render();
            success.classList.remove('hidden');
            success.innerHTML = `
                <h2>🎉 Order #${order.id} placed!</h2>
                <p>Total <strong>${money(order.totalAmount)}</strong> · pay cash on delivery.</p>
                <p>Status: <span class="status-pill PENDING">PENDING</span> - waiting for approval from Farm2Home.
                   You can follow it on <em>My orders</em>: Pending → Approved → Shipped → Delivered.</p>
                <p class="muted small">Delivering to: ${escapeHtml(order.fullAddress)}</p>
                <a class="btn btn-primary" href="/track">View my orders</a>`;
            success.scrollIntoView({ behavior: 'smooth' });
        } catch (err) {
            errorEl.textContent = err.message;
            toast(err.message, true);
        } finally {
            button.textContent = 'Place order';
            button.disabled = Cart.items().length === 0;
        }
    });

    prefill();
    render();
})();
