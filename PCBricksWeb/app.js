/**
 * PCB Bricks Web — Padmavathi Cement Bricks
 * Full storefront, smart transport/cost calculator, customer auth & orders,
 * and admin dashboard sharing the exact same PHP/MySQL backend as the Android app.
 */
(function () {
  const API = window.PCB_API;

  const STORAGE_KEYS = {
    USER: "pcb_user_session",
    CART: "pcb_cart_items",
  };

  const state = {
    user: loadJson(STORAGE_KEYS.USER, null),
    cart: loadJson(STORAGE_KEYS.CART, []),
    products: [],
    categories: [],
    selectedCategory: "",
    searchQuery: "",
    backendOnline: null,
    mobileMenuOpen: false,
    adminTab: "overview",
    charts: [],
    calc: {
      productId: "",
      productName: "Cement Bricks",
      unitPrice: 25,
      loadingCharge: 1.5,
      transportUnder80: 70,
      transportAbove80: 120,
      quantity: 500,
      transportOption: "factory", // "factory" | "customer"
      distanceKm: 25,
      truckNumber: "",
      driverName: "",
      driverMobile: "",
    },
  };

  // ---------------- Utilities ----------------
  function loadJson(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }

  function saveJson(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch {
      // Ignore storage quota errors
    }
  }

  function esc(str) {
    return String(str ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function formatINR(num) {
    const n = Number(num) || 0;
    return "₹" + n.toLocaleString("en-IN", { maximumFractionDigits: 2 });
  }

  function refreshIcons() {
    if (window.lucide && typeof window.lucide.createIcons === "function") {
      window.lucide.createIcons();
    }
  }

  function destroyCharts() {
    state.charts.forEach((c) => {
      try { c.destroy(); } catch {}
    });
    state.charts = [];
  }

  function showToast(message, type = "info") {
    const root = document.getElementById("toast-root");
    if (!root) return;
    const colors = {
      success: "border-emerald-500/40 bg-emerald-950/85 text-emerald-100",
      error: "border-red-500/40 bg-red-950/85 text-red-100",
      info: "border-amber-400/40 bg-[#17181c]/95 text-slate-100",
    };
    const icon = type === "success" ? "check-circle-2" : type === "error" ? "alert-circle" : "info";
    const el = document.createElement("div");
    el.className = `toast-enter pointer-events-auto flex items-center gap-3 rounded-xl border px-4 py-3 text-sm shadow-2xl backdrop-blur-xl ${colors[type] || colors.info}`;
    el.innerHTML = `<i data-lucide="${icon}" class="h-4 w-4 shrink-0"></i><span class="flex-1">${esc(message)}</span>`;
    root.appendChild(el);
    refreshIcons();
    setTimeout(() => {
      el.style.transition = "opacity 0.25s ease, transform 0.25s ease";
      el.style.opacity = "0";
      el.style.transform = "translateY(8px)";
      setTimeout(() => el.remove(), 260);
    }, 3400);
  }

  function navigate(hash) {
    state.mobileMenuOpen = false;
    if (window.location.hash === hash) {
      renderRoute();
    } else {
      window.location.hash = hash;
    }
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function parseRoute() {
    const raw = (window.location.hash || "#home").replace(/^#/, "");
    const parts = raw.split("/").filter(Boolean);
    return {
      page: parts[0] || "home",
      param: parts[1] ? decodeURIComponent(parts[1]) : "",
    };
  }

  function attachCardGlow() {
    document.querySelectorAll(".product-card").forEach((card) => {
      card.addEventListener("mousemove", (e) => {
        const rect = card.getBoundingClientRect();
        card.style.setProperty("--mx", `${e.clientX - rect.left}px`);
        card.style.setProperty("--my", `${e.clientY - rect.top}px`);
      });
    });
  }

  function setupScrollReveal() {
    const els = document.querySelectorAll(".reveal");
    if (!els.length) return;
    const io = new IntersectionObserver(
      (entries) => {
        entries.forEach((entry) => {
          if (entry.isIntersecting) {
            entry.target.classList.add("is-visible");
            io.unobserve(entry.target);
          }
        });
      },
      { threshold: 0.1 }
    );
    els.forEach((el) => io.observe(el));
  }

  function animateCounters() {
    document.querySelectorAll("[data-count-to]").forEach((el) => {
      const target = Number(el.getAttribute("data-count-to")) || 0;
      const suffix = el.getAttribute("data-count-suffix") || "";
      const start = performance.now();
      const duration = 900;
      function tick(now) {
        const p = Math.min((now - start) / duration, 1);
        const eased = 1 - Math.pow(1 - p, 3);
        el.textContent = Math.round(target * eased).toLocaleString("en-IN") + suffix;
        if (p < 1) requestAnimationFrame(tick);
      }
      requestAnimationFrame(tick);
    });
  }

  // ---------------- Cart Helpers ----------------
  function cartCount() {
    return state.cart.reduce((sum, i) => sum + (Number(i.quantity) || 0), 0);
  }

  function addToCart(product, qty = 1) {
    const id = String(product.id);
    const existing = state.cart.find((item) => String(item.id) === id);
    const price = Number(product.final_price ?? product.price) || 0;
    if (existing) {
      existing.quantity += qty;
    } else {
      state.cart.push({
        id,
        name: product.name,
        price,
        image: product.image || "",
        quantity: qty,
      });
    }
    saveJson(STORAGE_KEYS.CART, state.cart);
    renderNavbar();
    showToast(`Added ${product.name} to cart`, "success");
  }

  function updateCartQty(id, delta) {
    const idx = state.cart.findIndex((i) => String(i.id) === String(id));
    if (idx === -1) return;
    state.cart[idx].quantity += delta;
    if (state.cart[idx].quantity <= 0) state.cart.splice(idx, 1);
    saveJson(STORAGE_KEYS.CART, state.cart);
    renderNavbar();
    renderCartDrawer();
  }

  function removeFromCart(id) {
    state.cart = state.cart.filter((i) => String(i.id) !== String(id));
    saveJson(STORAGE_KEYS.CART, state.cart);
    renderNavbar();
    renderCartDrawer();
  }

  function openCartDrawer() {
    const host = document.getElementById("cart-drawer");
    host.classList.remove("hidden");
    renderCartDrawer();
  }

  function closeCartDrawer() {
    document.getElementById("cart-drawer").classList.add("hidden");
  }

  function renderCartDrawer() {
    const host = document.getElementById("cart-drawer");
    const subtotal = state.cart.reduce((s, i) => s + Number(i.price) * Number(i.quantity), 0);
    host.innerHTML = `
      <div class="drawer-backdrop fixed inset-0 bg-black/70 backdrop-blur-sm" id="cart-backdrop"></div>
      <aside class="drawer-panel fixed right-0 top-0 flex h-full w-full max-w-md flex-col border-l border-white/10 bg-[#0d0e11] shadow-2xl">
        <div class="flex items-center justify-between border-b border-white/10 px-6 py-4">
          <div class="flex items-center gap-2.5">
            <i data-lucide="shopping-cart" class="h-5 w-5 text-amber-400"></i>
            <h2 class="font-display text-lg font-bold">Your Cart (${cartCount()})</h2>
          </div>
          <button id="cart-close" class="rounded-lg p-2 text-slate-400 hover:bg-white/5 hover:text-white">
            <i data-lucide="x" class="h-5 w-5"></i>
          </button>
        </div>

        <div class="flex-1 overflow-y-auto p-5 space-y-3">
          ${
            state.cart.length === 0
              ? `<div class="flex h-full flex-col items-center justify-center text-center py-12">
                   <div class="mb-4 rounded-2xl bg-amber-400/10 p-4 text-amber-400">
                     <i data-lucide="package-open" class="h-10 w-10"></i>
                   </div>
                   <p class="font-display text-lg font-semibold text-white">Your cart is empty</p>
                   <p class="mt-1 text-sm text-slate-400">Explore our cement bricks, steel, cement &amp; more.</p>
                   <button id="cart-shop-btn" class="btn-amber mt-5 rounded-xl px-5 py-2.5 text-sm">Browse Products</button>
                 </div>`
              : state.cart
                  .map((item) => {
                    const img = API.getImageUrl(item.image) || API.fallbackSvg(item.name);
                    return `
                    <div class="flex gap-3.5 rounded-xl border border-white/10 bg-white/[0.03] p-3">
                      <img src="${esc(img)}" alt="${esc(item.name)}" onerror="this.src='${API.fallbackSvg(item.name)}'" class="h-16 w-16 rounded-lg object-cover bg-zinc-900 shrink-0" />
                      <div class="flex-1 min-w-0">
                        <div class="flex items-start justify-between gap-2">
                          <h3 class="truncate text-sm font-semibold text-white">${esc(item.name)}</h3>
                          <button data-remove-id="${esc(item.id)}" class="text-slate-500 hover:text-red-400"><i data-lucide="trash-2" class="h-4 w-4"></i></button>
                        </div>
                        <p class="mt-0.5 font-mono-num text-xs text-amber-400">${formatINR(item.price)} each</p>
                        <div class="mt-2 flex items-center justify-between">
                          <div class="inline-flex items-center rounded-lg border border-white/10 bg-black/40">
                            <button data-qty-id="${esc(item.id)}" data-qty-delta="-1" class="px-2.5 py-1 text-xs hover:text-amber-400">−</button>
                            <span class="px-2 font-mono-num text-xs">${item.quantity}</span>
                            <button data-qty-id="${esc(item.id)}" data-qty-delta="1" class="px-2.5 py-1 text-xs hover:text-amber-400">+</button>
                          </div>
                          <span class="font-mono-num text-sm font-semibold text-white">${formatINR(item.price * item.quantity)}</span>
                        </div>
                      </div>
                    </div>`;
                  })
                  .join("")
          }
        </div>

        ${
          state.cart.length > 0
            ? `<div class="border-t border-white/10 bg-black/40 p-5 space-y-3">
                 <div class="flex items-center justify-between text-sm">
                   <span class="text-slate-400">Estimated Subtotal</span>
                   <span class="font-mono-num text-lg font-bold text-amber-400">${formatINR(subtotal)}</span>
                 </div>
                 <p class="text-[11px] text-slate-500">Transport &amp; loading charges can be calculated in the Smart Calculator.</p>
                 <div class="grid grid-cols-2 gap-2.5">
                   <button id="cart-calc-btn" class="btn-ghost rounded-xl px-4 py-2.5 text-sm font-semibold">Calculator</button>
                   <button id="cart-checkout-btn" class="btn-amber rounded-xl px-4 py-2.5 text-sm">Place Order</button>
                 </div>
               </div>`
            : ""
        }
      </aside>
    `;
    refreshIcons();

    document.getElementById("cart-backdrop")?.addEventListener("click", closeCartDrawer);
    document.getElementById("cart-close")?.addEventListener("click", closeCartDrawer);
    document.getElementById("cart-shop-btn")?.addEventListener("click", () => {
      closeCartDrawer();
      navigate("#products");
    });
    document.getElementById("cart-calc-btn")?.addEventListener("click", () => {
      closeCartDrawer();
      const first = state.cart[0];
      if (first) {
        state.calc.productId = first.id;
        state.calc.productName = first.name;
        state.calc.unitPrice = Number(first.price) || 25;
        state.calc.quantity = Math.max(Number(first.quantity) || 1, 1);
      }
      navigate("#calculator");
    });
    document.getElementById("cart-checkout-btn")?.addEventListener("click", async () => {
      if (!state.user) {
        closeCartDrawer();
        showToast("Please sign in to place your order.", "info");
        navigate("#login");
        return;
      }
      let okCount = 0;
      for (const item of state.cart) {
        const res = await API.createOrder(state.user.id, item.id, item.quantity);
        if (res && res.success) okCount++;
      }
      if (okCount > 0) {
        state.cart = [];
        saveJson(STORAGE_KEYS.CART, state.cart);
        renderNavbar();
        closeCartDrawer();
        showToast(`${okCount} order(s) placed successfully!`, "success");
        navigate("#orders");
      } else {
        showToast("Could not place order. Please check backend orders table.", "error");
      }
    });

    host.querySelectorAll("[data-qty-id]").forEach((btn) => {
      btn.addEventListener("click", () => {
        updateCartQty(btn.getAttribute("data-qty-id"), Number(btn.getAttribute("data-qty-delta")));
      });
    });
    host.querySelectorAll("[data-remove-id]").forEach((btn) => {
      btn.addEventListener("click", () => removeFromCart(btn.getAttribute("data-remove-id")));
    });
  }

  // ---------------- Modal Helper ----------------
  function openModal(html, onBind) {
    const root = document.getElementById("modal-root");
    root.classList.remove("hidden");
    root.innerHTML = `
      <div class="drawer-backdrop fixed inset-0 bg-black/75 backdrop-blur-sm flex items-center justify-center p-4" id="modal-backdrop">
        <div class="modal-panel relative w-full max-w-xl max-h-[90vh] overflow-y-auto rounded-2xl border border-white/15 bg-[#101114] p-6 shadow-2xl">
          ${html}
        </div>
      </div>`;
    refreshIcons();
    document.getElementById("modal-backdrop")?.addEventListener("click", (e) => {
      if (e.target.id === "modal-backdrop") closeModal();
    });
    if (onBind) onBind(root);
  }

  function closeModal() {
    const root = document.getElementById("modal-root");
    root.classList.add("hidden");
    root.innerHTML = "";
  }

  // ---------------- Shared Data Loading ----------------
  async function loadCatalog() {
    const [health, prodRes, catRes] = await Promise.all([
      API.testConnection(),
      API.getProducts(),
      API.getCategories(),
    ]);
    state.backendOnline = Boolean(health && health.success);
    if (prodRes && prodRes.success && Array.isArray(prodRes.data)) {
      state.products = prodRes.data;
    }
    if (catRes && catRes.success && Array.isArray(catRes.data)) {
      state.categories = catRes.data;
    }
  }

  // ---------------- Navbar & Footer ----------------
  function renderNavbar() {
    const el = document.getElementById("navbar");
    const { page } = parseRoute();
    const isAdmin = state.user?.role === "admin";
    const navItems = [
      { label: "Home", hash: "#home", id: "home" },
      { label: "Products", hash: "#products", id: "products" },
      { label: "Calculator", hash: "#calculator", id: "calculator" },
      { label: "About", hash: "#about", id: "about" },
      ...(isAdmin ? [{ label: "Admin", hash: "#admin", id: "admin" }] : []),
    ];

    const statusBadge =
      state.backendOnline === true
        ? `<span class="hidden lg:inline-flex items-center gap-1.5 rounded-full border border-emerald-500/30 bg-emerald-500/10 px-2.5 py-1 text-[11px] font-medium text-emerald-400">
             <span class="pulse-dot h-1.5 w-1.5 rounded-full bg-emerald-400"></span>API Live
           </span>`
        : state.backendOnline === false
          ? `<span class="hidden lg:inline-flex items-center gap-1.5 rounded-full border border-red-500/30 bg-red-500/10 px-2.5 py-1 text-[11px] font-medium text-red-400">
               <span class="h-1.5 w-1.5 rounded-full bg-red-400"></span>Offline
             </span>`
          : "";

    el.innerHTML = `
      <div class="mx-auto flex max-w-7xl items-center justify-between px-4 py-3.5 sm:px-6 lg:px-8">
        <a href="#home" class="group flex items-center gap-3">
          <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-gradient-to-br from-amber-300 to-amber-500 text-black shadow-lg shadow-amber-500/20 transition-transform duration-300 group-hover:scale-105 group-hover:rotate-3">
            <i data-lucide="boxes" class="h-5 w-5"></i>
          </div>
          <div class="leading-tight">
            <span class="font-display text-lg font-bold tracking-tight text-white">PCB <span class="text-amber-400">Bricks</span></span>
            <span class="block text-[10px] font-medium uppercase tracking-widest text-slate-400">Padmavathi Cement</span>
          </div>
        </a>

        <nav class="hidden md:flex items-center gap-1 rounded-full border border-white/10 bg-white/[0.03] p-1">
          ${navItems
            .map(
              (item) => `
              <a href="${item.hash}" class="rounded-full px-4 py-1.5 text-sm font-medium transition-all ${
                page === item.id
                  ? "bg-amber-400 text-black font-semibold shadow-sm"
                  : "text-slate-300 hover:text-white hover:bg-white/5"
              }">${item.label}</a>`
            )
            .join("")}
        </nav>

        <div class="flex items-center gap-2.5">
          ${statusBadge}
          <button id="nav-cart-btn" class="relative inline-flex h-10 w-10 items-center justify-center rounded-xl border border-white/10 bg-white/[0.04] text-slate-200 transition hover:border-amber-400/50 hover:text-amber-400" title="Cart">
            <i data-lucide="shopping-cart" class="h-4.5 w-4.5"></i>
            ${
              cartCount() > 0
                ? `<span class="absolute -right-1.5 -top-1.5 flex h-5 min-w-[20px] items-center justify-center rounded-full bg-amber-400 px-1 text-[10px] font-bold text-black">${cartCount()}</span>`
                : ""
            }
          </button>

          ${
            state.user
              ? `<div class="hidden sm:flex items-center gap-2">
                   <a href="${isAdmin ? "#admin" : "#orders"}" class="inline-flex items-center gap-2 rounded-xl border border-white/10 bg-white/[0.04] px-3 py-2 text-xs font-medium text-slate-200 hover:border-amber-400/40">
                     <span class="flex h-6 w-6 items-center justify-center rounded-full bg-amber-400/20 text-amber-400 font-bold">${esc((state.user.name || "U")[0].toUpperCase())}</span>
                     <span class="max-w-[90px] truncate">${esc(state.user.name || "User")}</span>
                   </a>
                   <button id="nav-logout-btn" class="rounded-xl border border-white/10 p-2 text-slate-400 hover:border-red-500/40 hover:text-red-400" title="Sign Out">
                     <i data-lucide="log-out" class="h-4 w-4"></i>
                   </button>
                 </div>`
              : `<a href="#login" class="btn-amber hidden sm:inline-flex items-center gap-1.5 rounded-xl px-4 py-2 text-xs">
                   <i data-lucide="log-in" class="h-3.5 w-3.5"></i> Sign In
                 </a>`
          }

          <button id="nav-mobile-btn" class="md:hidden inline-flex h-10 w-10 items-center justify-center rounded-xl border border-white/10 bg-white/[0.04] text-slate-200">
            <i data-lucide="${state.mobileMenuOpen ? "x" : "menu"}" class="h-5 w-5"></i>
          </button>
        </div>
      </div>

      ${
        state.mobileMenuOpen
          ? `<div class="md:hidden border-t border-white/10 bg-[#0b0c0f]/95 px-4 py-4 space-y-2 page-enter">
               ${navItems.map((i) => `<a href="${i.hash}" class="block rounded-xl px-4 py-2.5 text-sm font-medium ${page === i.id ? "bg-amber-400 text-black font-semibold" : "text-slate-300 hover:bg-white/5"}">${i.label}</a>`).join("")}
               <div class="pt-2 border-t border-white/10 flex gap-2">
                 ${
                   state.user
                     ? `<a href="${isAdmin ? "#admin" : "#orders"}" class="btn-ghost flex-1 rounded-xl py-2.5 text-center text-sm font-semibold">${isAdmin ? "Admin Panel" : "My Orders"}</a>
                        <button id="mobile-logout-btn" class="btn-ghost rounded-xl px-4 py-2.5 text-sm text-red-400">Logout</button>`
                     : `<a href="#login" class="btn-amber flex-1 rounded-xl py-2.5 text-center text-sm">Sign In</a>
                        <a href="#signup" class="btn-ghost flex-1 rounded-xl py-2.5 text-center text-sm font-semibold">Sign Up</a>`
                 }
               </div>
             </div>`
          : ""
      }
    `;
    refreshIcons();

    document.getElementById("nav-cart-btn")?.addEventListener("click", openCartDrawer);
    document.getElementById("nav-mobile-btn")?.addEventListener("click", () => {
      state.mobileMenuOpen = !state.mobileMenuOpen;
      renderNavbar();
    });
    const doLogout = () => {
      state.user = null;
      saveJson(STORAGE_KEYS.USER, null);
      showToast("Signed out successfully", "info");
      navigate("#home");
    };
    document.getElementById("nav-logout-btn")?.addEventListener("click", doLogout);
    document.getElementById("mobile-logout-btn")?.addEventListener("click", doLogout);
  }

  function renderFooter() {
    const el = document.getElementById("footer");
    el.innerHTML = `
      <div class="mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div class="grid gap-8 md:grid-cols-4">
          <div class="md:col-span-2">
            <div class="flex items-center gap-3">
              <div class="flex h-10 w-10 items-center justify-center rounded-xl bg-amber-400 text-black">
                <i data-lucide="boxes" class="h-5 w-5"></i>
              </div>
              <div>
                <h3 class="font-display text-lg font-bold text-white">PADMAVATHI CEMENT BRICKS</h3>
                <p class="text-xs text-amber-400">Established in VKR Puram • Serving Chittoor District</p>
              </div>
            </div>
            <p class="mt-4 max-w-md text-sm leading-relaxed text-slate-400">
              High-strength cement bricks, zig-zag pavers, manhole covers, cement rings, survey poles, sheets, steel rods, cement bags, and dependable factory transport across Chittoor district.
            </p>
          </div>
          <div>
            <h4 class="font-display text-sm font-semibold uppercase tracking-wider text-white">Quick Links</h4>
            <ul class="mt-3 space-y-2 text-sm text-slate-400">
              <li><a href="#home" class="hover:text-amber-400">Home</a></li>
              <li><a href="#products" class="hover:text-amber-400">All Products</a></li>
              <li><a href="#calculator" class="hover:text-amber-400">Transport Calculator</a></li>
              <li><a href="#orders" class="hover:text-amber-400">My Orders</a></li>
            </ul>
          </div>
          <div>
            <h4 class="font-display text-sm font-semibold uppercase tracking-wider text-white">Company &amp; Legal</h4>
            <ul class="mt-3 space-y-2 text-sm text-slate-400">
              <li><a href="#about" class="hover:text-amber-400">About Us</a></li>
              <li><a href="#privacy" class="hover:text-amber-400">Privacy Policy</a></li>
              <li><a href="#terms" class="hover:text-amber-400">Terms &amp; Conditions</a></li>
              <li><a href="#admin-login" class="hover:text-amber-400">Admin Portal</a></li>
            </ul>
          </div>
        </div>
        <div class="mt-10 flex flex-col items-center justify-between gap-3 border-t border-white/10 pt-6 text-xs text-slate-500 sm:flex-row">
          <p>© ${new Date().getFullYear()} Padmavathi Cement Bricks (PCB Bricks). All rights reserved.</p>
          <p class="font-mono-num">Connected to shared backend: <span class="text-slate-400">${esc(API.BASE_URL)}</span></p>
        </div>
      </div>
    `;
  }

  // ---------------- Product Card Component ----------------
  function productCardHtml(p, index = 0) {
    const img = API.getImageUrl(p.image) || API.fallbackSvg(p.name);
    const price = Number(p.price) || 0;
    const discount = Number(p.discount) || 0;
    const finalPrice = discount > 0 ? price - (price * discount) / 100 : price;
    const stagger = `stagger-${(index % 4) + 1}`;

    return `
      <article class="product-card glass-card reveal ${stagger} group flex flex-col rounded-2xl">
        <a href="#product/${encodeURIComponent(p.id)}" class="product-img-wrap relative block aspect-[4/3] overflow-hidden bg-zinc-900/90">
          <img src="${esc(img)}" alt="${esc(p.name)}" loading="lazy" onerror="this.src='${API.fallbackSvg(p.name)}'" class="h-full w-full object-cover" />
          <div class="absolute inset-0 bg-gradient-to-t from-black/70 via-transparent to-transparent"></div>
          ${
            discount > 0
              ? `<span class="absolute left-3 top-3 rounded-full bg-emerald-500 px-2.5 py-1 text-[11px] font-bold text-black shadow-lg">${discount}% OFF</span>`
              : ""
          }
          ${
            Number(p.stock) > 0
              ? `<span class="absolute right-3 top-3 rounded-full border border-white/15 bg-black/60 px-2.5 py-1 text-[10px] font-medium text-slate-200 backdrop-blur">In Stock</span>`
              : ""
          }
        </a>
        <div class="relative z-10 flex flex-1 flex-col p-4">
          <a href="#product/${encodeURIComponent(p.id)}" class="font-display text-base font-bold text-white transition group-hover:text-amber-400 line-clamp-1">${esc(p.name)}</a>
          <p class="mt-1 line-clamp-2 text-xs text-slate-400">${esc(p.description || "High-quality construction material from Padmavathi Cement Bricks.")}</p>
          <div class="mt-auto pt-4 flex items-center justify-between gap-2">
            <div>
              <span class="font-mono-num text-lg font-bold text-white">${formatINR(finalPrice)}</span>
              ${discount > 0 ? `<span class="ml-1.5 font-mono-num text-xs text-slate-500 line-through">${formatINR(price)}</span>` : ""}
            </div>
            <button data-quick-add="${esc(p.id)}" class="btn-amber inline-flex items-center gap-1 rounded-lg px-3 py-1.5 text-xs">
              <i data-lucide="plus" class="h-3.5 w-3.5"></i> Add
            </button>
          </div>
        </div>
      </article>
    `;
  }

  function bindQuickAdd(container) {
    container.querySelectorAll("[data-quick-add]").forEach((btn) => {
      btn.addEventListener("click", (e) => {
        e.preventDefault();
        e.stopPropagation();
        const id = btn.getAttribute("data-quick-add");
        const prod = state.products.find((p) => String(p.id) === String(id));
        if (prod) addToCart(prod, 1);
      });
    });
  }

  // ---------------- Views ----------------
  function renderHomeView(app) {
    const featured = state.products.slice(0, 8);
    const marqueeItems = [
      "Cement Bricks",
      "Zig-Zag Paver Bricks",
      "Manhole Covers",
      "Cement Rings",
      "Survey Poles",
      "Cement Sheets",
      "TMT Steel Rods",
      "Portland Cement Bags",
      "1.5 & 2 Units Transport",
    ];

    app.innerHTML = `
      <div class="page-enter">
        <!-- Hero -->
        <section class="relative mx-auto max-w-7xl px-4 pb-16 pt-12 sm:px-6 lg:px-8 lg:pt-20">
          <div class="grid items-center gap-12 lg:grid-cols-12">
            <div class="lg:col-span-7">
              <div class="inline-flex items-center gap-2 rounded-full border border-amber-400/30 bg-amber-400/10 px-3.5 py-1.5 text-xs font-semibold text-amber-300">
                <i data-lucide="map-pin" class="h-3.5 w-3.5"></i>
                VKR Puram • Serving Chittoor District
              </div>
              <h1 class="font-display mt-6 text-4xl font-bold leading-[1.08] tracking-tight text-white sm:text-5xl lg:text-6xl">
                Built for Strength.<br />
                <span class="text-gradient-amber">Padmavathi Cement Bricks.</span>
              </h1>
              <p class="mt-5 max-w-xl text-base leading-relaxed text-slate-300 sm:text-lg">
                Your trusted source for high-durability cement bricks, zig-zag pavers, steel rods, cement bags, concrete rings, and direct factory delivery — synced live with the PCB Bricks mobile app.
              </p>
              <div class="mt-8 flex flex-wrap gap-3.5">
                <a href="#products" class="btn-amber inline-flex items-center gap-2 rounded-xl px-6 py-3.5 text-sm">
                  <i data-lucide="compass" class="h-4 w-4"></i> Explore Products
                </a>
                <a href="#calculator" class="btn-ghost inline-flex items-center gap-2 rounded-xl px-6 py-3.5 text-sm font-semibold">
                  <i data-lucide="calculator" class="h-4 w-4"></i> Cost &amp; Transport Calculator
                </a>
              </div>

              <!-- Stats -->
              <div class="mt-10 grid max-w-lg grid-cols-3 gap-4 border-t border-white/10 pt-6">
                <div>
                  <div class="font-display text-2xl font-bold text-amber-400 sm:text-3xl" data-count-to="${Math.max(state.products.length, 10)}" data-count-suffix="+">0</div>
                  <div class="mt-0.5 text-xs text-slate-400">Products Live</div>
                </div>
                <div>
                  <div class="font-display text-2xl font-bold text-white sm:text-3xl" data-count-to="80" data-count-suffix="km">0</div>
                  <div class="mt-0.5 text-xs text-slate-400">Standard Zone</div>
                </div>
                <div>
                  <div class="font-display text-2xl font-bold text-emerald-400 sm:text-3xl" data-count-to="100" data-count-suffix="%">0</div>
                  <div class="mt-0.5 text-xs text-slate-400">Quality Tested</div>
                </div>
              </div>
            </div>

            <!-- Hero Visual Card Stack -->
            <div class="relative lg:col-span-5">
              <div class="float-slow glass-card relative overflow-hidden rounded-3xl p-4">
                <div class="aspect-[4/3] overflow-hidden rounded-2xl bg-zinc-900">
                  <img
                    src="${esc(state.products[0] ? API.getImageUrl(state.products[0].image) : API.getImageUrl("cementbricks.jpg"))}"
                    onerror="this.src='${API.fallbackSvg("PCB Bricks")}'"
                    alt="Padmavathi Cement Bricks"
                    class="h-full w-full object-cover"
                  />
                </div>
                <div class="mt-4 flex items-center justify-between px-1">
                  <div>
                    <p class="text-[11px] font-semibold uppercase tracking-wider text-amber-400">Featured Supply</p>
                    <p class="font-display text-lg font-bold text-white">${esc(state.products[0]?.name || "High-Strength Cement Bricks")}</p>
                  </div>
                  <a href="#products" class="rounded-xl bg-amber-400/15 p-2.5 text-amber-400 transition hover:bg-amber-400 hover:text-black">
                    <i data-lucide="arrow-up-right" class="h-5 w-5"></i>
                  </a>
                </div>
              </div>

              <div class="float-delay glass-card absolute -bottom-5 -left-4 hidden rounded-2xl px-4 py-3 sm:flex items-center gap-3">
                <div class="rounded-xl bg-emerald-500/15 p-2 text-emerald-400">
                  <i data-lucide="truck" class="h-5 w-5"></i>
                </div>
                <div>
                  <p class="text-xs font-bold text-white">Direct Factory Transport</p>
                  <p class="text-[11px] text-slate-400">1.5 &amp; 2 Units Available</p>
                </div>
              </div>
            </div>
          </div>
        </section>

        <!-- Marquee -->
        <section class="overflow-hidden border-y border-white/10 bg-white/[0.02] py-4">
          <div class="marquee-track flex items-center gap-8 text-sm font-semibold uppercase tracking-widest text-slate-400">
            ${[...marqueeItems, ...marqueeItems]
              .map(
                (label) => `<span class="inline-flex items-center gap-3 whitespace-nowrap"><span class="h-1.5 w-1.5 rounded-full bg-amber-400"></span>${label}</span>`
              )
              .join("")}
          </div>
        </section>

        <!-- Categories -->
        ${
          state.categories.length
            ? `<section class="mx-auto max-w-7xl px-4 pt-16 sm:px-6 lg:px-8">
                 <div class="flex items-end justify-between gap-4">
                   <div>
                     <p class="text-xs font-semibold uppercase tracking-widest text-amber-400">Categories</p>
                     <h2 class="font-display mt-1 text-2xl font-bold text-white sm:text-3xl">Shop by Material</h2>
                   </div>
                   <a href="#products" class="text-sm font-medium text-amber-400 hover:underline">View all →</a>
                 </div>
                 <div class="mt-6 flex flex-wrap gap-3">
                   ${state.categories
                     .map(
                       (c) => `
                       <button data-cat-jump="${esc(c.id)}" class="glass-card rounded-full px-5 py-2.5 text-sm font-medium text-slate-200 hover:text-amber-400">
                         ${esc(c.name)}
                       </button>`
                     )
                     .join("")}
                 </div>
               </section>`
            : ""
        }

        <!-- Featured Products -->
        <section class="mx-auto max-w-7xl px-4 py-16 sm:px-6 lg:px-8">
          <div class="flex items-end justify-between gap-4">
            <div>
              <p class="text-xs font-semibold uppercase tracking-widest text-amber-400">Live Catalog</p>
              <h2 class="font-display mt-1 text-2xl font-bold text-white sm:text-3xl">Featured Materials</h2>
            </div>
            <a href="#products" class="btn-ghost rounded-xl px-4 py-2 text-xs font-semibold">See All (${state.products.length})</a>
          </div>

          <div class="mt-8 grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
            ${
              featured.length
                ? featured.map((p, i) => productCardHtml(p, i)).join("")
                : `<div class="col-span-full glass-card rounded-2xl p-10 text-center">
                     <i data-lucide="wifi-off" class="mx-auto h-10 w-10 text-amber-400"></i>
                     <h3 class="mt-3 font-display text-lg font-bold text-white">Waiting for Backend Connection</h3>
                     <p class="mt-1 text-sm text-slate-400">Make sure XAMPP Apache &amp; MySQL are running at <code class="text-amber-300">${esc(API.BASE_URL)}</code>.</p>
                   </div>`
            }
          </div>
        </section>

        <!-- Why Choose Us -->
        <section class="mx-auto max-w-7xl px-4 pb-20 sm:px-6 lg:px-8">
          <div class="grid gap-5 md:grid-cols-3">
            ${[
              {
                icon: "shield-check",
                title: "High Compressive Strength",
                text: "Precision moulded & compacted cement bricks designed for durable residential and commercial builds.",
              },
              {
                icon: "truck",
                title: "Transparent Delivery Pricing",
                text: "Instant distance-based factory transport calculation (≤ 80km & > 80km) or customer-arranged pickup with loading charges.",
              },
              {
                icon: "smartphone",
                title: "Synced With Mobile App",
                text: "Same live database, accounts, products, categories, and orders across both the Android app and PCBricksWeb.",
              },
            ]
              .map(
                (f, i) => `
                <div class="glass-card reveal stagger-${i + 1} rounded-2xl p-6">
                  <div class="inline-flex rounded-xl bg-amber-400/10 p-3 text-amber-400">
                    <i data-lucide="${f.icon}" class="h-6 w-6"></i>
                  </div>
                  <h3 class="font-display mt-4 text-lg font-bold text-white">${f.title}</h3>
                  <p class="mt-2 text-sm leading-relaxed text-slate-400">${f.text}</p>
                </div>`
              )
              .join("")}
          </div>
        </section>
      </div>
    `;

    bindQuickAdd(app);
    app.querySelectorAll("[data-cat-jump]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.selectedCategory = btn.getAttribute("data-cat-jump");
        navigate("#products");
      });
    });
    animateCounters();
    attachCardGlow();
    setupScrollReveal();
  }

  function renderProductsView(app) {
    const filtered = state.products.filter((p) => {
      const catOk = !state.selectedCategory || String(p.category_id) === String(state.selectedCategory);
      const q = state.searchQuery.trim().toLowerCase();
      const qOk =
        !q ||
        String(p.name || "").toLowerCase().includes(q) ||
        String(p.description || "").toLowerCase().includes(q);
      return catOk && qOk;
    });

    app.innerHTML = `
      <section class="page-enter mx-auto max-w-7xl px-4 py-12 sm:px-6 lg:px-8">
        <div class="flex flex-col justify-between gap-4 md:flex-row md:items-end">
          <div>
            <p class="text-xs font-semibold uppercase tracking-widest text-amber-400">Catalog</p>
            <h1 class="font-display mt-1 text-3xl font-bold text-white">All Construction Materials</h1>
          </div>
          <div class="relative w-full md:w-80">
            <i data-lucide="search" class="pointer-events-none absolute left-3.5 top-1/2 h-4 w-4 -translate-y-1/2 text-slate-500"></i>
            <input id="prod-search" type="text" value="${esc(state.searchQuery)}" placeholder="Search bricks, cement, steel..." class="pcb-input pl-10" />
          </div>
        </div>

        <div class="mt-6 flex flex-wrap gap-2">
          <button data-filter-cat="" class="rounded-full px-4 py-1.5 text-xs font-semibold transition ${
            !state.selectedCategory ? "bg-amber-400 text-black" : "border border-white/10 bg-white/[0.04] text-slate-300 hover:border-amber-400/40"
          }">All (${state.products.length})</button>
          ${state.categories
            .map(
              (c) => `
              <button data-filter-cat="${esc(c.id)}" class="rounded-full px-4 py-1.5 text-xs font-semibold transition ${
                String(state.selectedCategory) === String(c.id)
                  ? "bg-amber-400 text-black"
                  : "border border-white/10 bg-white/[0.04] text-slate-300 hover:border-amber-400/40"
              }">${esc(c.name)}</button>`
            )
            .join("")}
        </div>

        <div class="mt-8 grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
          ${
            filtered.length
              ? filtered.map((p, i) => productCardHtml(p, i)).join("")
              : `<div class="col-span-full glass-card rounded-2xl p-12 text-center">
                   <i data-lucide="search-x" class="mx-auto h-10 w-10 text-slate-500"></i>
                   <p class="mt-3 font-display text-lg font-semibold text-white">No products match your filter</p>
                   <button id="clear-filters" class="btn-ghost mt-4 rounded-xl px-4 py-2 text-xs font-semibold">Clear Filters</button>
                 </div>`
          }
        </div>
      </section>
    `;

    bindQuickAdd(app);
    document.getElementById("prod-search")?.addEventListener("input", (e) => {
      state.searchQuery = e.target.value;
      renderProductsView(app);
      const input = document.getElementById("prod-search");
      if (input) {
        input.focus();
        input.setSelectionRange(input.value.length, input.value.length);
      }
    });
    app.querySelectorAll("[data-filter-cat]").forEach((btn) => {
      btn.addEventListener("click", () => {
        state.selectedCategory = btn.getAttribute("data-filter-cat");
        renderProductsView(app);
      });
    });
    document.getElementById("clear-filters")?.addEventListener("click", () => {
      state.selectedCategory = "";
      state.searchQuery = "";
      renderProductsView(app);
    });
    attachCardGlow();
    setupScrollReveal();
    refreshIcons();
  }

  async function renderProductDetailView(app, productId) {
    app.innerHTML = `
      <div class="mx-auto max-w-6xl px-4 py-12 sm:px-6 lg:px-8">
        <div class="grid gap-8 md:grid-cols-2">
          <div class="skeleton aspect-[4/3] rounded-3xl"></div>
          <div class="space-y-4">
            <div class="skeleton h-8 w-2/3 rounded-xl"></div>
            <div class="skeleton h-6 w-1/3 rounded-xl"></div>
            <div class="skeleton h-28 w-full rounded-xl"></div>
          </div>
        </div>
      </div>`;

    const res = await API.getProductDetails(productId);
    if (!res || !res.success || !res.data) {
      app.innerHTML = `
        <div class="mx-auto max-w-2xl px-4 py-20 text-center">
          <i data-lucide="alert-triangle" class="mx-auto h-12 w-12 text-amber-400"></i>
          <h2 class="font-display mt-4 text-2xl font-bold text-white">Product Not Found</h2>
          <p class="mt-2 text-sm text-slate-400">${esc(res?.message || "Unable to load product details.")}</p>
          <a href="#products" class="btn-amber mt-6 inline-flex rounded-xl px-5 py-2.5 text-sm">Back to Products</a>
        </div>`;
      refreshIcons();
      return;
    }

    const p = res.data;
    const img = API.getImageUrl(p.image) || API.fallbackSvg(p.name);
    const discount = Number(p.discount) || 0;
    const finalPrice = Number(p.final_price ?? p.price) || 0;

    app.innerHTML = `
      <section class="page-enter mx-auto max-w-6xl px-4 py-12 sm:px-6 lg:px-8">
        <a href="#products" class="inline-flex items-center gap-1.5 text-sm text-slate-400 hover:text-amber-400">
          <i data-lucide="arrow-left" class="h-4 w-4"></i> Back to Products
        </a>

        <div class="mt-6 grid gap-10 lg:grid-cols-12">
          <div class="lg:col-span-6">
            <div class="glass-card overflow-hidden rounded-3xl p-3">
              <div class="aspect-[4/3] overflow-hidden rounded-2xl bg-zinc-900">
                <img src="${esc(img)}" alt="${esc(p.name)}" onerror="this.src='${API.fallbackSvg(p.name)}'" class="h-full w-full object-cover" />
              </div>
            </div>
          </div>

          <div class="lg:col-span-6 flex flex-col">
            <div class="flex flex-wrap items-center gap-2">
              <span class="rounded-full bg-amber-400/15 px-3 py-1 text-xs font-semibold text-amber-400">PCB Bricks Verified</span>
              ${discount > 0 ? `<span class="rounded-full bg-emerald-500/20 px-3 py-1 text-xs font-semibold text-emerald-400">${discount}% OFF</span>` : ""}
              <span class="rounded-full border border-white/10 px-3 py-1 text-xs text-slate-300">Stock: ${esc(p.stock)}</span>
            </div>

            <h1 class="font-display mt-4 text-3xl font-bold text-white sm:text-4xl">${esc(p.name)}</h1>

            <div class="mt-4 flex items-baseline gap-3">
              <span class="font-mono-num text-3xl font-bold text-amber-400">${formatINR(finalPrice)}</span>
              ${discount > 0 ? `<span class="font-mono-num text-lg text-slate-500 line-through">${formatINR(p.price)}</span>` : ""}
            </div>

            <p class="mt-5 text-sm leading-relaxed text-slate-300">${esc(p.description || "Premium quality construction material manufactured to high durability standards by Padmavathi Cement Bricks.")}</p>

            ${
              p.districts
                ? `<div class="mt-5 rounded-2xl border border-white/10 bg-white/[0.03] p-4">
                     <div class="flex items-center gap-2 text-xs font-semibold uppercase tracking-wider text-amber-400">
                       <i data-lucide="map-pin" class="h-4 w-4"></i> Delivery Available In
                     </div>
                     <p class="mt-1.5 text-sm text-slate-200">${esc(p.districts)}</p>
                   </div>`
                : ""
            }

            <div class="mt-5 grid grid-cols-3 gap-3 text-center">
              <div class="rounded-xl border border-white/10 bg-white/[0.02] p-3">
                <p class="text-[10px] uppercase tracking-wider text-slate-400">Loading</p>
                <p class="mt-1 font-mono-num text-sm font-bold text-white">${formatINR(p.loading_charge ?? 1.5)}/unit</p>
              </div>
              <div class="rounded-xl border border-white/10 bg-white/[0.02] p-3">
                <p class="text-[10px] uppercase tracking-wider text-slate-400">≤ 80 KM</p>
                <p class="mt-1 font-mono-num text-sm font-bold text-white">${formatINR(p.transport_under_80 ?? 70)}/km</p>
              </div>
              <div class="rounded-xl border border-white/10 bg-white/[0.02] p-3">
                <p class="text-[10px] uppercase tracking-wider text-slate-400">&gt; 80 KM</p>
                <p class="mt-1 font-mono-num text-sm font-bold text-white">${formatINR(p.transport_above_80 ?? 120)}/km</p>
              </div>
            </div>

            <div class="mt-8 grid grid-cols-1 gap-3 sm:grid-cols-2">
              <button id="detail-add-cart" class="btn-ghost inline-flex items-center justify-center gap-2 rounded-xl px-6 py-3.5 text-sm font-bold">
                <i data-lucide="shopping-cart" class="h-4 w-4"></i> Add to Cart
              </button>
              <button id="detail-buy-now" class="btn-amber inline-flex items-center justify-center gap-2 rounded-xl px-6 py-3.5 text-sm">
                <i data-lucide="calculator" class="h-4 w-4"></i> Buy Now &amp; Calculate
              </button>
            </div>
          </div>
        </div>
      </section>
    `;
    refreshIcons();

    document.getElementById("detail-add-cart")?.addEventListener("click", () => addToCart(p, 1));
    document.getElementById("detail-buy-now")?.addEventListener("click", () => {
      state.calc = {
        ...state.calc,
        productId: String(p.id),
        productName: p.name,
        unitPrice: finalPrice,
        loadingCharge: Number(p.loading_charge ?? 1.5),
        transportUnder80: Number(p.transport_under_80 ?? 70),
        transportAbove80: Number(p.transport_above_80 ?? 120),
      };
      navigate("#calculator");
    });
  }

  function renderCalculatorView(app) {
    if (!state.calc.productId && state.products.length > 0) {
      const p = state.products[0];
      const discount = Number(p.discount) || 0;
      const finalPrice = discount > 0 ? Number(p.price) - (Number(p.price) * discount) / 100 : Number(p.price);
      state.calc.productId = String(p.id);
      state.calc.productName = p.name;
      state.calc.unitPrice = finalPrice || 25;
      state.calc.loadingCharge = Number(p.loading_charge ?? 1.5);
      state.calc.transportUnder80 = Number(p.transport_under_80 ?? 70);
      state.calc.transportAbove80 = Number(p.transport_above_80 ?? 120);
    }

    const c = state.calc;
    const qty = Math.max(Number(c.quantity) || 0, 0);
    const dist = Math.max(Number(c.distanceKm) || 0, 0);
    const productCost = qty * (Number(c.unitPrice) || 0);
    const loadingTotal = c.transportOption === "customer" ? Math.round(qty * (Number(c.loadingCharge) || 1.5)) : 0;
    const transportTotal =
      c.transportOption === "factory"
        ? dist <= 80
          ? dist * (Number(c.transportUnder80) || 70)
          : dist * (Number(c.transportAbove80) || 120)
        : 0;
    const grandTotal = productCost + loadingTotal + transportTotal;

    app.innerHTML = `
      <section class="page-enter mx-auto max-w-6xl px-4 py-12 sm:px-6 lg:px-8">
        <div>
          <p class="text-xs font-semibold uppercase tracking-widest text-amber-400">Smart Estimator</p>
          <h1 class="font-display mt-1 text-3xl font-bold text-white">Order &amp; Transport Calculator</h1>
          <p class="mt-1 text-sm text-slate-400">Matches the PCB Bricks app formula: factory transport (≤ 80km / &gt; 80km) or own vehicle with loading charges.</p>
        </div>

        <div class="mt-8 grid gap-8 lg:grid-cols-12">
          <div class="lg:col-span-7 glass-card rounded-3xl p-6 space-y-5">
            <div>
              <label class="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-slate-400">Select Material</label>
              <select id="calc-product" class="pcb-input">
                ${
                  state.products.length
                    ? state.products
                        .map(
                          (p) =>
                            `<option value="${esc(p.id)}" ${String(c.productId) === String(p.id) ? "selected" : ""}>${esc(p.name)} — ${formatINR(p.price)}</option>`
                        )
                        .join("")
                    : `<option value="">${esc(c.productName)} — ${formatINR(c.unitPrice)}</option>`
                }
              </select>
            </div>

            <div class="grid gap-4 sm:grid-cols-2">
              <div>
                <label class="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-slate-400">Quantity (Bricks / Units)</label>
                <input id="calc-qty" type="number" min="1" value="${esc(qty)}" class="pcb-input font-mono-num" />
              </div>
              <div>
                <label class="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-slate-400">Unit Price (₹)</label>
                <input id="calc-price" type="number" step="0.5" min="0" value="${esc(c.unitPrice)}" class="pcb-input font-mono-num" />
              </div>
            </div>

            <div>
              <label class="mb-2 block text-xs font-semibold uppercase tracking-wider text-slate-400">Transport Option</label>
              <div class="grid grid-cols-2 gap-3">
                <button id="opt-factory" class="rounded-2xl border p-4 text-left transition ${
                  c.transportOption === "factory"
                    ? "border-amber-400 bg-amber-400/10 text-white"
                    : "border-white/10 bg-white/[0.02] text-slate-400 hover:border-white/25"
                }">
                  <i data-lucide="truck" class="h-5 w-5 text-amber-400"></i>
                  <p class="mt-2 font-display text-sm font-bold">Factory Transport</p>
                  <p class="text-[11px] text-slate-400">≤80km: ₹${c.transportUnder80}/km • &gt;80km: ₹${c.transportAbove80}/km</p>
                </button>
                <button id="opt-customer" class="rounded-2xl border p-4 text-left transition ${
                  c.transportOption === "customer"
                    ? "border-amber-400 bg-amber-400/10 text-white"
                    : "border-white/10 bg-white/[0.02] text-slate-400 hover:border-white/25"
                }">
                  <i data-lucide="warehouse" class="h-5 w-5 text-amber-400"></i>
                  <p class="mt-2 font-display text-sm font-bold">Own Vehicle Pickup</p>
                  <p class="text-[11px] text-slate-400">Loading charge: ₹${c.loadingCharge} / unit</p>
                </button>
              </div>
            </div>

            ${
              c.transportOption === "factory"
                ? `<div>
                     <div class="flex items-center justify-between mb-1.5">
                       <label class="text-xs font-semibold uppercase tracking-wider text-slate-400">Distance from VKR Puram (KM)</label>
                       <span class="font-mono-num text-sm font-bold text-amber-400">${dist} km</span>
                     </div>
                     <input id="calc-distance" type="number" min="0" value="${esc(dist)}" class="pcb-input font-mono-num" />
                     <p class="mt-1.5 text-xs text-slate-400">${dist <= 80 ? "Standard zone rate applied (≤ 80 km)." : "Long-distance zone rate applied (> 80 km)."}</p>
                   </div>`
                : `<div class="grid gap-4 sm:grid-cols-3">
                     <div>
                       <label class="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-slate-400">Truck Number</label>
                       <input id="calc-truck" type="text" value="${esc(c.truckNumber)}" placeholder="AP03 XX 1234" class="pcb-input" />
                     </div>
                     <div>
                       <label class="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-slate-400">Driver Name</label>
                       <input id="calc-driver" type="text" value="${esc(c.driverName)}" placeholder="Full name" class="pcb-input" />
                     </div>
                     <div>
                       <label class="mb-1.5 block text-xs font-semibold uppercase tracking-wider text-slate-400">Driver Mobile</label>
                       <input id="calc-mobile" type="tel" value="${esc(c.driverMobile)}" placeholder="10-digit number" class="pcb-input" />
                     </div>
                   </div>`
            }
          </div>

          <div class="lg:col-span-5">
            <div class="glass-card sticky top-24 rounded-3xl p-6">
              <h2 class="font-display text-lg font-bold text-white">Price Breakdown</h2>
              <div class="mt-5 space-y-3 border-b border-white/10 pb-5 text-sm">
                <div class="flex justify-between">
                  <span class="text-slate-400">Material (${qty} × ${formatINR(c.unitPrice)})</span>
                  <span class="font-mono-num font-semibold text-white">${formatINR(productCost)}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-slate-400">Loading Charge</span>
                  <span class="font-mono-num font-semibold text-white">${formatINR(loadingTotal)}</span>
                </div>
                <div class="flex justify-between">
                  <span class="text-slate-400">Transport Charge</span>
                  <span class="font-mono-num font-semibold text-white">${formatINR(transportTotal)}</span>
                </div>
              </div>
              <div class="mt-5 flex items-baseline justify-between">
                <span class="font-display text-base font-semibold text-slate-200">Estimated Total</span>
                <span class="font-mono-num text-3xl font-bold text-amber-400">${formatINR(grandTotal)}</span>
              </div>
              <button id="calc-place-order" class="btn-amber mt-6 w-full rounded-xl py-3.5 text-sm">
                Place Order Now
              </button>
              <p class="mt-3 text-center text-[11px] text-slate-500">Final delivery quote will be confirmed by the PCB Bricks admin team.</p>
            </div>
          </div>
        </div>
      </section>
    `;
    refreshIcons();

    document.getElementById("calc-product")?.addEventListener("change", (e) => {
      const prod = state.products.find((p) => String(p.id) === String(e.target.value));
      if (prod) {
        const d = Number(prod.discount) || 0;
        state.calc.productId = String(prod.id);
        state.calc.productName = prod.name;
        state.calc.unitPrice = d > 0 ? Number(prod.price) - (Number(prod.price) * d) / 100 : Number(prod.price);
        state.calc.loadingCharge = Number(prod.loading_charge ?? 1.5);
        state.calc.transportUnder80 = Number(prod.transport_under_80 ?? 70);
        state.calc.transportAbove80 = Number(prod.transport_above_80 ?? 120);
        renderCalculatorView(app);
      }
    });
    document.getElementById("calc-qty")?.addEventListener("input", (e) => {
      state.calc.quantity = e.target.value;
      renderCalculatorView(app);
      document.getElementById("calc-qty")?.focus();
    });
    document.getElementById("calc-price")?.addEventListener("input", (e) => {
      state.calc.unitPrice = Number(e.target.value) || 0;
      renderCalculatorView(app);
      document.getElementById("calc-price")?.focus();
    });
    document.getElementById("calc-distance")?.addEventListener("input", (e) => {
      state.calc.distanceKm = e.target.value;
      renderCalculatorView(app);
      document.getElementById("calc-distance")?.focus();
    });
    document.getElementById("opt-factory")?.addEventListener("click", () => {
      state.calc.transportOption = "factory";
      renderCalculatorView(app);
    });
    document.getElementById("opt-customer")?.addEventListener("click", () => {
      state.calc.transportOption = "customer";
      renderCalculatorView(app);
    });
    document.getElementById("calc-truck")?.addEventListener("input", (e) => (state.calc.truckNumber = e.target.value));
    document.getElementById("calc-driver")?.addEventListener("input", (e) => (state.calc.driverName = e.target.value));
    document.getElementById("calc-mobile")?.addEventListener("input", (e) => (state.calc.driverMobile = e.target.value));
    document.getElementById("calc-place-order")?.addEventListener("click", async () => {
      if (!state.user) {
        showToast("Please sign in to place an order.", "info");
        navigate("#login");
        return;
      }
      if (!state.calc.productId) {
        showToast("Please select a product first.", "error");
        return;
      }
      const res = await API.createOrder(state.user.id, state.calc.productId, qty);
      if (res && res.success) {
        showToast("Order placed successfully!", "success");
        navigate("#orders");
      } else {
        showToast(res?.message || "Order placement failed.", "error");
      }
    });
  }

  function renderAuthView(app, mode = "login") {
    const isSignup = mode === "signup";
    const isAdmin = mode === "admin-login";
    const title = isAdmin ? "Admin Login" : isSignup ? "Create Account" : "Customer Login";
    const subtitle = isAdmin
      ? "Manage products, stock & orders on the shared backend."
      : isSignup
        ? "Join Padmavathi Cement Bricks today."
        : "Welcome back! Sign in with your PCB Bricks account.";

    app.innerHTML = `
      <section class="page-enter mx-auto flex min-h-[72vh] max-w-md items-center px-4 py-12">
        <div class="glass-card w-full rounded-3xl p-8">
          <div class="mx-auto flex h-14 w-14 items-center justify-center rounded-2xl bg-gradient-to-br from-amber-300 to-amber-500 text-black shadow-lg shadow-amber-500/30">
            <i data-lucide="${isAdmin ? "shield" : isSignup ? "user-plus" : "user"}" class="h-7 w-7"></i>
          </div>
          <h1 class="font-display mt-5 text-center text-2xl font-bold text-white">${title}</h1>
          <p class="mt-1.5 text-center text-sm text-slate-400">${subtitle}</p>

          <form id="auth-form" class="mt-7 space-y-4">
            ${
              isSignup
                ? `<div>
                     <label class="mb-1.5 block text-xs font-semibold text-slate-300">Full Name</label>
                     <input id="auth-name" type="text" required placeholder="Enter your name" class="pcb-input" />
                   </div>`
                : ""
            }
            <div>
              <label class="mb-1.5 block text-xs font-semibold text-slate-300">Email Address</label>
              <input id="auth-email" type="email" required placeholder="you@gmail.com" class="pcb-input" />
            </div>
            <div>
              <label class="mb-1.5 block text-xs font-semibold text-slate-300">Password</label>
              <input id="auth-pass" type="password" required placeholder="••••••••" class="pcb-input" />
            </div>
            <button id="auth-submit" type="submit" class="btn-amber mt-2 w-full rounded-xl py-3 text-sm">
              ${isAdmin ? "Sign In as Admin" : isSignup ? "Sign Up" : "Sign In"}
            </button>
          </form>

          <div class="mt-6 flex flex-col items-center gap-2 text-xs text-slate-400">
            ${
              isAdmin
                ? `<a href="#login" class="hover:text-amber-400">← Back to Customer Login</a>`
                : isSignup
                  ? `<span>Already have an account? <a href="#login" class="font-semibold text-amber-400 hover:underline">Sign In</a></span>`
                  : `<span>New here? <a href="#signup" class="font-semibold text-amber-400 hover:underline">Create an account</a></span>
                     <a href="#admin-login" class="mt-1 text-slate-500 hover:text-amber-400">Go to Admin Login →</a>`
            }
          </div>
        </div>
      </section>
    `;
    refreshIcons();

    document.getElementById("auth-form")?.addEventListener("submit", async (e) => {
      e.preventDefault();
      const btn = document.getElementById("auth-submit");
      const email = document.getElementById("auth-email").value.trim();
      const pass = document.getElementById("auth-pass").value;
      btn.disabled = true;
      btn.textContent = "Please wait...";

      let res;
      if (isAdmin) {
        res = await API.adminLogin(email, pass);
      } else if (isSignup) {
        const name = document.getElementById("auth-name").value.trim();
        res = await API.register(name, email, pass);
      } else {
        res = await API.login(email, pass);
      }

      btn.disabled = false;
      btn.textContent = isAdmin ? "Sign In as Admin" : isSignup ? "Sign Up" : "Sign In";

      if (res && res.success) {
        if (isSignup) {
          showToast(res.message || "Account created! Please sign in.", "success");
          navigate("#login");
        } else {
          state.user = res.data || { id: "", name: email, email, role: isAdmin ? "admin" : "customer" };
          saveJson(STORAGE_KEYS.USER, state.user);
          showToast(`Welcome, ${state.user.name}!`, "success");
          navigate(isAdmin ? "#admin" : "#home");
        }
      } else {
        showToast(res?.message || "Authentication failed.", "error");
      }
    });
  }

  async function renderOrdersView(app) {
    if (!state.user) {
      app.innerHTML = `
        <section class="page-enter mx-auto max-w-lg px-4 py-20 text-center">
          <div class="glass-card rounded-3xl p-10">
            <i data-lucide="lock" class="mx-auto h-10 w-10 text-amber-400"></i>
            <h1 class="font-display mt-4 text-2xl font-bold text-white">Sign In Required</h1>
            <p class="mt-2 text-sm text-slate-400">Sign in to view your PCB Bricks order history.</p>
            <a href="#login" class="btn-amber mt-6 inline-flex rounded-xl px-6 py-2.5 text-sm">Sign In</a>
          </div>
        </section>`;
      refreshIcons();
      return;
    }

    app.innerHTML = `<div class="mx-auto max-w-5xl px-4 py-12"><div class="skeleton h-40 rounded-2xl"></div></div>`;
    const res = await API.getOrders(state.user.id);
    const orders = res && res.success && Array.isArray(res.data) ? res.data : [];

    app.innerHTML = `
      <section class="page-enter mx-auto max-w-5xl px-4 py-12 sm:px-6 lg:px-8">
        <div class="flex items-end justify-between">
          <div>
            <p class="text-xs font-semibold uppercase tracking-widest text-amber-400">Account</p>
            <h1 class="font-display mt-1 text-3xl font-bold text-white">My Orders</h1>
          </div>
          <a href="#calculator" class="btn-amber rounded-xl px-4 py-2 text-xs">New Order</a>
        </div>

        <div class="mt-8 space-y-4">
          ${
            orders.length
              ? orders
                  .map(
                    (o) => `
                    <div class="glass-card flex flex-col gap-4 rounded-2xl p-5 sm:flex-row sm:items-center sm:justify-between">
                      <div class="flex items-center gap-4">
                        <img src="${esc(API.getImageUrl(o.product_image) || API.fallbackSvg(o.product_name || "Order"))}" onerror="this.src='${API.fallbackSvg("Order")}'" class="h-16 w-16 rounded-xl object-cover bg-zinc-900" />
                        <div>
                          <p class="font-display text-base font-bold text-white">${esc(o.product_name || "Order #" + o.id)}</p>
                          <p class="text-xs text-slate-400">Qty: <span class="font-mono-num text-slate-200">${esc(o.quantity)}</span> • Order ID: #${esc(o.id)}</p>
                        </div>
                      </div>
                      <span class="inline-flex w-fit items-center rounded-full border border-amber-400/30 bg-amber-400/10 px-3 py-1 text-xs font-semibold uppercase text-amber-300">${esc(o.status || "pending")}</span>
                    </div>`
                  )
                  .join("")
              : `<div class="glass-card rounded-3xl p-12 text-center">
                   <i data-lucide="package" class="mx-auto h-10 w-10 text-slate-500"></i>
                   <p class="mt-3 font-display text-lg font-bold text-white">No orders yet</p>
                   <p class="mt-1 text-sm text-slate-400">Use our catalog or calculator to place your first order.</p>
                   <a href="#products" class="btn-amber mt-5 inline-flex rounded-xl px-5 py-2.5 text-sm">Browse Products</a>
                 </div>`
          }
        </div>
      </section>
    `;
    refreshIcons();
  }

  // ---------------- Admin Dashboard ----------------
  async function renderAdminView(app) {
    if (!state.user || state.user.role !== "admin") {
      navigate("#admin-login");
      return;
    }

    const totalStock = state.products.reduce((s, p) => s + (Number(p.stock) || 0), 0);

    app.innerHTML = `
      <section class="page-enter mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
        <div class="flex flex-col justify-between gap-4 sm:flex-row sm:items-end">
          <div>
            <p class="text-xs font-semibold uppercase tracking-widest text-amber-400">Control Center</p>
            <h1 class="font-display mt-1 text-3xl font-bold text-white">Admin Dashboard</h1>
          </div>
          <div class="flex gap-2.5">
            <button id="admin-refresh-btn" class="btn-ghost inline-flex items-center gap-1.5 rounded-xl px-4 py-2 text-xs font-semibold">
              <i data-lucide="refresh-cw" class="h-3.5 w-3.5"></i> Sync
            </button>
            <button id="admin-add-btn" class="btn-amber inline-flex items-center gap-1.5 rounded-xl px-4 py-2 text-xs">
              <i data-lucide="plus" class="h-3.5 w-3.5"></i> Add Product
            </button>
          </div>
        </div>

        <!-- KPI Cards -->
        <div class="mt-8 grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
          <div class="glass-card rounded-2xl p-5">
            <p class="text-xs text-slate-400">Total Products</p>
            <p class="font-mono-num mt-2 text-3xl font-bold text-white">${state.products.length}</p>
          </div>
          <div class="glass-card rounded-2xl p-5">
            <p class="text-xs text-slate-400">Active Categories</p>
            <p class="font-mono-num mt-2 text-3xl font-bold text-amber-400">${state.categories.length}</p>
          </div>
          <div class="glass-card rounded-2xl p-5">
            <p class="text-xs text-slate-400">Total Units in Stock</p>
            <p class="font-mono-num mt-2 text-3xl font-bold text-emerald-400">${totalStock.toLocaleString("en-IN")}</p>
          </div>
          <div class="glass-card rounded-2xl p-5">
            <p class="text-xs text-slate-400">Shared Backend</p>
            <p class="mt-2 flex items-center gap-2 font-display text-lg font-bold ${state.backendOnline ? "text-emerald-400" : "text-red-400"}">
              <span class="h-2.5 w-2.5 rounded-full ${state.backendOnline ? "bg-emerald-400" : "bg-red-400"}"></span>
              ${state.backendOnline ? "Connected" : "Offline"}
            </p>
          </div>
        </div>

        <!-- Charts -->
        <div class="mt-8 grid gap-6 lg:grid-cols-3">
          <div class="glass-card rounded-2xl p-5 lg:col-span-2">
            <h2 class="font-display text-base font-bold text-white">Stock by Product</h2>
            <div class="mt-4 h-64"><canvas id="chart-stock"></canvas></div>
          </div>
          <div class="glass-card rounded-2xl p-5">
            <h2 class="font-display text-base font-bold text-white">Trending Mix</h2>
            <div class="mt-4 h-64"><canvas id="chart-trending"></canvas></div>
          </div>
        </div>

        <!-- Products Table -->
        <div class="glass-card mt-8 overflow-hidden rounded-2xl">
          <div class="flex items-center justify-between border-b border-white/10 px-6 py-4">
            <h2 class="font-display text-base font-bold text-white">Manage Products (${state.products.length})</h2>
            <span class="text-xs text-slate-400">Synced live with Android app</span>
          </div>
          <div class="overflow-x-auto">
            <table class="w-full text-left text-sm">
              <thead class="bg-white/[0.03] text-xs uppercase tracking-wider text-slate-400">
                <tr>
                  <th class="px-6 py-3">Product</th>
                  <th class="px-4 py-3">Price</th>
                  <th class="px-4 py-3">Discount</th>
                  <th class="px-4 py-3">Stock</th>
                  <th class="px-6 py-3 text-right">Actions</th>
                </tr>
              </thead>
              <tbody class="divide-y divide-white/5">
                ${state.products
                  .map(
                    (p) => `
                    <tr class="hover:bg-white/[0.02]">
                      <td class="px-6 py-3.5">
                        <div class="flex items-center gap-3">
                          <img src="${esc(API.getImageUrl(p.image) || API.fallbackSvg(p.name))}" onerror="this.src='${API.fallbackSvg(p.name)}'" class="h-10 w-10 rounded-lg object-cover bg-zinc-900" />
                          <div>
                            <p class="font-semibold text-white">${esc(p.name)}</p>
                            <p class="text-[11px] text-slate-500">ID #${esc(p.id)}</p>
                          </div>
                        </div>
                      </td>
                      <td class="px-4 py-3.5 font-mono-num text-white">${formatINR(p.price)}</td>
                      <td class="px-4 py-3.5 font-mono-num text-emerald-400">${esc(p.discount || 0)}%</td>
                      <td class="px-4 py-3.5 font-mono-num text-slate-200">${esc(p.stock ?? 0)}</td>
                      <td class="px-6 py-3.5 text-right">
                        <div class="inline-flex gap-2">
                          <button data-edit-prod="${esc(p.id)}" class="rounded-lg border border-white/10 px-2.5 py-1.5 text-xs text-slate-200 hover:border-amber-400 hover:text-amber-400">Edit</button>
                          <button data-del-prod="${esc(p.id)}" data-del-name="${esc(p.name)}" class="rounded-lg border border-red-500/20 px-2.5 py-1.5 text-xs text-red-400 hover:bg-red-500/15">Delete</button>
                        </div>
                      </td>
                    </tr>`
                  )
                  .join("")}
              </tbody>
            </table>
          </div>
        </div>
      </section>
    `;
    refreshIcons();

    // Render Chart.js analytics
    if (window.Chart) {
      const top = state.products.slice(0, 8);
      const stockCtx = document.getElementById("chart-stock");
      if (stockCtx) {
        state.charts.push(
          new window.Chart(stockCtx, {
            type: "bar",
            data: {
              labels: top.map((p) => p.name.slice(0, 14)),
              datasets: [
                {
                  label: "Stock Qty",
                  data: top.map((p) => Number(p.stock) || 0),
                  backgroundColor: "rgba(255, 193, 7, 0.78)",
                  borderRadius: 8,
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: { legend: { display: false } },
              scales: {
                x: { ticks: { color: "#9ca3af" }, grid: { display: false } },
                y: { ticks: { color: "#9ca3af" }, grid: { color: "rgba(255,255,255,0.06)" } },
              },
            },
          })
        );
      }

      const trendCtx = document.getElementById("chart-trending");
      if (trendCtx) {
        state.charts.push(
          new window.Chart(trendCtx, {
            type: "doughnut",
            data: {
              labels: ["Bricks", "Cement", "Steel", "Others"],
              datasets: [
                {
                  data: [45, 25, 20, 10],
                  backgroundColor: ["#ffc107", "#f97316", "#22c55e", "#6366f1"],
                  borderWidth: 0,
                },
              ],
            },
            options: {
              responsive: true,
              maintainAspectRatio: false,
              plugins: {
                legend: { position: "bottom", labels: { color: "#cbd5e1", boxWidth: 12 } },
              },
            },
          })
        );
      }
    }

    document.getElementById("admin-refresh-btn")?.addEventListener("click", async () => {
      await loadCatalog();
      renderAdminView(app);
      showToast("Catalog synced from backend", "success");
    });

    document.getElementById("admin-add-btn")?.addEventListener("click", () => openProductModal(null, app));

    app.querySelectorAll("[data-edit-prod]").forEach((btn) => {
      btn.addEventListener("click", async () => {
        const id = btn.getAttribute("data-edit-prod");
        const detail = await API.getProductDetails(id);
        const prod = detail && detail.success && detail.data ? detail.data : state.products.find((p) => String(p.id) === String(id));
        openProductModal(prod, app);
      });
    });

    app.querySelectorAll("[data-del-prod]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const id = btn.getAttribute("data-del-prod");
        const name = btn.getAttribute("data-del-name");
        openModal(
          `<h3 class="font-display text-lg font-bold text-white">Delete Product?</h3>
           <p class="mt-2 text-sm text-slate-400">Are you sure you want to delete <strong class="text-white">${esc(name)}</strong> from the shared database?</p>
           <div class="mt-6 flex justify-end gap-2.5">
             <button id="m-cancel" class="btn-ghost rounded-xl px-4 py-2 text-xs font-semibold">Cancel</button>
             <button id="m-confirm" class="rounded-xl bg-red-500 px-4 py-2 text-xs font-bold text-white hover:bg-red-400">Delete</button>
           </div>`,
          () => {
            document.getElementById("m-cancel")?.addEventListener("click", closeModal);
            document.getElementById("m-confirm")?.addEventListener("click", async () => {
              const res = await API.deleteProduct(id);
              closeModal();
              if (res && res.success) {
                showToast("Product deleted", "success");
                await loadCatalog();
                renderAdminView(app);
              } else {
                showToast(res?.message || "Delete failed", "error");
              }
            });
          }
        );
      });
    });
  }

  function openProductModal(product, app) {
    const isEdit = Boolean(product && product.id);
    openModal(
      `<div class="flex items-center justify-between">
         <h3 class="font-display text-xl font-bold text-white">${isEdit ? "Edit Product" : "Add New Product"}</h3>
         <button id="m-close" class="rounded-lg p-1.5 text-slate-400 hover:bg-white/5 hover:text-white"><i data-lucide="x" class="h-5 w-5"></i></button>
       </div>
       <form id="prod-form" class="mt-5 space-y-4">
         <div>
           <label class="mb-1 block text-xs font-semibold text-slate-400">Product Name</label>
           <input name="name" required value="${esc(product?.name || "")}" class="pcb-input" />
         </div>
         <div class="grid gap-3 sm:grid-cols-3">
           <div>
             <label class="mb-1 block text-xs font-semibold text-slate-400">Price (₹)</label>
             <input name="price" type="number" step="0.01" required value="${esc(product?.price ?? "")}" class="pcb-input font-mono-num" />
           </div>
           <div>
             <label class="mb-1 block text-xs font-semibold text-slate-400">Discount (%)</label>
             <input name="discount" type="number" step="0.01" value="${esc(product?.discount ?? 0)}" class="pcb-input font-mono-num" />
           </div>
           <div>
             <label class="mb-1 block text-xs font-semibold text-slate-400">Stock Qty</label>
             <input name="stock" type="number" value="${esc(product?.stock ?? 0)}" class="pcb-input font-mono-num" />
           </div>
         </div>
         <div class="grid gap-3 sm:grid-cols-2">
           <div>
             <label class="mb-1 block text-xs font-semibold text-slate-400">Category</label>
             <select name="category_id" class="pcb-input">
               ${
                 state.categories.length
                   ? state.categories
                       .map(
                         (c) =>
                           `<option value="${esc(c.id)}" ${String(product?.category_id) === String(c.id) ? "selected" : ""}>${esc(c.name)}</option>`
                       )
                       .join("")
                   : `<option value="1">General</option>`
               }
             </select>
           </div>
           <div>
             <label class="mb-1 block text-xs font-semibold text-slate-400">Image (optional)</label>
             <input name="image" type="file" accept="image/*" class="pcb-input text-xs file:mr-3 file:rounded-lg file:border-0 file:bg-amber-400 file:px-3 file:py-1 file:text-xs file:font-bold file:text-black" />
           </div>
         </div>
         <div>
           <label class="mb-1 block text-xs font-semibold text-slate-400">Delivery Districts</label>
           <input name="districts" value="${esc(product?.districts || "")}" placeholder="Chittoor, Tirupati, VKR Puram..." class="pcb-input" />
         </div>
         <div class="grid gap-3 sm:grid-cols-3">
           <div>
             <label class="mb-1 block text-xs font-semibold text-slate-400">Loading ₹/unit</label>
             <input name="loading_charge" type="number" step="0.1" value="${esc(product?.loading_charge ?? 1.5)}" class="pcb-input font-mono-num" />
           </div>
           <div>
             <label class="mb-1 block text-xs font-semibold text-slate-400">≤80km ₹/km</label>
             <input name="transport_under_80" type="number" step="1" value="${esc(product?.transport_under_80 ?? 70)}" class="pcb-input font-mono-num" />
           </div>
           <div>
             <label class="mb-1 block text-xs font-semibold text-slate-400">&gt;80km ₹/km</label>
             <input name="transport_above_80" type="number" step="1" value="${esc(product?.transport_above_80 ?? 120)}" class="pcb-input font-mono-num" />
           </div>
         </div>
         <div>
           <label class="mb-1 block text-xs font-semibold text-slate-400">Description</label>
           <textarea name="description" rows="3" class="pcb-input">${esc(product?.description || "")}</textarea>
         </div>
         <div class="flex justify-end gap-2.5 pt-2">
           <button type="button" id="m-cancel" class="btn-ghost rounded-xl px-4 py-2 text-xs font-semibold">Cancel</button>
           <button type="submit" class="btn-amber rounded-xl px-5 py-2 text-xs">${isEdit ? "Save Changes" : "Create Product"}</button>
         </div>
       </form>`,
      () => {
        document.getElementById("m-close")?.addEventListener("click", closeModal);
        document.getElementById("m-cancel")?.addEventListener("click", closeModal);
        document.getElementById("prod-form")?.addEventListener("submit", async (e) => {
          e.preventDefault();
          const fd = new FormData(e.target);
          if (isEdit) fd.append("id", product.id);
          const fileInput = e.target.querySelector('input[type="file"]');
          if (!fileInput || !fileInput.files || fileInput.files.length === 0) {
            fd.delete("image");
          }
          const res = isEdit ? await API.updateProduct(fd) : await API.addProduct(fd);
          if (res && res.success) {
            closeModal();
            showToast(res.message || "Saved successfully!", "success");
            await loadCatalog();
            renderAdminView(app);
          } else {
            showToast(res?.message || "Failed to save product", "error");
          }
        });
      }
    );
  }

  // ---------------- Static Info Pages (from App Reference) ----------------
  function renderAboutView(app) {
    app.innerHTML = `
      <section class="page-enter mx-auto max-w-4xl px-4 py-14 sm:px-6 lg:px-8">
        <div class="text-center">
          <div class="mx-auto inline-flex rounded-2xl bg-amber-400/15 p-4 text-amber-400">
            <i data-lucide="building-2" class="h-10 w-10"></i>
          </div>
          <h1 class="font-display mt-5 text-3xl font-bold text-white sm:text-4xl">PADMAVATHI CEMENT BRICKS</h1>
          <p class="mt-2 text-sm font-medium text-amber-400">VKR Puram • Chittoor District</p>
        </div>

        <div class="mt-10 grid gap-5 md:grid-cols-2">
          <div class="glass-card rounded-2xl p-6">
            <h2 class="font-display text-lg font-bold text-amber-400">Our Mission</h2>
            <p class="mt-3 text-sm leading-relaxed text-slate-300">
              Providing high-quality cement bricks and construction materials to help build strong and durable homes for our community. We pride ourselves on the strength and durability of our products.
            </p>
          </div>
          <div class="glass-card rounded-2xl p-6">
            <h2 class="font-display text-lg font-bold text-amber-400">Our History</h2>
            <p class="mt-3 text-sm leading-relaxed text-slate-300">
              Established in VKR Puram, we have been serving the Chittoor district for years, delivering excellence in every brick. Our journey started with a simple goal: to provide the most reliable building materials in the region.
            </p>
          </div>
        </div>
      </section>
    `;
    refreshIcons();
  }

  function renderLegalView(app, type) {
    const isPrivacy = type === "privacy";
    const sections = isPrivacy
      ? [
          ["1. Information We Collect", "We only ask for personal information when we truly need it to provide a service to you (like your email address for account management)."],
          ["2. Data Storage", "We only retain collected information for as long as necessary to provide you with your requested service."],
          ["3. Security", "What data we store, we protect within commercially acceptable means to prevent loss and theft, as well as unauthorized access."],
        ]
      : [
          ["1. Usage License", "Permission is granted to use our website and app for personal, non-commercial viewing of products and placing orders."],
          ["2. Disclaimer", "The materials in our platform are provided on an 'as is' basis. We make no warranties, expressed or implied."],
          ["3. Order Accuracy", "While we strive for accuracy, order details and delivery calculations are subject to verification by our admin team."],
        ];

    app.innerHTML = `
      <section class="page-enter mx-auto max-w-3xl px-4 py-14 sm:px-6 lg:px-8">
        <h1 class="font-display text-3xl font-bold text-amber-400">${isPrivacy ? "Privacy Policy" : "Terms & Conditions"}</h1>
        <p class="mt-4 text-sm leading-relaxed text-slate-300">
          ${
            isPrivacy
              ? "Your privacy is important to us. It is Padmavathi Cement Bricks' policy to respect your privacy regarding any information we may collect from you through our app and website."
              : "By using the Padmavathi Cement Bricks website and app, you agree to comply with and be bound by the following terms and conditions of use."
          }
        </p>
        <div class="mt-8 space-y-4">
          ${sections
            .map(
              ([title, body]) => `
              <div class="glass-card rounded-2xl p-5">
                <h2 class="font-display text-base font-bold text-amber-400">${title}</h2>
                <p class="mt-2 text-sm leading-relaxed text-slate-300">${body}</p>
              </div>`
            )
            .join("")}
        </div>
      </section>
    `;
    refreshIcons();
  }

  // ---------------- Router ----------------
  function renderRoute() {
    destroyCharts();
    renderNavbar();
    const app = document.getElementById("app");
    const { page, param } = parseRoute();

    switch (page) {
      case "products":
      case "categories":
        renderProductsView(app);
        break;
      case "product":
        renderProductDetailView(app, param);
        break;
      case "calculator":
      case "buy":
        renderCalculatorView(app);
        break;
      case "login":
        renderAuthView(app, "login");
        break;
      case "signup":
        renderAuthView(app, "signup");
        break;
      case "admin-login":
        renderAuthView(app, "admin-login");
        break;
      case "admin":
        renderAdminView(app);
        break;
      case "orders":
        renderOrdersView(app);
        break;
      case "about":
        renderAboutView(app);
        break;
      case "privacy":
        renderLegalView(app, "privacy");
        break;
      case "terms":
        renderLegalView(app, "terms");
        break;
      case "home":
      default:
        renderHomeView(app);
        break;
    }
  }

  // ---------------- Boot ----------------
  async function init() {
    renderNavbar();
    renderFooter();
    renderRoute();
    await loadCatalog();
    renderNavbar();
    renderRoute();

    window.addEventListener("hashchange", renderRoute);
  }

  init();
})();
