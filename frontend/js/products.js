let allProducts = [];
let categories = [];

async function loadProductsPage() {
  const grid = document.getElementById("products");
  try {
    const [prods, cats] = await Promise.all([api("/api/products"), api("/api/categories")]);
    allProducts = prods;
    categories = cats;
    const sel = document.getElementById("category");
    cats.forEach(c => { const o = document.createElement("option"); o.value = c.id; o.textContent = c.name; sel.appendChild(o); });
    renderProducts();
  } catch (e) { grid.innerHTML = "<p class='text-muted'>Failed to load products.</p>"; }
  document.getElementById("search").addEventListener("input", renderProducts);
  document.getElementById("category").addEventListener("change", renderProducts);
  document.getElementById("sort").addEventListener("change", renderProducts);
}

function renderProducts() {
  const search = (document.getElementById("search").value || "").toLowerCase();
  const cat = document.getElementById("category").value;
  const sort = document.getElementById("sort").value;
  let list = allProducts.filter(p => p.name.toLowerCase().includes(search) && (!cat || String(p.category?.id) === cat));
  if (sort === "price_asc") list.sort((a,b) => (a.discountPrice||a.price) - (b.discountPrice||b.price));
  else if (sort === "price_desc") list.sort((a,b) => (b.discountPrice||b.price) - (a.discountPrice||a.price));
  else if (sort === "name") list.sort((a,b) => a.name.localeCompare(b.name));
  const grid = document.getElementById("products");
  grid.innerHTML = list.map(productCard).join("") || "<p class='text-muted'>No products found.</p>";
}

function productCard(p) {
  const price = p.discountPrice || p.price;
  return `<div class="card product-card">
    <img src="${assetUrl(p.imageUrl) || 'https://via.placeholder.com/220x180?text=MS+Dairy'}" alt="${p.name}" />
    <h3>${p.name}</h3>
    <p class="text-muted small">${p.description || ""}</p>
    <div class="price">${formatMoney(price)} ${p.discountPrice ? '<span class="price-old">' + formatMoney(p.price) + '</span>' : ''}</div>
    <a class="btn btn-outline btn-sm mt-2" href="product-details.html?id=${p.id}">View</a>
  </div>`;
}

async function loadProductDetails() {
  const wrap = document.getElementById("productDetail");
  const id = new URLSearchParams(location.search).get("id");
  if (!id) { wrap.innerHTML = "<p class='text-muted'>Product not found.</p>"; return; }
  try {
    const p = await api("/api/products/" + id);
    const price = p.discountPrice || p.price;
    wrap.innerHTML = `
      <div class="card" style="display:grid;grid-template-columns:1fr 1fr;gap:20px">
        <img src="${assetUrl(p.imageUrl) || 'https://via.placeholder.com/500x400?text=MS+Dairy'}" alt="${p.name}" style="border-radius:8px;width:100%;max-height:420px;object-fit:cover" />
        <div>
          <h2>${p.name}</h2>
          <p class="text-muted">${p.category?.name || ""}</p>
          <p>${p.description || ""}</p>
          <div class="price" style="font-size:1.6rem">${formatMoney(price)} ${p.discountPrice ? '<span class="price-old">' + formatMoney(p.price) + '</span>' : ''}</div>
          <ul class="small">
            <li><strong>Quantity:</strong> ${p.quantity || "-"}</li>
            <li><strong>Weight:</strong> ${p.weight || "-"}</li>
            <li><strong>Stock:</strong> ${p.stock > 0 ? "In Stock (" + p.stock + ")" : "Out of Stock"}</li>
          </ul>
          ${isCustomer() && p.stock > 0 ? `<div class="d-flex gap-2 align-center mt-3">
            <input type="number" min="1" max="${p.stock}" value="1" id="qty" class="form-control" style="width:80px" />
            <button class="btn btn-primary" id="addBtn">Add to Cart</button>
          </div>` : (!isCustomer() ? '<p class="mt-3"><a href="customer-login.html">Login</a> to add to cart.</p>' : '')}
        </div>
      </div>
      <div class="mt-4">
        <h3>Customer Reviews</h3>
        <div id="reviews"></div>
        ${isCustomer() ? `<div class="card mt-3"><h4>Write a Review</h4><div id="reviewMsg"></div>
          <form id="reviewForm">
            <div class="form-group"><label>Rating</label><select class="form-control" id="rating"><option value="5">5 Stars</option><option value="4">4 Stars</option><option value="3">3 Stars</option><option value="2">2 Stars</option><option value="1">1 Star</option></select></div>
            <div class="form-group"><label>Comment</label><textarea class="form-control" id="comment" required></textarea></div>
            <button class="btn btn-primary btn-sm" type="submit">Submit Review</button>
          </form></div>` : ''}
      </div>`;
    const addBtn = document.getElementById("addBtn");
    if (addBtn) addBtn.addEventListener("click", () => addToCart(p.id, Number(document.getElementById("qty").value) || 1));
    loadProductReviews(id);
    const rf = document.getElementById("reviewForm");
    if (rf) rf.addEventListener("submit", async (e) => {
      e.preventDefault();
      try {
        await api("/api/reviews", { method: "POST", body: JSON.stringify({ productId: Number(id), rating: Number(document.getElementById("rating").value), comment: document.getElementById("comment").value }) });
        document.getElementById("reviewMsg").innerHTML = '<div class="alert alert-success">Review submitted. Thank you!</div>';
        document.getElementById("comment").value = "";
        loadProductReviews(id);
      } catch (err) { document.getElementById("reviewMsg").innerHTML = '<div class="alert alert-error">' + err.message + '</div>'; }
    });
  } catch (e) { wrap.innerHTML = "<p class='text-muted'>Product not found.</p>"; }
}

async function loadProductReviews(id) {
  const el = document.getElementById("reviews");
  if (!el) return;
  try {
    const reviews = await api("/api/products/" + id + "/reviews");
    el.innerHTML = reviews.map(r => `<div class="card mb-2"><div class="d-flex" style="justify-content:space-between"><strong>${r.userName || "Customer"}</strong><span class="stars">${stars(r.rating)}</span></div><p class="mb-0 small">${r.comment || ""}</p><div class="text-muted small">${new Date(r.createdAt).toLocaleDateString()}</div></div>`).join("") || "<p class='text-muted'>No reviews yet.</p>";
  } catch (e) { el.innerHTML = "<p class='text-muted'>Failed to load reviews.</p>"; }
}

document.addEventListener("DOMContentLoaded", () => {
  if (document.getElementById("products")) loadProductsPage();
  if (document.getElementById("productDetail")) loadProductDetails();
});