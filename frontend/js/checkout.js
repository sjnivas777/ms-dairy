async function loadCheckout() {
  const wrap = document.getElementById("checkoutContent");
  if (!wrap) return;
  if (!isCustomer()) { wrap.innerHTML = "<p class='text-muted'>Please <a href='customer-login.html'>login</a>.</p>"; return; }
  try {
    const cart = await api("/api/cart");
    if (!cart.items.length) { wrap.innerHTML = "<p class='text-muted'>Cart is empty. <a href='products.html'>Shop now</a></p>"; return; }
    wrap.innerHTML = `
      <div class="card" style="max-width:600px">
        <h3>Delivery Details</h3>
        <div id="cmsg"></div>
        <form id="checkoutForm">
          <div class="form-group"><label>Delivery Address</label><textarea class="form-control" id="address" required></textarea></div>
          <div class="form-group"><label>Payment Method</label>
            <select class="form-control" id="paymentMethod"><option value="UPI">UPI</option><option value="COD">Cash on Delivery</option></select>
          </div>
          <div class="form-group"><label><input type="checkbox" id="shareLoc" /> Share my current location</label></div>
          <button class="btn btn-primary w-100" type="submit">Place Order</button>
        </form>
      </div>
      <div class="card mt-3" style="max-width:600px">
        <h4>Order Summary</h4>
        ${cart.items.map(i => `<div class="d-flex" style="justify-content:space-between"><span>${i.productName} x${i.quantity}</span><span>${formatMoney(i.subtotal)}</span></div>`).join("")}
        <hr />
        <div class="d-flex" style="justify-content:space-between"><strong>Total</strong><strong>${formatMoney(cart.total)}</strong></div>
      </div>`;
    document.getElementById("checkoutForm").addEventListener("submit", async (e) => {
      e.preventDefault();
      const share = document.getElementById("shareLoc").checked;
      let lat = null, lng = null;
      if (share && navigator.geolocation) {
        await new Promise((resolve) => navigator.geolocation.getCurrentPosition((pos) => { lat = pos.coords.latitude; lng = pos.coords.longitude; resolve(); }, () => resolve()));
      }
      try {
        const order = await api("/api/orders", { method: "POST", body: JSON.stringify({
          deliveryAddress: document.getElementById("address").value.trim(),
          paymentMethod: document.getElementById("paymentMethod").value,
          shareLocation: share,
          latitude: lat, longitude: lng
        }) });
        toast("Order placed");
        window.location.href = "payment.html?orderId=" + order.id;
      } catch (err) { document.getElementById("cmsg").innerHTML = '<div class="alert alert-error">' + err.message + '</div>'; }
    });
  } catch (e) { wrap.innerHTML = "<p class='text-muted'>Failed to load checkout.</p>"; }
}
async function loadPayment() {
  const wrap = document.getElementById("paymentContent");
  if (!wrap) return;
  const orderId = new URLSearchParams(location.search).get("orderId");
  if (!orderId) { wrap.innerHTML = "<p class='text-muted'>No order specified.</p>"; return; }
  try {
    const [order, settings] = await Promise.all([api("/api/orders/" + orderId), api("/api/payment-settings")]);
    wrap.innerHTML = `
      <div class="card" style="max-width:600px">
        <h3>Order ${order.orderCode}</h3>
        <p>Total: <strong>${formatMoney(order.totalAmount)}</strong></p>
        <p>Payment Method: ${order.paymentMethod}</p>
        <p>Status: <span class="badge badge-${order.paymentStatus.toLowerCase()}">${order.paymentStatus}</span></p>
        ${settings.qrImageUrl ? `<div class="text-center mt-3"><p>Scan & Pay</p><img src="${assetUrl(settings.qrImageUrl)}" alt="UPI QR" style="max-width:240px;margin:0 auto" /><p class="small text-muted">UPI ID: ${settings.upiId || ''}</p></div>` : ''}
        ${order.paymentMethod === 'UPI' ? `
        <div class="mt-3">
          <label>Upload Payment Screenshot</label>
          <input type="file" id="screenshot" accept="image/*" class="form-control" />
          <button class="btn btn-primary btn-sm mt-2" id="uploadBtn">Upload</button>
          <div id="pmsg"></div>
        </div>` : ''}
        <div class="mt-3"><a class="btn btn-outline" href="orders.html">View My Orders</a></div>
      </div>`;
    const up = document.getElementById("uploadBtn");
    if (up) up.addEventListener("click", async () => {
      const file = document.getElementById("screenshot").files[0];
      if (!file) { document.getElementById("pmsg").innerHTML = '<div class="alert alert-error">Select a file</div>'; return; }
      const fd = new FormData(); fd.append("file", file);
      try {
        const t = getToken();
        const res = await fetch(API_BASE + "/api/orders/" + orderId + "/payment-screenshot", { method: "POST", headers: { Authorization: "Bearer " + t }, body: fd });
        const data = await res.json();
        if (!res.ok) throw new Error(data.message || "Upload failed");
        document.getElementById("pmsg").innerHTML = '<div class="alert alert-success">Screenshot uploaded. Awaiting verification.</div>';
      } catch (err) { document.getElementById("pmsg").innerHTML = '<div class="alert alert-error">' + err.message + '</div>'; }
    });
  } catch (e) { wrap.innerHTML = "<p class='text-muted'>Failed to load payment.</p>"; }
}

document.addEventListener("DOMContentLoaded", () => {
  if (document.getElementById("checkoutContent")) loadCheckout();
  if (document.getElementById("paymentContent")) loadPayment();
});