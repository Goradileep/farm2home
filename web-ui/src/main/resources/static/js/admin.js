/* Admin page: manage products (with images), view orders, assign agents / update delivery status. */
(function () {
    /* ---------- Tabs ---------- */
    const loaders = {};
    document.querySelectorAll('.tab').forEach(tab => tab.addEventListener('click', () => {
        document.querySelectorAll('.tab').forEach(t => t.classList.toggle('active', t === tab));
        document.querySelectorAll('.tab-panel').forEach(p => p.classList.toggle('hidden', p.id !== tab.dataset.tab));
        loaders[tab.dataset.tab]();
    }));

    /* ---------- Products ---------- */
    const MAX_IMAGE_BYTES = 10 * 1024 * 1024;
    const productForm = document.getElementById('productForm');
    const productRows = document.getElementById('productRows');
    const formTitle = document.getElementById('productFormTitle');
    const fileInput = document.getElementById('imageFile');
    const preview = document.getElementById('imagePreview');
    const removeBtn = document.getElementById('removeImage');
    const EMPTY_PREVIEW = preview.innerHTML;
    let products = [];
    let pendingFile = null;   // image chosen but not uploaded yet
    let previewUrl = null;

    function showPreview(src) {
        if (previewUrl) { URL.revokeObjectURL(previewUrl); previewUrl = null; }
        preview.innerHTML = src ? `<img src="${escapeHtml(src)}" alt="Product image preview">` : EMPTY_PREVIEW;
    }

    function chooseFile(file) {
        if (!file) return;
        if (!/^image\/(jpeg|png|gif|bmp)$/.test(file.type)) {
            toast('Please choose a JPG, PNG, GIF or BMP image', true);
            return;
        }
        if (file.size > MAX_IMAGE_BYTES) {
            toast('Image is too big. Maximum size is 10 MB', true);
            return;
        }
        pendingFile = file;
        showPreview(null);
        previewUrl = URL.createObjectURL(file);
        preview.innerHTML = `<img src="${previewUrl}" alt="New image preview">`;
    }

    fileInput.addEventListener('change', () => chooseFile(fileInput.files[0]));
    preview.addEventListener('click', () => fileInput.click());
    preview.addEventListener('keydown', e => { if (e.key === 'Enter' || e.key === ' ') { e.preventDefault(); fileInput.click(); } });
    preview.addEventListener('dragover', e => { e.preventDefault(); preview.classList.add('dragover'); });
    preview.addEventListener('dragleave', () => preview.classList.remove('dragover'));
    preview.addEventListener('drop', e => {
        e.preventDefault();
        preview.classList.remove('dragover');
        chooseFile(e.dataTransfer.files[0]);
    });

    removeBtn.addEventListener('click', async () => {
        const id = productForm.elements.id.value;
        if (!id || !confirm('Remove this product\'s image?')) return;
        try {
            await api('/products/' + id + '/image', { method: 'DELETE' });
            toast('Image removed');
            showPreview(null);
            removeBtn.classList.add('hidden');
            loadProducts();
        } catch (err) { toast(err.message, true); }
    });

    function resetForm() {
        productForm.reset();
        productForm.elements.id.value = '';
        formTitle.textContent = 'Add product';
        pendingFile = null;
        fileInput.value = '';
        showPreview(null);
        removeBtn.classList.add('hidden');
    }

    async function loadProducts() {
        try {
            products = await api('/products');
            document.getElementById('categoryList').innerHTML =
                [...new Set(products.map(p => p.category))].map(c => `<option value="${escapeHtml(c)}">`).join('');
            productRows.innerHTML = products.map(p => `
                <tr>
                    <td>${p.imageUrl
                        ? `<img class="thumb" src="${escapeHtml(p.imageUrl)}" alt="" loading="lazy">`
                        : `<span class="thumb-emoji">${emojiFor(p)}</span>`}${escapeHtml(p.name)}</td>
                    <td>${escapeHtml(p.category)}</td>
                    <td>${money(p.price)} / ${escapeHtml(p.unit)}</td>
                    <td>${p.stock}</td>
                    <td class="actions">
                        <button class="btn btn-ghost btn-sm" data-edit="${p.id}">Edit</button>
                        <button class="btn btn-danger btn-sm" data-delete="${p.id}">Delete</button>
                    </td>
                </tr>`).join('') || '<tr><td colspan="5" class="muted">No products yet.</td></tr>';
        } catch (e) {
            productRows.innerHTML = `<tr><td colspan="5" class="muted">${escapeHtml(e.message)}</td></tr>`;
        }
    }
    loaders.productsTab = loadProducts;

    productRows.addEventListener('click', async e => {
        const edit = e.target.closest('[data-edit]');
        const del = e.target.closest('[data-delete]');
        if (edit) {
            const p = products.find(x => x.id === Number(edit.dataset.edit));
            resetForm();
            for (const field of ['id', 'name', 'category', 'price', 'unit', 'stock', 'farmerName', 'description']) {
                productForm.elements[field].value = p[field] ?? '';
            }
            formTitle.textContent = 'Edit ' + p.name;
            showPreview(p.imageUrl);
            removeBtn.classList.toggle('hidden', !p.imageUrl);
            productForm.scrollIntoView({ behavior: 'smooth' });
        }
        if (del) {
            const p = products.find(x => x.id === Number(del.dataset.delete));
            if (!confirm('Delete ' + p.name + '?')) return;
            try {
                await api('/products/' + p.id, { method: 'DELETE' });
                toast(p.name + ' deleted');
                if (productForm.elements.id.value === String(p.id)) resetForm();
                loadProducts();
            } catch (err) { toast(err.message, true); }
        }
    });

    document.getElementById('productReset').addEventListener('click', e => {
        e.preventDefault();
        resetForm();
    });

    productForm.addEventListener('submit', async e => {
        e.preventDefault();
        if (!productForm.checkValidity()) { productForm.reportValidity(); return; }
        const data = Object.fromEntries(new FormData(productForm));
        const body = { ...data, price: Number(data.price), stock: Number(data.stock) };
        delete body.id;
        const saveBtn = productForm.querySelector('button[type=submit]');
        saveBtn.disabled = true;
        saveBtn.textContent = 'Saving…';
        try {
            const saved = data.id
                ? await api('/products/' + data.id, { method: 'PUT', body })
                : await api('/products', { method: 'POST', body });
            if (pendingFile) {
                saveBtn.textContent = 'Uploading image…';
                const form = new FormData();
                form.append('file', pendingFile);
                try {
                    await api('/products/' + saved.id + '/image', { method: 'POST', body: form });
                } catch (err) {
                    toast('Product saved, but image failed: ' + err.message, true);
                    loadProducts();
                    return;
                }
            }
            toast(data.id ? 'Product updated' : 'Product added');
            resetForm();
            loadProducts();
        } catch (err) {
            toast(err.message, true);
        } finally {
            saveBtn.disabled = false;
            saveBtn.textContent = 'Save';
        }
    });

    /* ---------- Orders: Pending -> Approved -> Shipped -> Delivered ---------- */
    const orderRows = document.getElementById('orderRows');
    const pendingBadge = document.getElementById('pendingCount');
    const filters = document.getElementById('orderFilters');
    let orders = [];
    let statusFilter = '';

    // buttons offered for each status: [next status, label, css class, confirmation question]
    const ACTIONS = {
        PENDING: [['APPROVED', 'Approve', 'btn-primary'], ['CANCELLED', 'Reject', 'btn-danger', 'Reject this order? Stock will be returned.']],
        APPROVED: [['SHIPPED', 'Mark shipped', 'btn-primary'], ['CANCELLED', 'Cancel', 'btn-danger', 'Cancel this approved order? Stock will be returned.']],
        SHIPPED: [['DELIVERED', 'Mark delivered', 'btn-primary']]
    };

    function renderOrders() {
        const visible = orders.filter(o => !statusFilter || o.status === statusFilter);
        orderRows.innerHTML = visible.map(o => `
            <tr>
                <td>#${o.id}<div class="muted small">${formatDate(o.createdAt)}</div></td>
                <td><strong>${escapeHtml(o.customerName)}</strong>
                    <div class="muted small">📱 ${escapeHtml(o.phone)}</div>
                    <div class="muted small">✉️ ${escapeHtml(o.email)}</div></td>
                <td class="addr">${escapeHtml(o.fullAddress)}</td>
                <td>${o.items.map(i => escapeHtml(i.productName) + ' × ' + i.quantity).join('<br>')}</td>
                <td>${money(o.totalAmount)}</td>
                <td><span class="status-pill ${o.status}">${o.status}</span></td>
                <td><div class="actions">${(ACTIONS[o.status] || []).map(([next, label, cls, ask]) =>
                    `<button class="btn ${cls} btn-sm" data-order="${o.id}" data-next="${next}"
                             ${ask ? `data-confirm="${escapeHtml(ask)}"` : ''}>${label}</button>`).join('')
                    || '<span class="muted small">—</span>'}</div></td>
            </tr>`).join('')
            || `<tr><td colspan="7" class="muted">No ${statusFilter ? statusFilter.toLowerCase() + ' ' : ''}orders.</td></tr>`;
    }

    async function loadOrders() {
        try {
            orders = await api('/orders');
            const pending = orders.filter(o => o.status === 'PENDING').length;
            pendingBadge.textContent = pending;
            pendingBadge.classList.toggle('hidden', pending === 0);
            renderOrders();
        } catch (e) {
            orderRows.innerHTML = `<tr><td colspan="7" class="muted">${escapeHtml(e.message)}</td></tr>`;
        }
    }
    loaders.ordersTab = loadOrders;

    filters.addEventListener('click', e => {
        const chip = e.target.closest('.chip');
        if (!chip) return;
        statusFilter = chip.dataset.status;
        filters.querySelectorAll('.chip').forEach(c => c.classList.toggle('active', c === chip));
        renderOrders();
    });

    orderRows.addEventListener('click', async e => {
        const btn = e.target.closest('[data-next]');
        if (!btn) return;
        if (btn.dataset.confirm && !confirm(btn.dataset.confirm)) return;
        btn.disabled = true;
        try {
            const updated = await api('/orders/' + btn.dataset.order + '/status',
                { method: 'PUT', body: { status: btn.dataset.next } });
            toast('Order #' + updated.id + ' is now ' + updated.status);
        } catch (err) {
            toast(err.message, true);
        }
        loadOrders();
    });

    /* ---------- Deliveries: agent + expected date ---------- */
    const deliveryRows = document.getElementById('deliveryRows');
    const today = new Date().toISOString().slice(0, 10);

    loaders.deliveriesTab = async () => {
        try {
            const deliveries = await api('/deliveries');
            deliveryRows.innerHTML = deliveries.map(d => {
                const locked = d.status === 'DELIVERED' || d.status === 'CANCELLED';
                return `
                <tr data-id="${d.id}">
                    <td>#${d.id}</td>
                    <td>#${d.orderId}</td>
                    <td>${escapeHtml(d.customerName)}<div class="muted small">${escapeHtml(d.phone)}</div></td>
                    <td class="addr">${escapeHtml(d.address)}</td>
                    <td><span class="status-pill ${d.status}">${d.status}</span></td>
                    <td>${locked
                        ? `${escapeHtml(d.agentName || '-')}<div class="muted small">${formatDate(d.estimatedDate)}</div>`
                        : `<div class="inline-edit">
                               <input class="input" name="agent" placeholder="Agent name" value="${escapeHtml(d.agentName || '')}">
                               <input class="input" name="eta" type="date" min="${today}" value="${d.estimatedDate || ''}">
                               <button class="btn btn-ghost btn-sm" data-save>Save</button>
                           </div>`}</td>
                </tr>`;
            }).join('') || '<tr><td colspan="6" class="muted">No deliveries yet. Approve an order to create one.</td></tr>';
        } catch (e) {
            deliveryRows.innerHTML = `<tr><td colspan="6" class="muted">${escapeHtml(e.message)}</td></tr>`;
        }
    };

    deliveryRows.addEventListener('click', async e => {
        if (!e.target.matches('[data-save]')) return;
        const row = e.target.closest('tr');
        const body = {
            agentName: row.querySelector('input[name="agent"]').value.trim() || null,
            estimatedDate: row.querySelector('input[name="eta"]').value || null
        };
        try {
            await api('/deliveries/' + row.dataset.id, { method: 'PUT', body });
            toast('Delivery #' + row.dataset.id + ' updated');
        } catch (err) {
            toast(err.message, true);
        }
        loaders.deliveriesTab();
    });

    loadOrders();
})();
