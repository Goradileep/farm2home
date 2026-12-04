/* Shared helpers used by every page. All /api calls go through the API gateway (same origin). */
const API = '/api';

const CATEGORY_EMOJI = {
    'Vegetables': '🥕', 'Fruits': '🥭', 'Dairy': '🥛', 'Grains': '🌾', 'Honey & Spices': '🍯'
};
const PRODUCT_EMOJI = {
    'tomato': '🍅', 'spinach': '🥬', 'carrot': '🥕', 'potato': '🥔', 'mango': '🥭', 'banana': '🍌',
    'pomegranate': '🍎', 'milk': '🥛', 'paneer': '🧀', 'ghee': '🧈', 'rice': '🍚', 'honey': '🍯', 'turmeric': '🌶️'
};

function emojiFor(product) {
    const name = (product.name || product.productName || '').toLowerCase();
    for (const key in PRODUCT_EMOJI) {
        if (name.includes(key)) return PRODUCT_EMOJI[key];
    }
    return CATEGORY_EMOJI[product.category] || '🧺';
}

/** <img> for products with an uploaded photo, otherwise an emoji. */
function productVisual(product, className = '') {
    if (product.imageUrl) {
        return `<img src="${escapeHtml(product.imageUrl)}" alt="${escapeHtml(product.name || product.productName)}"
                     loading="lazy" class="${className}">`;
    }
    return emojiFor(product);
}

function money(value) {
    return '₹' + Number(value || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 });
}

function escapeHtml(text) {
    return String(text ?? '').replace(/[&<>"']/g, ch => ({
        '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
    }[ch]));
}

function formatDate(iso) {
    if (!iso) return '-';
    const d = new Date(iso);
    return isNaN(d) ? iso : d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
}

/** fetch() wrapper: sends/receives JSON and throws an Error with the service's message. */
async function api(path, options = {}) {
    const opts = { headers: { 'Accept': 'application/json' }, ...options };
    // FormData (file upload) is sent as multipart - the browser sets the Content-Type
    if (opts.body && typeof opts.body !== 'string' && !(opts.body instanceof FormData)) {
        opts.body = JSON.stringify(opts.body);
        opts.headers['Content-Type'] = 'application/json';
    }
    let res;
    try {
        res = await fetch(API + path, opts);
    } catch (e) {
        throw new Error('Cannot reach the server. Is the API gateway running?');
    }
    if (res.status === 401 && !path.startsWith('/auth/')) {
        location.href = '/'; // session expired -> back to the welcome page
        throw new Error('Please log in again');
    }
    if (res.status === 204) return null;
    const data = await res.json().catch(() => null);
    if (!res.ok) {
        const msg = (data && data.message) || (res.status === 503
            ? 'Service is starting or unavailable, try again in a few seconds'
            : 'Request failed (' + res.status + ')');
        throw new Error(msg);
    }
    return data;
}

let toastTimer;
function toast(message, isError = false) {
    const el = document.getElementById('toast');
    if (!el) return;
    el.textContent = message;
    el.classList.toggle('error', isError);
    el.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.remove('show'), 3200);
}

/* ===== Basket kept in the browser (localStorage) ===== */
const Cart = {
    // one basket per logged-in customer
    get KEY() { return 'farm2home.cart.' + (document.body.dataset.user || 'guest'); },
    items() {
        try { return JSON.parse(localStorage.getItem(this.KEY)) || []; } catch (e) { return []; }
    },
    save(items) {
        try { localStorage.setItem(this.KEY, JSON.stringify(items)); } catch (e) { /* storage blocked */ }
        updateCartBadge();
    },
    add(product, qty = 1) {
        const items = this.items();
        const existing = items.find(i => i.productId === product.id);
        if (existing) {
            existing.quantity = Math.min(existing.quantity + qty, product.stock);
        } else {
            items.push({
                productId: product.id, name: product.name, category: product.category,
                price: product.price, unit: product.unit, stock: product.stock, imageUrl: product.imageUrl,
                quantity: qty
            });
        }
        this.save(items);
    },
    setQty(productId, qty) {
        let items = this.items();
        const item = items.find(i => i.productId === productId);
        if (!item) return;
        item.quantity = Math.max(0, Math.min(qty, item.stock || qty));
        items = items.filter(i => i.quantity > 0);
        this.save(items);
    },
    clear() { this.save([]); },
    count() { return this.items().reduce((n, i) => n + i.quantity, 0); },
    total() { return this.items().reduce((sum, i) => sum + i.price * i.quantity, 0); }
};

function updateCartBadge() {
    const badge = document.getElementById('cartCount');
    if (badge) badge.textContent = Cart.count();
}

document.addEventListener('DOMContentLoaded', updateCartBadge);
