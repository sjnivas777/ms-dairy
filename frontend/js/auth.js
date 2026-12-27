function showMsg(text, type = "error") {
  const el = document.getElementById("msg");
  if (!el) return;
  el.className = "alert alert-" + (type === "error" ? "error" : "success");
  el.textContent = text;
}

async function initCustomerLogin() {
  document.getElementById("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const emailOrPhone = document.getElementById("emailOrPhone").value.trim();
    const password = document.getElementById("password").value;
    try {
      const data = await api("/api/auth/login", { method: "POST", body: JSON.stringify({ emailOrPhone, password }) });
      setToken(data.token);
      setUser({ id: data.userId, fullName: data.fullName, email: data.email, role: data.role });
      toast("Login successful");
      window.location.href = "../index.html";
    } catch (err) { showMsg(err.message); }
  });
}

async function initAdminLogin() {
  document.getElementById("loginForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const emailOrPhone = document.getElementById("emailOrPhone").value.trim();
    const password = document.getElementById("password").value;
    try {
      const data = await api("/api/auth/admin/login", { method: "POST", body: JSON.stringify({ emailOrPhone, password }) });
      setToken(data.token);
      setUser({ id: data.userId, fullName: data.fullName, email: data.email, role: data.role });
      toast("Admin login successful");
      window.location.href = "admin-dashboard.html";
    } catch (err) { showMsg(err.message); }
  });
}

async function initForgotPassword() {
  document.getElementById("forgotForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const email = document.getElementById("email").value.trim();
    try {
      await api("/api/auth/forgot-password", { method: "POST", body: JSON.stringify({ email }) });
      showMsg("If the email exists, a reset token has been generated. Check backend logs for the token (dev mode).", "success");
    } catch (err) { showMsg(err.message); }
  });
}

async function initRegister() {
  document.getElementById("registerForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    const fullName = document.getElementById("fullName").value.trim();
    const email = document.getElementById("email").value.trim();
    const phone = document.getElementById("phone").value.trim();
    const address = document.getElementById("address").value.trim();
    const password = document.getElementById("password").value;
    const confirmPassword = document.getElementById("confirmPassword").value;
    if (password !== confirmPassword) { showMsg("Passwords do not match"); return; }
    try {
      const data = await api("/api/auth/register", { method: "POST", body: JSON.stringify({ fullName, email, phone, password, confirmPassword, address }) });
      setToken(data.token);
      setUser({ id: data.userId, fullName: data.fullName, email: data.email, role: data.role });
      toast("Registration successful");
      window.location.href = "../index.html";
    } catch (err) { showMsg(err.message); }
  });
}