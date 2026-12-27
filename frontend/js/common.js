// MS Dairy - Common utilities
const API_BASE = window.MS_DAIRY_API_BASE || "http://localhost:8080";

// ---------- Premium assets (glassmorphism + 3D) ----------
(function loadPremium() {
  if (!document.getElementById("premiumCss")) {
    const link = document.createElement("link");
    link.id = "premiumCss";
    link.rel = "stylesheet";
    link.href = basePath() + "/css/premium.css?v=2";
    document.head.appendChild(link);
  }
  if (!document.getElementById("premiumJs")) {
    const s = document.createElement("script");
    s.id = "premiumJs";
    s.src = basePath() + "/js/premium.js?v=3";
    s.async = true;
    document.body.appendChild(s);
  }
})();

function basePath() { return location.pathname.includes('/pages/') ? '..' : '.'; }

// ---------- Auth/session helpers ----------
function getToken() { return localStorage.getItem("ms_token"); }
function setToken(t) { localStorage.setItem("ms_token", t); }
function clearToken() { localStorage.removeItem("ms_token"); localStorage.removeItem("ms_user"); }
function getUser() { try { return JSON.parse(localStorage.getItem("ms_user") || "null"); } catch (e) { return null; } }
function setUser(u) { localStorage.setItem("ms_user", JSON.stringify(u)); }

function tokenExpired() {
  const t = getToken();
  if (!t) return true;
  try {
    const payload = JSON.parse(atob(t.split(".")[1].replace(/-/g, "+").replace(/_/g, "/")));
    return payload.exp ? (payload.exp * 1000 < Date.now()) : false;
  } catch (e) { return false; }
}

function isLoggedIn() {
  const u = getUser();
  if (!u || !getToken()) return false;
  if (tokenExpired()) { clearToken(); return false; }
  return true;
}
function isAdmin() { const u = getUser(); return isLoggedIn() && u.role === "ROLE_ADMIN"; }
function isCustomer() { const u = getUser(); return isLoggedIn() && u.role === "ROLE_CUSTOMER"; }

// ---------- API helper ----------
async function api(path, options = {}) {
  const opts = { ...options };
  opts.headers = { "Content-Type": "application/json", ...(options.headers || {}) };
  const t = getToken();
  if (t) opts.headers["Authorization"] = "Bearer " + t;
  const res = await fetch(API_BASE + path, opts);
  let data = null;
  try { data = await res.json(); } catch (e) { data = null; }
  if (!res.ok) {
    if (res.status === 401) {
      clearToken();
      if (typeof onUnauthorized === "function") onUnauthorized();
    }
    const msg = (data && (data.message || data.error)) || res.statusText || "Request failed";
    throw new Error(msg);
  }
  return data;
}

function onUnauthorized() {
  // Unauthorized API access (e.g. expired/invalid admin token) -> normal homepage
  if (location.pathname.includes('/pages/admin-')) {
    window.location.href = basePath() + "/index.html";
  }
}

function toast(msg, type = "info") {
  let el = document.getElementById("toast");
  if (!el) { el = document.createElement("div"); el.id = "toast"; el.className = "toast"; document.body.appendChild(el); }
  el.textContent = msg;
  el.className = "toast show";
  setTimeout(() => el.classList.remove("show"), 3000);
}

function showLoading(el) { if (el) el.innerHTML = '<div class="loading-wrap"><div class="loader"></div></div>'; }
function formatMoney(n) { return "₹" + Number(n).toFixed(2); }
// Resolve backend-served upload paths (e.g. /uploads/products/x.jpg) to the API host.
function assetUrl(url) {
  if (!url) return url;
  if (url.startsWith("/") && !url.startsWith("//")) return API_BASE + url;
  return url;
}
function stars(n) { return "★".repeat(n) + "☆".repeat(5 - n); }

// ---------- Navbar / footer ----------
function renderNav() {
  const nav = document.getElementById("navbar");
  if (!nav) return;
  nav.classList.add("navbar");
  const b = basePath();
  const u = getUser();
  const logged = isLoggedIn();
  const cartCount = getCartCount();
  nav.innerHTML = `
    <div class="container">
      <a class="brand" href="${b}/index.html">MS DAIRY</a>
      <nav>
        <a href="${b}/index.html">Home</a>
        <a href="${b}/pages/products.html">Products</a>
        ${isCustomer() ? '<a href="' + b + '/pages/cart.html">Cart <span class="cart-badge" id="cartBadge">' + cartCount + '</span></a>' : ''}
        ${isCustomer() ? '<a href="' + b + '/pages/orders.html">My Orders</a>' : ''}
        ${isAdmin() ? '<a href="' + b + '/pages/admin-dashboard.html">Admin</a>' : ''}
        ${logged ? '<a href="#" onclick="logout();return false;">Logout (' + u.fullName + ')</a>' : '<a href="' + b + '/pages/customer-login.html">Login</a><a href="' + b + '/pages/register.html">Register</a>'}
      </nav>
    </div>`;
}

function getCartCount() {
  try { return JSON.parse(localStorage.getItem("ms_cart_count") || "0"); } catch (e) { return 0; }
}
function setCartCount(n) { localStorage.setItem("ms_cart_count", String(n)); const b = document.getElementById("cartBadge"); if (b) b.textContent = n; }

function logout() {
  clearToken();
  // Go to homepage after logout (session cleared on client; JWT is stateless)
  window.location.href = basePath() + "/index.html";
}

function renderFooter() {
  const f = document.getElementById("footer");
  if (!f) return;
  f.classList.add("site-footer");
  f.innerHTML = `<div class="container"><p>&copy; ${new Date().getFullYear()} MS DAIRY. All rights reserved.</p></div>`;
}

document.addEventListener("DOMContentLoaded", () => {
  renderNav();
  renderFooter();
});