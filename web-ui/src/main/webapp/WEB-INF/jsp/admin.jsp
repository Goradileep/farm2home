<%@ page pageEncoding="UTF-8" %>
<%@ include file="common/header.jspf" %>

<section class="container section">
    <h1 class="page-title">${title}</h1>

    <div class="tabs" role="tablist">
        <button class="tab active" data-tab="ordersTab" role="tab">Orders <span id="pendingCount" class="badge hidden">0</span></button>
        <button class="tab" data-tab="productsTab" role="tab">Products</button>
        <button class="tab" data-tab="deliveriesTab" role="tab">Deliveries</button>
    </div>

    <!-- ORDERS -->
    <div id="ordersTab" class="tab-panel">
        <%-- Status filter chips rendered server-side with JSTL --%>
        <div class="chips" id="orderFilters">
            <button class="chip active" data-status="">All</button>
            <c:forEach var="step" items="${steps}">
                <button class="chip" data-status="${step}">${step}</button>
            </c:forEach>
            <button class="chip" data-status="CANCELLED">CANCELLED</button>
        </div>
        <div class="card table-wrap">
            <table class="table">
                <thead><tr><th>#</th><th>Customer</th><th>Delivery address</th><th>Items</th><th>Total</th><th>Status</th><th>Action</th></tr></thead>
                <tbody id="orderRows"></tbody>
            </table>
        </div>
    </div>

    <!-- PRODUCTS -->
    <div id="productsTab" class="tab-panel hidden">
        <div class="admin-grid">
            <form id="productForm" class="card form-grid">
                <h2 id="productFormTitle">Add product</h2>
                <input type="hidden" name="id">
                <label>Name <input class="input" name="name" required maxlength="100"></label>
                <label>Category
                    <input class="input" name="category" required list="categoryList" maxlength="50">
                    <datalist id="categoryList"></datalist>
                </label>
                <div class="row">
                    <label>Price (₹) <input class="input" name="price" type="number" min="0" step="0.01" required></label>
                    <label>Unit <input class="input" name="unit" required placeholder="kg" maxlength="20"></label>
                </div>
                <div class="row">
                    <label>Stock <input class="input" name="stock" type="number" min="0" required></label>
                    <label>Farmer <input class="input" name="farmerName" maxlength="100"></label>
                </div>
                <label>Description <textarea class="input" name="description" rows="2" maxlength="500"></textarea></label>
                <div>
                    <span class="field-label">Product image</span>
                    <div class="image-field">
                        <div class="image-preview" id="imagePreview" tabindex="0" role="button"
                             aria-label="Choose product image">Click or drop<br>an image here</div>
                        <div class="image-actions">
                            <label class="btn btn-ghost btn-sm">Choose image
                                <input type="file" id="imageFile" accept="image/jpeg,image/png,image/gif,image/bmp" hidden>
                            </label>
                            <button type="button" class="btn btn-danger btn-sm hidden" id="removeImage">Remove image</button>
                            <p class="muted small">JPG, PNG, GIF or BMP up to 10 MB. Auto-rotated, cropped to 4:3 and
                                resized to 800&times;600.</p>
                        </div>
                    </div>
                </div>
                <div class="row">
                    <button class="btn btn-primary" type="submit">Save</button>
                    <button class="btn btn-ghost" type="reset" id="productReset">Clear</button>
                </div>
            </form>
            <div class="card table-wrap">
                <table class="table">
                    <thead><tr><th>Product</th><th>Category</th><th>Price</th><th>Stock</th><th></th></tr></thead>
                    <tbody id="productRows"></tbody>
                </table>
            </div>
        </div>
    </div>

    <!-- DELIVERIES -->
    <div id="deliveriesTab" class="tab-panel hidden">
        <p class="muted small">Deliveries are created when an order is approved. Status changes are made on the Orders tab.</p>
        <div class="card table-wrap">
            <table class="table">
                <thead><tr><th>#</th><th>Order</th><th>Customer</th><th>Address</th><th>Status</th><th>Agent &amp; expected date</th></tr></thead>
                <tbody id="deliveryRows"></tbody>
            </table>
        </div>
    </div>
</section>

<%@ include file="common/footer.jspf" %>
<script src="${pageContext.request.contextPath}/js/admin.js?v=${assetVersion}"></script>
</body>
</html>
