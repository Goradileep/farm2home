/* Home page: product catalogue with category filter + search. */
(function () {
    const grid = document.getElementById('products');
    const chipsEl = document.getElementById('categories');
    const searchEl = document.getElementById('search');
    const isCustomer = document.body.dataset.role === 'CUSTOMER'; // admins can browse but not order
    let products = [];
    let activeCategory = '';

    function renderChips(categories) {
        const all = ['', ...categories];
        chipsEl.innerHTML = all.map(c =>
            `<button class="chip ${c === activeCategory ? 'active' : ''}" data-cat="${escapeHtml(c)}">
                ${c ? (CATEGORY_EMOJI[c] || '') + ' ' + escapeHtml(c) : 'All'}
             </button>`).join('');
    }

    function renderProducts() {
        const term = searchEl.value.trim().toLowerCase();
        const visible = products.filter(p =>
            (!activeCategory || p.category === activeCategory) &&
            (!term || p.name.toLowerCase().includes(term) || (p.description || '').toLowerCase().includes(term)));

        if (!visible.length) {
            grid.innerHTML = '<p class="muted">No products match your search.</p>';
            return;
        }
        grid.innerHTML = visible.map(p => {
            const out = p.stock <= 0;
            const low = p.stock > 0 && p.stock <= 10;
            return `
            <article class="product" data-cat="${escapeHtml(p.category)}">
                <div class="product-art">${productVisual(p)}</div>
                <div class="product-body">
                    <h3>${escapeHtml(p.name)}</h3>
                    ${p.farmerName ? `<span class="farmer">by ${escapeHtml(p.farmerName)}</span>` : ''}
                    <p>${escapeHtml(p.description || '')}</p>
                    <div class="price-row">
                        <span class="price">${money(p.price)} <small>/ ${escapeHtml(p.unit)}</small></span>
                        <span class="stock ${low || out ? 'low' : ''}">${out ? 'Sold out' : low ? 'Only ' + p.stock + ' left' : p.stock + ' in stock'}</span>
                    </div>
                    ${isCustomer ? `<button class="btn btn-primary" data-add="${p.id}" ${out ? 'disabled' : ''}>Add to basket</button>` : ''}
                </div>
            </article>`;
        }).join('');
    }

    async function load() {
        try {
            products = await api('/products');
            const categories = [...new Set(products.map(p => p.category))].sort();
            renderChips(categories);
            renderProducts();
        } catch (e) {
            grid.innerHTML = `<p class="muted">Could not load products: ${escapeHtml(e.message)}</p>`;
        }
    }

    chipsEl.addEventListener('click', e => {
        const chip = e.target.closest('.chip');
        if (!chip) return;
        activeCategory = chip.dataset.cat;
        chipsEl.querySelectorAll('.chip').forEach(c => c.classList.toggle('active', c === chip));
        renderProducts();
    });

    searchEl.addEventListener('input', renderProducts);

    grid.addEventListener('click', e => {
        const btn = e.target.closest('[data-add]');
        if (!btn) return;
        const product = products.find(p => p.id === Number(btn.dataset.add));
        const inCart = Cart.items().find(i => i.productId === product.id);
        if (inCart && inCart.quantity >= product.stock) {
            toast('No more ' + product.name + ' in stock', true);
            return;
        }
        Cart.add(product);
        toast(product.name + ' added to your basket');
    });

    load();
})();
