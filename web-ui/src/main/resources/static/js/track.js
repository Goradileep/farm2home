/* My orders: status timeline Pending -> Approved -> Shipped -> Delivered (order-service),
   plus delivery agent / expected date once approved (delivery-service). */
(function () {
    const out = document.getElementById('orders');
    const template = document.getElementById('timelineTemplate');

    const STATUS_TEXT = {
        PENDING: 'Waiting for approval from Farm2Home.',
        APPROVED: 'Approved! Your order is being packed.',
        SHIPPED: 'On the way to you.',
        DELIVERED: 'Delivered. Enjoy your fresh produce!',
        CANCELLED: 'This order was cancelled.'
    };

    function timeline(status) {
        const node = template.content.cloneNode(true);
        const steps = [...node.querySelectorAll('li')];
        const index = steps.findIndex(li => li.dataset.step === status);
        steps.forEach((li, i) => {
            li.classList.toggle('done', index >= 0 && i <= index);
            li.classList.toggle('current', i === index);
        });
        const wrap = document.createElement('div');
        wrap.appendChild(node);
        return wrap.innerHTML;
    }

    async function deliveryFor(order) {
        if (!order.deliveryId) return null; // created when the admin approves
        try {
            return await api('/deliveries/order/' + order.id);
        } catch (e) {
            return null;
        }
    }

    async function load() {
        out.innerHTML = '<p class="muted">Loading your orders…</p>';
        try {
            // order-service returns only the logged-in customer's orders
            const orders = await api('/orders');
            if (!orders.length) {
                out.innerHTML = '<div class="card empty"><div class="big">🧺</div><p>You have no orders yet.</p>' +
                    '<a class="btn btn-primary" href="/shop">Start shopping</a></div>';
                return;
            }
            const deliveries = await Promise.all(orders.map(deliveryFor));
            out.innerHTML = orders.map((o, idx) => {
                const d = deliveries[idx];
                const showEta = d && d.estimatedDate && (o.status === 'APPROVED' || o.status === 'SHIPPED');
                return `
                <article class="card order-card">
                    <div class="order-head">
                        <h3>Order #${o.id}</h3>
                        <span class="status-pill ${o.status}">${o.status}</span>
                    </div>
                    <p class="status-text">${STATUS_TEXT[o.status] || ''}</p>
                    <div class="muted small">Placed ${formatDate(o.createdAt)} · ${money(o.totalAmount)} · Cash on delivery
                        ${showEta ? ' · Expected by <strong>' + formatDate(d.estimatedDate) + '</strong>' : ''}
                        ${d && d.agentName && o.status === 'SHIPPED' ? ' · Delivery by ' + escapeHtml(d.agentName) : ''}</div>
                    <ul class="order-items">
                        ${o.items.map(i => `<li>${escapeHtml(i.productName)} × ${i.quantity} ${escapeHtml(i.unit)} — ${money(i.lineTotal)}</li>`).join('')}
                    </ul>
                    <p class="muted small">📍 ${escapeHtml(o.fullAddress)}</p>
                    ${o.status === 'CANCELLED' ? '' : timeline(o.status)}
                </article>`;
            }).join('');
        } catch (e) {
            out.innerHTML = `<p class="muted">${escapeHtml(e.message)}</p>`;
        }
    }

    load();
})();
