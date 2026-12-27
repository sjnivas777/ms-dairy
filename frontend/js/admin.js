if (!isAdmin()) { /* guard */ }

const tabContent = () => document.getElementById("tabContent");

function setMsg(text, type = "error") {
  const el = document.getElementById("adminMsg");
  if (!el) return;
  el.innerHTML = text ? `<div class="alert alert-${type === "error" ? "error" : "success"}">${text}</div>` : "";
}

document.addEventListener("DOMContentLoaded", () => {
  if (!document.getElementById("tabs")) return;
  // Frontend guard: non-admin users are sent to the normal homepage.
  if (!isAdmin()) { window.location.href = "../index.html"; return; }
  const u = getUser();
  const w = document.getElementById("adminWelcome");
  if (w && u) w.textContent = "Signed in as " + u.fullName + " (" + u.email + ")";
  document.querySelectorAll(".tab-btn").forEach(b => b.addEventListener("click", () => {
    document.querySelectorAll(".tab-btn").forEach(x => x.classList.remove("active"));
    b.classList.add("active");
    loadTab(b.dataset.tab);
  }));
  loadTab("dashboard");
});

async function loadTab(tab) {
  const el = tabContent();
  el.innerHTML = '<div class="loading-wrap"><div class="loader"></div></div>';
  try {
    if (tab === "dashboard") await renderDashboard(el);
    else if (tab === "products") await renderProducts(el);
    else if (tab === "categories") await renderCategories(el);
    else if (tab === "orders") await renderOrders(el);
    else if (tab === "customers") await renderCustomers(el);
    else if (tab === "locations") await renderLocations(el);
    else if (tab === "qr") await renderQr(el);
    else if (tab === "reports") await renderReports(el);
    else if (tab === "profile") await renderProfile(el);
  } catch (e) { el.innerHTML = "<p class='text-muted'>Failed: " + e.message + "</p>"; }
}

async function renderDashboard(el) {
  const [d, orders] = await Promise.all([api("/api/admin/dashboard"), api("/api/admin/orders")]);
  el.innerHTML = `
    <div class="stat-grid">
      <div class="stat-card"><h4>Total Products</h4><div class="val">${d.totalProducts}</div></div>
      <div class="stat-card"><h4>Total Customers</h4><div class="val">${d.totalCustomers}</div></div>
      <div class="stat-card"><h4>Total Orders</h4><div class="val">${d.totalOrders}</div></div>
      <div class="stat-card"><h4>Total Revenue</h4><div class="val">${formatMoney(d.totalRevenue)}</div></div>
      <div class="stat-card"><h4>Pending Orders</h4><div class="val">${d.pendingOrders}</div></div>
      <div class="stat-card"><h4>Completed</h4><div class="val">${d.completedOrders}</div></div>
    </div>
    <div class="card chart-wrap"><canvas id="ordersChart"></canvas></div>
    <h3 class="mt-4">Recent Orders</h3>
    <table class="table"><thead><tr><th>Order</th><th>Customer</th><th>Total</th><th>Status</th></tr></thead><tbody>
      ${(d.recentOrders || []).map(o => `<tr><td>${o.orderCode}</td><td>${o.customerName}</td><td>${formatMoney(o.totalAmount)}</td><td>${o.orderStatus}</td></tr>`).join("")}
    </tbody></table>`;
  // Data visualisation: order status distribution
  const counts = {};
  orders.forEach(o => { counts[o.orderStatus] = (counts[o.orderStatus] || 0) + 1; });
  const statuses = ["PENDING", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"];
  const data = statuses.map(s => counts[s] || 0);
  const canvas = document.getElementById("ordersChart");
  if (canvas && window.Chart && data.every(v => v === 0)) {
    canvas.parentElement.innerHTML = '<div class="chart-empty">No orders yet. The order status chart will show here once orders exist.</div>';
  } else if (canvas && window.Chart) {
    new Chart(canvas, {
      type: "doughnut",
      data: { labels: statuses, datasets: [{ data, backgroundColor: ["#f59e0b", "#3b82f6", "#8b5cf6", "#16a34a", "#ef4444"], borderWidth: 0, hoverOffset: 8 }] },
      options: { responsive: true, maintainAspectRatio: false, cutout: "62%", plugins: { legend: { position: "bottom", labels: { font: { family: "Poppins", size: 12 }, padding: 14 } } } }
    });
  }
}

async function renderProfile(el) {
  const u = getUser();
  const p = await api("/api/customer/profile");
  el.innerHTML = `
    <div class="card mb-3" style="max-width:600px">
      <h3>Account Settings</h3>
      <div id="profMsg"></div>
      <form id="profForm">
        <div class="form-group"><label>Full Name</label><input class="form-control" id="prName" value="${p.fullName || ""}" required /></div>
        <div class="form-group"><label>Email</label><input class="form-control" value="${p.email || ""}" disabled /></div>
        <div class="form-group"><label>Phone</label><input class="form-control" id="prPhone" value="${p.phone || ""}" required /></div>
        <div class="form-group"><label>Address</label><textarea class="form-control" id="prAddress">${p.address || ""}</textarea></div>
        <button class="btn btn-primary" type="submit">Save Profile</button>
      </form>
    </div>
    <div class="card" style="max-width:600px">
      <h3>Change Password</h3>
      <div id="pwdMsg"></div>
      <form id="pwdForm">
        <div class="form-group"><label>Current Password</label><input class="form-control" type="password" id="oldPwd" required /></div>
        <div class="form-group"><label>New Password</label><input class="form-control" type="password" id="newPwd" required /></div>
        <button class="btn btn-primary" type="submit">Update Password</button>
      </form>
    </div>`;
  document.getElementById("profForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
      await api("/api/customer/profile", { method: "PUT", body: JSON.stringify({
        fullName: document.getElementById("prName").value.trim(),
        phone: document.getElementById("prPhone").value.trim(),
        address: document.getElementById("prAddress").value.trim()
      }) });
      if (u) { u.fullName = document.getElementById("prName").value.trim(); setUser(u); }
      document.getElementById("profMsg").innerHTML = '<div class="alert alert-success">Profile updated</div>';
    } catch (err) { document.getElementById("profMsg").innerHTML = '<div class="alert alert-error">' + err.message + '</div>'; }
  });
  document.getElementById("pwdForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
      await api("/api/customer/change-password", { method: "PUT", body: JSON.stringify({
        oldPassword: document.getElementById("oldPwd").value,
        newPassword: document.getElementById("newPwd").value
      }) });
      document.getElementById("pwdMsg").innerHTML = '<div class="alert alert-success">Password changed</div>';
      document.getElementById("pwdForm").reset();
    } catch (err) { document.getElementById("pwdMsg").innerHTML = '<div class="alert alert-error">' + err.message + '</div>'; }
  });
}

async function renderProducts(el) {
  const [products, categories] = await Promise.all([api("/api/admin/products"), api("/api/admin/categories")]);
  el.innerHTML = `
    <h3>Add Product</h3>
    <div class="card mb-3" style="max-width:600px">
      <form id="addProductForm">
        <div class="form-group"><label>Name</label><input class="form-control" id="pName" required /></div>
        <div class="form-group"><label>Description</label><textarea class="form-control" id="pDesc"></textarea></div>
        <div class="form-group"><label>Category</label><select class="form-control" id="pCat">${categories.map(c=>`<option value="${c.id}">${c.name}</option>`).join("")}</select></div>
        <div class="form-group"><label>Quantity</label><input class="form-control" id="pQty" /></div>
        <div class="form-group"><label>Weight</label><input class="form-control" id="pWeight" /></div>
        <div class="form-group"><label>Price</label><input class="form-control" type="number" step="0.01" id="pPrice" required /></div>
        <div class="form-group"><label>Discount Price</label><input class="form-control" type="number" step="0.01" id="pDisc" /></div>
        <div class="form-group"><label>Stock</label><input class="form-control" type="number" id="pStock" value="0" /></div>
        <div class="form-group"><label>Featured</label><input type="checkbox" id="pFeat" /></div>
        <button class="btn btn-primary" type="submit">Add Product</button>
      </form>
    </div>
    <h3>All Products</h3>
    <table class="table"><thead><tr><th>Name</th><th>Category</th><th>Price</th><th>Stock</th><th>Status</th><th>Image</th><th></th></tr></thead><tbody>
      ${products.map(p => `<tr>
        <td>${p.name}</td><td>${p.category?.name || "-"}</td><td>${formatMoney(p.discountPrice || p.price)}</td><td>${p.stock}</td><td>${p.status}</td>
        <td><input type="file" accept="image/*" onchange="uploadProductImage(${p.id}, this)" /></td>
        <td><button class="btn btn-danger btn-sm" onclick="deleteProduct(${p.id})">Delete</button></td>
      </tr>`).join("")}
    </tbody></table>`;
  document.getElementById("addProductForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
      await api("/api/admin/products", { method: "POST", body: JSON.stringify({
        name: document.getElementById("pName").value.trim(),
        description: document.getElementById("pDesc").value.trim(),
        categoryId: Number(document.getElementById("pCat").value),
        quantity: document.getElementById("pQty").value.trim(),
        weight: document.getElementById("pWeight").value.trim(),
        price: Number(document.getElementById("pPrice").value),
        discountPrice: document.getElementById("pDisc").value ? Number(document.getElementById("pDisc").value) : null,
        stock: Number(document.getElementById("pStock").value) || 0,
        status: "ACTIVE",
        featured: document.getElementById("pFeat").checked
      }) });
      setMsg("Product added", "success");
      loadTab("products");
    } catch (err) { setMsg(err.message); }
  });
}

async function uploadProductImage(id, input) {
  const file = input.files[0];
  if (!file) return;
  const fd = new FormData(); fd.append("file", file);
  try {
    const t = getToken();
    const res = await fetch(API_BASE + "/api/admin/products/" + id + "/image", { method: "POST", headers: { Authorization: "Bearer " + t }, body: fd });
    if (!res.ok) throw new Error("Upload failed");
    setMsg("Image uploaded", "success");
  } catch (e) { setMsg(e.message); }
}

async function deleteProduct(id) {
  if (!confirm("Delete this product?")) return;
  try { await api("/api/admin/products/" + id, { method: "DELETE" }); setMsg("Deleted", "success"); loadTab("products"); }
  catch (e) { setMsg(e.message); }
}

async function renderCategories(el) {
  const cats = await api("/api/admin/categories");
  el.innerHTML = `
    <h3>Add Category</h3>
    <div class="card mb-3" style="max-width:400px">
      <form id="addCatForm">
        <div class="form-group"><label>Name</label><input class="form-control" id="cName" required /></div>
        <div class="form-group"><label>Description</label><input class="form-control" id="cDesc" /></div>
        <div class="form-group"><label>Image URL</label><input class="form-control" id="cImg" /></div>
        <button class="btn btn-primary" type="submit">Add Category</button>
      </form>
    </div>
    <table class="table"><thead><tr><th>Name</th><th>Description</th></tr></thead><tbody>
      ${cats.map(c => `<tr><td>${c.name}</td><td>${c.description || "-"}</td></tr>`).join("")}
    </tbody></table>`;
  document.getElementById("addCatForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    try {
      await api("/api/admin/categories", { method: "POST", body: JSON.stringify({
        name: document.getElementById("cName").value.trim(),
        description: document.getElementById("cDesc").value.trim(),
        imageUrl: document.getElementById("cImg").value.trim()
      }) });
      setMsg("Category added", "success");
      loadTab("categories");
    } catch (err) { setMsg(err.message); }
  });
}

async function renderOrders(el) {
  const orders = await api("/api/admin/orders");
  el.innerHTML = `
    <table class="table"><thead><tr><th>Order</th><th>Customer</th><th>Total</th><th>Payment</th><th>Status</th><th>Update</th></tr></thead><tbody>
      ${orders.map(o => `<tr>
        <td>${o.orderCode}</td><td>${o.customerName}<br/><small>${o.customerPhone || ""}</small></td><td>${formatMoney(o.totalAmount)}</td>
        <td><span class="badge badge-${o.paymentStatus.toLowerCase()}">${o.paymentStatus}</span></td>
        <td><span class="badge badge-${o.orderStatus.toLowerCase()}">${o.orderStatus}</span></td>
        <td>
          <select class="form-control" style="width:130px;display:inline-block" id="st_${o.id}">
            ${["PENDING","PROCESSING","SHIPPED","DELIVERED","CANCELLED"].map(s=>`<option value="${s}" ${s===o.orderStatus?"selected":""}>${s}</option>`).join("")}
          </select>
          <button class="btn btn-primary btn-sm" onclick="updateOrderStatus(${o.id})">Save</button>
          ${o.paymentStatus === "PENDING" ? `<button class="btn btn-outline btn-sm" onclick="verifyPayment(${o.id},'PAID')">Verify Pay</button>` : ""}
        </td>
      </tr>`).join("")}
    </tbody></table>`;
}

async function updateOrderStatus(id) {
  const status = document.getElementById("st_" + id).value;
  try { await api("/api/admin/orders/" + id + "/status", { method: "PUT", body: JSON.stringify({ status }) }); setMsg("Status updated", "success"); loadTab("orders"); }
  catch (e) { setMsg(e.message); }
}

async function verifyPayment(id, status) {
  try { await api("/api/admin/payments/" + id + "/verify", { method: "PUT", body: JSON.stringify({ status }) }); setMsg("Payment verified", "success"); loadTab("orders"); }
  catch (e) { setMsg(e.message); }
}

async function renderCustomers(el) {
  const customers = await api("/api/admin/customers");
  el.innerHTML = `<table class="table"><thead><tr><th>Name</th><th>Email</th><th>Phone</th><th>Orders</th><th>Blocked</th><th></th></tr></thead><tbody>
    ${customers.map(c => `<tr>
      <td>${c.fullName}</td><td>${c.email}</td><td>${c.phone || "-"}</td><td>${c.orderCount}</td><td>${c.blocked ? "Yes" : "No"}</td>
      <td><button class="btn btn-outline btn-sm" onclick="toggleBlock(${c.id}, ${!c.blocked})">${c.blocked ? "Unblock" : "Block"}</button></td>
    </tr>`).join("")}
  </tbody></table>`;
}

async function toggleBlock(id, blocked) {
  try { await api("/api/admin/customers/" + id + "/block", { method: "PUT", body: JSON.stringify({ blocked }) }); setMsg("Updated", "success"); loadTab("customers"); }
  catch (e) { setMsg(e.message); }
}

async function renderLocations(el) {
  const locs = await api("/api/admin/locations");
  el.innerHTML = `
    <table class="table"><thead><tr><th>Order</th><th>Customer</th><th>Phone</th><th>Address</th><th>Lat</th><th>Lng</th><th>Map</th></tr></thead><tbody>
      ${locs.map(l => `<tr>
        <td>${l.orderCode}</td><td>${l.customerName}</td><td>${l.customerPhone || "-"}</td><td>${l.deliveryAddress || "-"}</td>
        <td>${l.latitude != null ? l.latitude.toFixed(4) : "-"}</td><td>${l.longitude != null ? l.longitude.toFixed(4) : "-"}</td>
        <td>${l.latitude != null ? `<a href="https://maps.google.com/?q=${l.latitude},${l.longitude}" target="_blank">View</a>` : "-"}</td>
      </tr>`).join("")}
    </tbody></table>
    <div id="mapWrap" class="mt-3"></div>`;
}

async function renderQr(el) {
  const s = await api("/api/admin/payment-settings");
  el.innerHTML = `
    <div class="card" style="max-width:500px">
      <h3>Payment QR Settings</h3>
      <div id="qrMsg"></div>
      <form id="qrForm">
        <div class="form-group"><label>UPI ID</label><input class="form-control" id="upiId" value="${s.upiId || ""}" /></div>
        <div class="form-group"><label>Instructions</label><textarea class="form-control" id="instr">${s.instructions || ""}</textarea></div>
        <div class="form-group"><label>COD Enabled</label><input type="checkbox" id="cod" ${s.codEnabled ? "checked" : ""} /></div>
        <div class="form-group"><label>QR Image</label><input type="file" id="qrFile" accept="image/*" class="form-control" /></div>
        ${s.qrImageUrl ? `<img src="${assetUrl(s.qrImageUrl)}" alt="QR" style="max-width:160px;margin:8px 0" />` : ""}
        <button class="btn btn-primary" type="submit">Save</button>
      </form>
    </div>`;
  document.getElementById("qrForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const file = document.getElementById("qrFile").files[0];
    const fd = new FormData();
    if (file) fd.append("file", file);
    fd.append("upiId", document.getElementById("upiId").value.trim());
    fd.append("instructions", document.getElementById("instr").value.trim());
    fd.append("codEnabled", document.getElementById("cod").checked);
    try {
      const t = getToken();
      const res = await fetch(API_BASE + "/api/admin/payment-settings/qr", { method: "POST", headers: { Authorization: "Bearer " + t }, body: fd });
      if (!res.ok) throw new Error("Save failed");
      document.getElementById("qrMsg").innerHTML = '<div class="alert alert-success">Saved</div>';
    } catch (err) { document.getElementById("qrMsg").innerHTML = '<div class="alert alert-error">' + err.message + '</div>'; }
  });
}

async function renderReports(el) {
  const r = await api("/api/admin/reports/summary?period=daily");
  el.innerHTML = `
    <h3>Sales Report (Daily)</h3>
    <div class="stat-grid">
      <div class="stat-card"><h4>Total Orders</h4><div class="val">${r.totalOrders}</div></div>
      <div class="stat-card"><h4>Total Revenue</h4><div class="val">${formatMoney(r.totalRevenue)}</div></div>
    </div>
    <h4 class="mt-3">Best Selling</h4>
    <table class="table"><thead><tr><th>Product</th><th>Qty Sold</th><th>Revenue</th></tr></thead><tbody>
      ${(r.bestSelling || []).map(b => `<tr><td>${b.productName}</td><td>${b.quantitySold}</td><td>${formatMoney(b.revenue)}</td></tr>`).join("")}
    </tbody></table>
    <a class="btn btn-outline mt-3" href="${API_BASE}/api/admin/reports/export" target="_blank">Export CSV</a>`;
}