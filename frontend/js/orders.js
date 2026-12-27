async function loadOrders() {
  const wrap = document.getElementById("ordersContent");
  if (!wrap) return;
  if (!isCustomer()) { wrap.innerHTML = "<p class='text-muted'>Please <a href='customer-login.html'>login</a>.</p>"; return; }
  try {
    const orders = await api("/api/orders/my");
    if (!orders.length) { wrap.innerHTML = "<p class='text-muted'>No orders yet. <a href='products.html'>Shop now</a></p>"; return; }
    wrap.innerHTML = `<table class="table"><thead><tr><th>Order</th><th>Total</th><th>Payment</th><th>Status</th><th></th></tr></thead><tbody>
      ${orders.map(o => `<tr>
        <td>${o.orderCode}</td><td>${formatMoney(o.totalAmount)}</td>
        <td><span class="badge badge-${o.paymentStatus.toLowerCase()}">${o.paymentStatus}</span></td>
        <td><span class="badge badge-${o.orderStatus.toLowerCase()}">${o.orderStatus}</span></td>
        <td><button class="btn btn-outline btn-sm" onclick="viewOrder(${o.id})">View</button></td>
      </tr>`).join("")}
    </tbody></table>`;
  } catch (e) { wrap.innerHTML = "<p class='text-muted'>Failed to load orders.</p>"; }
}

async function viewOrder(id) {
  const el = document.getElementById("orderDetail");
  try {
    const o = await api("/api/orders/" + id);
    el.innerHTML = `<div class="card"><h3>${o.orderCode}</h3>
      <p><strong>Address:</strong> ${o.deliveryAddress}</p>
      <p><strong>Status:</strong> ${o.orderStatus} | <strong>Payment:</strong> ${o.paymentStatus}</p>
      <table class="table"><thead><tr><th>Product</th><th>Qty</th><th>Price</th><th>Subtotal</th></tr></thead><tbody>
        ${o.items.map(i => `<tr><td>${i.productName}</td><td>${i.quantity}</td><td>${formatMoney(i.price)}</td><td>${formatMoney(i.subtotal)}</td></tr>`).join("")}
      </tbody></table>
      <p><strong>Total:</strong> ${formatMoney(o.totalAmount)}</p>
      <a class="btn btn-outline btn-sm" href="payment.html?orderId=${o.id}">Payment</a>
    </div>`;
  } catch (e) { el.innerHTML = "<p class='text-muted'>Failed to load order.</p>"; }
}

document.addEventListener("DOMContentLoaded", () => { if (document.getElementById("ordersContent")) loadOrders(); });