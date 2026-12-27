async function addToCart(productId, quantity) {
  if (!isCustomer()) { toast("Please login as customer"); window.location.href = "customer-login.html"; return; }
  try {
    const cart = await api("/api/cart/items", { method: "POST", body: JSON.stringify({ productId, quantity }) });
    setCartCount(cart.items.reduce((s, i) => s + i.quantity, 0));
    toast("Added to cart");
  } catch (e) { toast(e.message); }
}

async function loadCart() {
  const wrap = document.getElementById("cartContent");
  if (!wrap) return;
  if (!isCustomer()) { wrap.innerHTML = "<p class='text-muted'>Please <a href='customer-login.html'>login</a> to view your cart.</p>"; return; }
  try {
    const cart = await api("/api/cart");
    setCartCount(cart.items.reduce((s, i) => s + i.quantity, 0));
    if (!cart.items.length) { wrap.innerHTML = "<p class='text-muted'>Your cart is empty. <a href='products.html'>Shop now</a></p>"; return; }
    wrap.innerHTML = `
      <table class="table">
        <thead><tr><th>Product</th><th>Price</th><th>Qty</th><th>Subtotal</th><th></th></tr></thead>
        <tbody>
          ${cart.items.map(i => `<tr>
            <td>${i.productName}</td>
            <td>${formatMoney(i.discountPrice || i.price)}</td>
            <td><input type="number" min="1" value="${i.quantity}" class="form-control" style="width:80px" onchange="updateCartItem(${i.id}, this.value)" /></td>
            <td>${formatMoney(i.subtotal)}</td>
            <td><button class="btn btn-danger btn-sm" onclick="removeCartItem(${i.id})">Remove</button></td>
          </tr>`).join("")}
        </tbody>
      </table>
      <div class="card mt-3" style="max-width:320px;margin-left:auto">
        <div class="d-flex" style="justify-content:space-between"><span>Subtotal</span><strong>${formatMoney(cart.subtotal)}</strong></div>
        <div class="d-flex" style="justify-content:space-between"><span>Delivery</span><strong>${formatMoney(cart.deliveryCharge)}</strong></div>
        <hr />
        <div class="d-flex" style="justify-content:space-between"><span>Total</span><strong>${formatMoney(cart.total)}</strong></div>
        <a class="btn btn-primary w-100 mt-3" href="checkout.html">Proceed to Checkout</a>
      </div>`;
  } catch (e) { wrap.innerHTML = "<p class='text-muted'>Failed to load cart.</p>"; }
}

async function updateCartItem(itemId, quantity) {
  try { await api("/api/cart/items/" + itemId, { method: "PUT", body: JSON.stringify({ quantity: Number(quantity) }) }); loadCart(); }
  catch (e) { toast(e.message); loadCart(); }
}

async function removeCartItem(itemId) {
  try { await api("/api/cart/items/" + itemId, { method: "DELETE" }); loadCart(); }
  catch (e) { toast(e.message); }
}

document.addEventListener("DOMContentLoaded", () => { if (document.getElementById("cartContent")) loadCart(); });