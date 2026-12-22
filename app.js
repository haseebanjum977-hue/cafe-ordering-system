const STORAGE_KEY = "juniper-cafe-web-v1";
const sampleMenu = [
  { id: 1, name: "Tea", price: 150, stock: 20, emoji: "🍵", bg: "#e7eee3", category: "Drinks" },
  { id: 2, name: "Coffee", price: 250, stock: 15, emoji: "☕", bg: "#eee2d5", category: "Drinks" },
  { id: 3, name: "Burger", price: 450, stock: 10, emoji: "🍔", bg: "#f4e3c9", category: "Mains" },
  { id: 4, name: "Club Sandwich", price: 350, stock: 8, emoji: "🥪", bg: "#e9efd9", category: "Mains" },
  { id: 5, name: "French Fries", price: 200, stock: 25, emoji: "🍟", bg: "#f7e9c8", category: "Sides" },
  { id: 6, name: "Chocolate Cake", price: 300, stock: 5, emoji: "🍰", bg: "#f0e0df", category: "Desserts" },
  { id: 7, name: "Pizza Slice", price: 400, stock: 0, emoji: "🍕", bg: "#f4dfd1", category: "Mains" }
];
const sampleUsers = [
  { username: "staff", password: "staff123", role: "Staff" },
  { username: "ali", password: "ali123", role: "Customer" },
  { username: "sara", password: "sara123", role: "Customer" }
];
const statusSteps = ["Pending", "Preparing", "Ready", "Completed"];
const iconByView = { dashboard: "⌂", menu: "▦", orders: "▤", staffOrders: "⇄", staffMenu: "☷" };
let saved;
try {
  saved = JSON.parse(localStorage.getItem(STORAGE_KEY) || "null");
} catch (error) {
  console.error("Could not read saved cafe data.", error);
}
const state = saved && Array.isArray(saved.menu) && Array.isArray(saved.users) && Array.isArray(saved.orders)
  ? saved
  : { menu: sampleMenu, users: sampleUsers, orders: [], nextItemId: 8, nextOrderId: 1 };
let activeUser = null;
let view = "dashboard";
let authMode = "login";
let menuSearch = "";
let menuSort = "featured";
let toastTimer;

const app = document.getElementById("app");
const toastEl = document.getElementById("toast");

function persist() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (error) {
    console.error("Could not save cafe data.", error);
    showToast("Changes could not be saved in this browser.");
  }
}

function escapeHtml(value) {
  return String(value).replace(/[&<>"']/g, (char) => ({
    "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
  })[char]);
}

function money(value) {
  return `PKR ${Number(value).toLocaleString("en-PK")}`;
}

function showToast(message) {
  toastEl.textContent = message;
  toastEl.classList.add("visible");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toastEl.classList.remove("visible"), 2600);
}

function initials(name) {
  return name.slice(0, 2).toUpperCase();
}

function setAuthMode(mode) {
  authMode = mode;
  render();
}

function renderAuth() {
  const isRegister = authMode === "register";
  app.innerHTML = `
    <div class="auth-screen">
      <section class="auth-art">
        <div class="brand"><span class="brand-mark">✳</span><span>Juniper Cafe</span></div>
        <div class="auth-copy">
          <span class="eyebrow" style="color:#d6bd91">A little pause in your day</span>
          <h1 class="serif">Good food.<br>Good company.</h1>
          <p>Thoughtful coffee, comforting plates, and a table waiting just for you.</p>
        </div>
        <div class="art-caption">Made with care, served with a smile.</div>
      </section>
      <section class="auth-panel">
        <div class="auth-card">
          <span class="eyebrow">${isRegister ? "Join the table" : "Welcome back"}</span>
          <h2 class="serif">${isRegister ? "Create your account" : "Sign in"}</h2>
          <p>${isRegister ? "A few details and your next favorite is just around the corner." : "Sign in to browse the menu and order your favorites."}</p>
          <div class="auth-switch">
            <button type="button" class="${!isRegister ? "active" : ""}" data-auth-mode="login">Sign in</button>
            <button type="button" class="${isRegister ? "active" : ""}" data-auth-mode="register">Create account</button>
          </div>
          <form id="auth-form" class="auth-form">
            <div class="field"><label for="username">${isRegister ? "Choose a username" : "Username"}</label><input id="username" name="username" autocomplete="username" placeholder="Your username" required></div>
            <div class="field"><label for="password">${isRegister ? "Create a password" : "Password"}</label><input id="password" name="password" type="password" autocomplete="${isRegister ? "new-password" : "current-password"}" minlength="${isRegister ? "4" : "1"}" placeholder="${isRegister ? "At least 4 characters" : "Your password"}" required></div>
            <div class="auth-error" id="auth-error" role="alert"></div>
            <button class="button" type="submit">${isRegister ? "Create account" : "Sign in"} <span aria-hidden="true">→</span></button>
          </form>
          ${!isRegister ? `<div class="demo-box"><div>Quick demo access</div><div class="demo-logins"><button type="button" data-demo="ali">Customer · ali</button><button type="button" data-demo="sara">Customer · sara</button><button type="button" data-demo="staff">Staff · staff</button></div></div>` : ""}
        </div>
      </section>
    </div>`;
}

function navItems() {
  return activeUser.role === "Staff"
    ? [["dashboard", "Overview"], ["staffOrders", "Order queue"], ["staffMenu", "Menu & stock"]]
    : [["dashboard", "Home"], ["menu", "Explore menu"], ["orders", "My orders"]];
}

function navButton(key, label) {
  return `<button type="button" class="nav-item ${view === key ? "active" : ""}" data-view="${key}"><span class="nav-icon">${iconByView[key]}</span>${label}</button>`;
}

function renderShell(content, title) {
  const roleLabel = activeUser.role === "Staff" ? "Cafe staff" : "Customer";
  app.innerHTML = `
    <div class="app-shell">
      <aside class="sidebar">
        <div class="brand"><span class="brand-mark">✳</span><span>Juniper Cafe</span></div>
        <div class="nav-label">Workspace</div>
        <nav class="nav-list" aria-label="Main navigation">${navItems().map(([key, label]) => navButton(key, label)).join("")}</nav>
        <div class="sidebar-bottom">
          <div class="sidebar-note"><span class="eyebrow">Good to know</span><strong>Freshly made, always.</strong><p>We prepare every order with care, one cup and one plate at a time.</p></div>
          <div class="user-chip"><span class="avatar">${escapeHtml(initials(activeUser.username))}</span><span class="user-info"><strong>${escapeHtml(activeUser.username)}</strong><small>${roleLabel}</small></span><button type="button" class="logout" data-action="logout" aria-label="Log out" title="Log out">↪</button></div>
        </div>
      </aside>
      <main class="main-area">
        <header class="topbar"><div class="breadcrumb">Juniper Cafe <span aria-hidden="true"> / </span><strong>${title}</strong></div><div class="top-actions"><span class="pill"><span class="status-dot"></span> Open today</span></div></header>
        ${content}
      </main>
    </div>`;
}

function statusPill(status, urgent) {
  const styles = { Pending: "orange", Preparing: "gray", Ready: "", Completed: "gray" };
  return `<span class="pill ${styles[status] || ""}">${urgent ? "⚡ " : ""}${escapeHtml(status)}</span>`;
}

function greeting() {
  const hour = new Date().getHours();
  return hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
}

function renderDashboard() {
  if (activeUser.role === "Staff") return renderStaffDashboard();
  const myOrders = state.orders.filter((order) => order.customer === activeUser.username);
  const activeOrders = myOrders.filter((order) => order.status !== "Completed").length;
  const featured = state.menu.find((item) => item.stock > 0) || state.menu[0];
  const recentOrders = myOrders.slice().reverse().slice(0, 2);
  const content = `
    <section class="page-heading"><div><span class="eyebrow">Your neighborhood cafe</span><h1 class="serif">${greeting()}, ${escapeHtml(activeUser.username)}.</h1><p>Something lovely is always brewing.</p></div><button class="button" type="button" data-view="menu">Browse the menu <span aria-hidden="true">→</span></button></section>
    <section class="welcome-banner">
      <div class="welcome-copy"><span class="eyebrow">A little something special</span><h2 class="serif">${escapeHtml(featured.name)}<br>for your day.</h2><p>Freshly prepared and ready to make your day a little better.</p><button class="button" data-action="add-item" data-id="${featured.id}" ${featured.stock < 1 ? "disabled" : ""}>Add to order · ${money(featured.price)}</button></div>
      <div class="banner-emoji" aria-hidden="true">${featured.emoji || "🍽️"}</div>
    </section>
    <section class="stats-grid">
      <div class="stat-card"><span class="stat-icon">☕</span><span><small>On the menu</small><strong>${state.menu.filter((item) => item.stock > 0).length} favorites</strong></span></div>
      <div class="stat-card"><span class="stat-icon">◷</span><span><small>In progress</small><strong>${activeOrders} ${activeOrders === 1 ? "order" : "orders"}</strong></span></div>
      <div class="stat-card"><span class="stat-icon">♡</span><span><small>Always welcoming</small><strong>Made for you</strong></span></div>
    </section>
    <div class="section-heading"><h2>Your recent orders</h2><button class="text-button" data-view="orders">See all orders →</button></div>
    ${recentOrders.length ? `<div class="order-list">${recentOrders.map((order) => orderCard(order, false)).join("")}</div>` : `<div class="empty-state"><span class="empty-icon">🥐</span>Your first order is waiting to happen.<br><button class="text-button" data-view="menu">Explore today's menu →</button></div>`}`;
  renderShell(content, "Home");
}

function sortedMenu() {
  const items = state.menu.filter((item) => item.name.toLowerCase().includes(menuSearch.toLowerCase()));
  if (menuSort === "price") items.sort((a, b) => a.price - b.price);
  else if (menuSort === "name") items.sort((a, b) => a.name.localeCompare(b.name));
  else if (menuSort === "stock") items.sort((a, b) => b.stock - a.stock);
  else items.sort((a, b) => a.id - b.id);
  return items;
}

function menuCard(item) {
  const unavailable = item.stock < 1;
  const tags = item.id === 1 || item.id === 2 ? "Cafe favorite" : item.id === 6 ? "Sweet treat" : "";
  return `<article class="menu-card">
    <div class="food-art" style="--food-bg:${escapeHtml(item.bg || "#f1e7d8")}"><span aria-hidden="true">${item.emoji || "🍽️"}</span>${tags ? `<span class="pill food-tag">${tags}</span>` : ""}</div>
    <div class="food-card-body"><h3>${escapeHtml(item.name)}</h3><div class="food-meta"><span class="price">${money(item.price)}</span><span class="stock-note">${unavailable ? "Sold out" : `${item.stock} left`}</span></div><button class="button ${unavailable ? "secondary" : ""}" data-action="add-item" data-id="${item.id}" ${unavailable ? "disabled" : ""}>${unavailable ? "Unavailable" : "＋ Add to order"}</button></div>
  </article>`;
}

function cartMarkup() {
  const entries = Object.entries(cart).map(([id, quantity]) => ({ item: state.menu.find((item) => item.id === Number(id)), quantity })).filter((entry) => entry.item);
  const total = entries.reduce((sum, entry) => sum + entry.item.price * entry.quantity, 0);
  return `<aside class="panel panel-pad cart-panel" id="cart-panel">
    <div class="panel-title"><div><h2>Your order</h2><p>${entries.length} ${entries.length === 1 ? "item" : "items"} selected</p></div><span class="pill">${entries.reduce((sum, entry) => sum + entry.quantity, 0)}</span></div>
    ${entries.length ? `<div class="cart-items">${entries.map(({ item, quantity }) => `<div class="cart-row"><span class="cart-thumb">${item.emoji || "🍽️"}</span><span class="cart-name"><strong>${escapeHtml(item.name)}</strong><small>${money(item.price * quantity)}</small></span><span class="quantity-control"><button data-action="cart-qty" data-id="${item.id}" data-change="-1" aria-label="Remove one ${escapeHtml(item.name)}">−</button><span>${quantity}</span><button data-action="cart-qty" data-id="${item.id}" data-change="1" aria-label="Add one ${escapeHtml(item.name)}">+</button></span></div>`).join("")}</div><div class="cart-divider"></div><div class="total-row"><span>Subtotal</span><span>${money(total)}</span></div><div class="total-row"><span>Service</span><span>On us</span></div><div class="total-row grand"><span>Total</span><span>${money(total)}</span></div><button class="button checkout" data-action="checkout">Place order · ${money(total)}</button><p class="cart-footnote">Payment is handled at the counter.</p>` : `<div class="empty-state"><span class="empty-icon">🧺</span>Your basket is looking lovely and empty.</div>`}
  </aside>`;
}

let cart = {};
function renderMenu() {
  if (activeUser.role !== "Customer") {
    view = "staffMenu";
    return renderStaffMenu();
  }
  const items = sortedMenu();
  const content = `<section class="page-heading"><div><span class="eyebrow">Made fresh for you</span><h1 class="serif">The menu</h1><p>Good things, made with care. Pick a favorite.</p></div></section>
    <div class="content-grid"><section>
      <div class="menu-tools"><label class="searchbox"><span>⌕</span><input id="menu-search" type="search" value="${escapeHtml(menuSearch)}" placeholder="Search the menu..." aria-label="Search menu"></label><select id="menu-sort" aria-label="Sort menu"><option value="featured" ${menuSort === "featured" ? "selected" : ""}>Featured</option><option value="price" ${menuSort === "price" ? "selected" : ""}>Price: low to high</option><option value="name" ${menuSort === "name" ? "selected" : ""}>Name: A to Z</option><option value="stock" ${menuSort === "stock" ? "selected" : ""}>Most in stock</option></select></div>
      <div class="menu-grid" id="menu-grid">${items.length ? items.map(menuCard).join("") : `<div class="empty-state" style="grid-column:1/-1">No menu items match “${escapeHtml(menuSearch)}”.</div>`}</div>
    </section>${cartMarkup()}</div>`;
  renderShell(content, "Explore menu");
}

function orderCard(order, showHistory) {
  const stage = statusSteps.indexOf(order.status);
  const lines = order.lines.map((line) => `${line.quantity} × ${escapeHtml(line.name)}`).join(" · ");
  return `<article class="panel order-card">
    <div class="order-top"><div><h3>Order #${order.id}</h3><div class="order-sub">${escapeHtml(order.customer)} · ${new Date(order.createdAt).toLocaleString([], { dateStyle: "medium", timeStyle: "short" })}</div></div>${statusPill(order.status, order.urgent)}</div>
    <div class="order-lines">${lines}</div>
    <div class="order-footer"><span class="order-total">${money(order.total)}</span>${activeUser.role === "Staff" && order.status === "Pending" ? `<button class="button small secondary" data-action="urgent" data-id="${order.id}">${order.urgent ? "⚡ Urgent" : "Make urgent"}</button>` : ""}</div>
    ${showHistory ? `<div class="timeline">${statusSteps.map((status, index) => `<div class="timeline-step ${index <= stage ? "done" : ""}">${status}</div>`).join("")}</div><div class="history-list">${order.history.slice().reverse().map((entry) => `<span>${escapeHtml(entry.status)} · ${new Date(entry.at).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}</span>`).join("")}</div>` : ""}
  </article>`;
}

function renderOrders() {
  const orders = state.orders.filter((order) => order.customer === activeUser.username).slice().reverse();
  const content = `<section class="page-heading"><div><span class="eyebrow">Every good thing, accounted for</span><h1 class="serif">Your orders</h1><p>Follow your order from our kitchen to your table.</p></div><button class="button secondary" data-view="menu">＋ Order something</button></section>
    ${orders.length ? `<div class="order-list">${orders.map((order) => orderCard(order, true)).join("")}</div>` : `<div class="panel panel-pad"><div class="empty-state"><span class="empty-icon">📋</span>No orders just yet.<br><button class="text-button" data-view="menu">Let's change that →</button></div></div>`}`;
  renderShell(content, "My orders");
}

function renderStaffDashboard() {
  const pending = state.orders.filter((order) => order.status === "Pending");
  const preparing = state.orders.filter((order) => order.status === "Preparing");
  const ready = state.orders.filter((order) => order.status === "Ready");
  const completed = state.orders.filter((order) => order.status === "Completed").slice(-5).reverse();
  const content = `<section class="page-heading"><div><span class="eyebrow">Cafe operations</span><h1 class="serif">Good day, ${escapeHtml(activeUser.username)}.</h1><p>Here's what's happening at the cafe right now.</p></div><button class="button" data-view="staffOrders">Manage orders →</button></section>
    <section class="stats-grid">
      <div class="stat-card"><span class="stat-icon">◷</span><span><small>Awaiting a start</small><strong>${pending.length} orders</strong></span></div>
      <div class="stat-card"><span class="stat-icon">♨</span><span><small>In the kitchen</small><strong>${preparing.length} orders</strong></span></div>
      <div class="stat-card"><span class="stat-icon">✓</span><span><small>Ready to collect</small><strong>${ready.length} orders</strong></span></div>
    </section>
    <div class="section-heading"><h2>Order queue</h2><button class="text-button" data-view="staffOrders">Open full queue →</button></div>
    ${renderQueueColumns(pending, preparing, ready)}
    <div class="section-heading"><h2>Recently completed</h2><span class="muted" style="font-size:11px">Last 5 orders</span></div>
    ${completed.length ? `<section class="panel panel-pad recent-list">${completed.map((order) => `<div class="recent-row"><span><strong>Order #${order.id}</strong> · ${escapeHtml(order.customer)}</span><span>${money(order.total)}</span></div>`).join("")}</section>` : `<div class="empty-state">Completed orders will show up here.</div>`}`;
  renderShell(content, "Overview");
}

function queueOrderCard(order, action) {
  return `<div class="queue-order"><strong>Order #${order.id} ${order.urgent ? "⚡" : ""}</strong><small>${escapeHtml(order.customer)} · ${money(order.total)}</small><button class="button small secondary" data-action="${action}" data-id="${order.id}">${action === "start-order" ? "Start preparing" : action === "mark-ready" ? "Mark ready" : "Complete order"}</button>${action === "start-order" ? `<button class="button small ghost" data-action="urgent" data-id="${order.id}">${order.urgent ? "Urgent" : "Make urgent"}</button>` : ""}</div>`;
}

function renderQueueColumns(pending, preparing, ready) {
  const urgentFirst = pending.slice().sort((a, b) => Number(b.urgent) - Number(a.urgent) || a.id - b.id);
  const prepOrder = preparing.slice().sort((a, b) => a.preparingAt - b.preparingAt);
  return `<div class="staff-queues">
    <section class="panel queue-column"><div class="queue-heading"><h3>Pending</h3><span class="queue-count">${pending.length}</span></div>${urgentFirst.length ? urgentFirst.map((order) => queueOrderCard(order, "start-order")).join("") : `<div class="empty-state">No orders waiting.</div>`}<div style="display:flex;gap:6px;margin-top:8px">${pending.length ? `<button class="button small ghost" data-action="start-order" data-direction="oldest">Start oldest</button><button class="button small ghost" data-action="start-order" data-direction="newest">Start newest</button>` : ""}</div></section>
    <section class="panel queue-column"><div class="queue-heading"><h3>Preparing</h3><span class="queue-count">${preparing.length}</span></div>${prepOrder.length ? prepOrder.map((order) => queueOrderCard(order, "mark-ready")).join("") : `<div class="empty-state">Kitchen is clear.</div>`}</section>
    <section class="panel queue-column"><div class="queue-heading"><h3>Ready</h3><span class="queue-count">${ready.length}</span></div>${ready.length ? ready.map((order) => queueOrderCard(order, "complete-order")).join("") : `<div class="empty-state">Nothing ready yet.</div>`}</section>
  </div>`;
}

function renderStaffOrders() {
  const pending = state.orders.filter((order) => order.status === "Pending");
  const preparing = state.orders.filter((order) => order.status === "Preparing");
  const ready = state.orders.filter((order) => order.status === "Ready");
  const content = `<section class="page-heading"><div><span class="eyebrow">Kitchen & counter</span><h1 class="serif">Order queue</h1><p>Move each order forward as it makes its way to the table.</p></div><button class="button secondary" data-view="staffMenu">Manage menu & stock</button></section>
    ${renderQueueColumns(pending, preparing, ready)}
    <div class="section-heading"><h2>All orders</h2><span class="muted" style="font-size:11px">${state.orders.length} total</span></div>
    ${state.orders.length ? `<div class="order-list">${state.orders.slice().reverse().map((order) => orderCard(order, true)).join("")}</div>` : `<div class="empty-state">New customer orders will appear here.</div>`}`;
  renderShell(content, "Order queue");
}

function renderStaffMenu() {
  const rows = state.menu.map((item) => `<tr><td><strong>${escapeHtml(item.name)}</strong><div class="muted" style="font-size:9px">#${item.id}</div></td><td>${money(item.price)}</td><td><form data-form="stock" data-id="${item.id}" style="display:flex;align-items:center;gap:5px"><input class="stock-input" name="stock" type="number" min="0" value="${item.stock}" aria-label="Stock for ${escapeHtml(item.name)}"><button class="button small secondary" type="submit">Save</button></form></td><td><button class="button small danger" data-action="remove-item" data-id="${item.id}" aria-label="Remove ${escapeHtml(item.name)}">Remove</button></td></tr>`).join("");
  const content = `<section class="page-heading"><div><span class="eyebrow">Keep the shelves happy</span><h1 class="serif">Menu & stock</h1><p>Add a new favorite or update what's available today.</p></div></section>
    <form class="panel staff-menu-form" data-form="add-menu">
      <div class="field"><label for="new-name">Item name</label><input id="new-name" name="name" placeholder="e.g. Cinnamon roll" required></div>
      <div class="field"><label for="new-price">Price (PKR)</label><input id="new-price" name="price" type="number" min="1" placeholder="250" required></div>
      <div class="field"><label for="new-stock">Starting stock</label><input id="new-stock" name="stock" type="number" min="0" placeholder="10" required></div>
      <button class="button" type="submit">＋ Add item</button>
    </form>
    <section class="panel panel-pad"><div class="panel-title"><div><h2>Current menu</h2><p>${state.menu.length} items · ${state.menu.filter((item) => item.stock > 0).length} available</p></div></div><div class="table-wrap"><table class="menu-table"><thead><tr><th>Item</th><th>Price</th><th>Stock</th><th></th></tr></thead><tbody>${rows || `<tr><td colspan="4">No menu items yet.</td></tr>`}</tbody></table></div></section>`;
  renderShell(content, "Menu & stock");
}

function render() {
  if (!activeUser) return renderAuth();
  if (activeUser.role === "Staff" && ["menu", "orders"].includes(view)) view = "staffOrders";
  if (activeUser.role === "Customer" && ["staffMenu", "staffOrders"].includes(view)) view = "dashboard";
  if (view === "menu") return renderMenu();
  if (view === "orders") return renderOrders();
  if (view === "staffOrders") return renderStaffOrders();
  if (view === "staffMenu") return renderStaffMenu();
  renderDashboard();
}

function setStatus(order, status) {
  order.status = status;
  order.history.push({ status, at: Date.now() });
}

function addToCart(id) {
  const item = state.menu.find((entry) => entry.id === id);
  const inCart = cart[id] || 0;
  if (!item || inCart >= item.stock) return showToast("There isn't enough stock for another one.");
  cart[id] = inCart + 1;
  showToast(`${item.name} added to your order.`);
  render();
}

function updateCart(id, amount) {
  const next = (cart[id] || 0) + amount;
  if (next <= 0) delete cart[id];
  else cart[id] = next;
  render();
}

function checkout() {
  const entries = Object.entries(cart).map(([id, quantity]) => ({ item: state.menu.find((item) => item.id === Number(id)), quantity }));
  if (!entries.length) return showToast("Add something to your order first.");
  if (entries.some(({ item, quantity }) => !item || item.stock < quantity)) return showToast("Stock changed. Please review your basket.");
  const lines = entries.map(({ item, quantity }) => {
    item.stock -= quantity;
    return { id: item.id, name: item.name, quantity, price: item.price };
  });
  const order = {
    id: state.nextOrderId++,
    customer: activeUser.username,
    lines,
    total: lines.reduce((sum, line) => sum + line.quantity * line.price, 0),
    status: "Pending",
    urgent: false,
    createdAt: Date.now(),
    history: [{ status: "Pending", at: Date.now() }]
  };
  state.orders.push(order);
  cart = {};
  persist();
  view = "orders";
  showToast(`Order #${order.id} is in! We'll get started soon.`);
  render();
}

function staffStart(id, direction) {
  const pending = state.orders.filter((order) => order.status === "Pending").sort((a, b) => Number(b.urgent) - Number(a.urgent) || a.id - b.id);
  const order = id ? pending.find((entry) => entry.id === id) : direction === "newest" ? pending[pending.length - 1] : pending[0];
  if (!order) return showToast("There are no pending orders.");
  order.preparingAt = Date.now();
  setStatus(order, "Preparing");
  persist();
  showToast(`Order #${order.id} is now being prepared.`);
  render();
}

function makeUrgent(id) {
  const order = state.orders.find((entry) => entry.id === id && entry.status === "Pending");
  if (!order) return showToast("That order is no longer pending.");
  order.urgent = !order.urgent;
  persist();
  showToast(order.urgent ? `Order #${id} moved to the front of the queue.` : `Order #${id} is no longer urgent.`);
  render();
}

function handleAction(button) {
  const action = button.dataset.action;
  const id = Number(button.dataset.id);
  if (action === "logout") {
    activeUser = null;
    cart = {};
    view = "dashboard";
    authMode = "login";
    render();
  } else if (action === "add-item") addToCart(id);
  else if (action === "cart-qty") updateCart(id, Number(button.dataset.change));
  else if (action === "checkout") checkout();
  else if (action === "urgent") makeUrgent(id);
  else if (action === "start-order") staffStart(id || null, button.dataset.direction);
  else if (action === "mark-ready" || action === "complete-order") {
    const order = state.orders.find((entry) => entry.id === id);
    if (!order) return;
    setStatus(order, action === "mark-ready" ? "Ready" : "Completed");
    persist();
    showToast(`Order #${id} marked ${order.status.toLowerCase()}.`);
    render();
  } else if (action === "remove-item") {
    const item = state.menu.find((entry) => entry.id === id);
    if (!item) return;
    if (state.orders.some((order) => order.lines.some((line) => line.id === id))) {
      showToast("This item is part of an order and can't be removed.");
      return;
    }
    state.menu = state.menu.filter((entry) => entry.id !== id);
    persist();
    showToast(`${item.name} removed from the menu.`);
    render();
  }
}

app.addEventListener("click", (event) => {
  const button = event.target.closest("button");
  if (!button) return;
  if (button.dataset.authMode) return setAuthMode(button.dataset.authMode);
  if (button.dataset.demo) {
    const user = state.users.find((entry) => entry.username === button.dataset.demo);
    if (user) {
      activeUser = user;
      view = "dashboard";
      render();
    }
    return;
  }
  if (button.dataset.view) {
    view = button.dataset.view;
    render();
    return;
  }
  if (button.dataset.action) handleAction(button);
});

app.addEventListener("submit", (event) => {
  const form = event.target;
  event.preventDefault();
  if (form.id === "auth-form") {
    const data = new FormData(form);
    const username = String(data.get("username") || "").trim();
    const password = String(data.get("password") || "");
    const errorEl = document.getElementById("auth-error");
    if (authMode === "register") {
      if (!username || password.length < 4) {
        errorEl.textContent = "Enter a username and a password with at least 4 characters.";
        return;
      }
      if (state.users.some((user) => user.username.toLowerCase() === username.toLowerCase())) {
        errorEl.textContent = "That username is already taken.";
        return;
      }
      const user = { username, password, role: "Customer" };
      state.users.push(user);
      persist();
      activeUser = user;
    } else {
      const user = state.users.find((entry) => entry.username === username && entry.password === password);
      if (!user) {
        errorEl.textContent = "That username and password don't match.";
        return;
      }
      activeUser = user;
    }
    view = "dashboard";
    render();
  } else if (form.dataset.form === "stock") {
    const item = state.menu.find((entry) => entry.id === Number(form.dataset.id));
    const nextStock = Number(new FormData(form).get("stock"));
    if (!item || !Number.isInteger(nextStock) || nextStock < 0) return showToast("Stock must be zero or more.");
    item.stock = nextStock;
    persist();
    showToast(`${item.name} stock updated.`);
    render();
  } else if (form.dataset.form === "add-menu") {
    const data = new FormData(form);
    const name = String(data.get("name") || "").trim();
    const price = Number(data.get("price"));
    const stock = Number(data.get("stock"));
    if (!name || !Number.isInteger(price) || price <= 0 || !Number.isInteger(stock) || stock < 0) return showToast("Enter a name, a price above zero, and valid stock.");
    state.menu.push({ id: state.nextItemId++, name, price, stock, emoji: "🍽️", bg: "#e9eee5", category: "Cafe favorites" });
    persist();
    showToast(`${name} added to the menu.`);
    render();
  }
});

app.addEventListener("input", (event) => {
  if (event.target.id === "menu-search") {
    menuSearch = event.target.value;
    const grid = document.getElementById("menu-grid");
    const items = sortedMenu();
    if (grid) grid.innerHTML = items.length ? items.map(menuCard).join("") : `<div class="empty-state" style="grid-column:1/-1">No menu items match “${escapeHtml(menuSearch)}”.</div>`;
  }
});

app.addEventListener("change", (event) => {
  if (event.target.id === "menu-sort") {
    menuSort = event.target.value;
    const grid = document.getElementById("menu-grid");
    const items = sortedMenu();
    if (grid) grid.innerHTML = items.length ? items.map(menuCard).join("") : `<div class="empty-state" style="grid-column:1/-1">No menu items match “${escapeHtml(menuSearch)}”.</div>`;
  }
});

render();
