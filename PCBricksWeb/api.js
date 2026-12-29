/**
 * PCB Bricks Web — Shared Backend API Client
 * Connects to the exact same PHP + MySQL backend (C:\xampp\htdocs\Bricks\)
 * as the PCBbricks Android app.
 */
(function (window) {
  // Automatically match current host (localhost, LAN IP, or Dev Tunnel)
  const origin = window.location.protocol.startsWith("http")
    ? window.location.origin
    : "http://localhost";

  const BASE_URL = `${origin}/Bricks/`;
  const IMAGE_BASE = `${BASE_URL}images/`;

  async function request(path, options = {}) {
    const url = `${BASE_URL}${path}`;
    try {
      const response = await fetch(url, {
        ...options,
        headers: {
          ...(options.body instanceof FormData
            ? {}
            : options.body
              ? { "Content-Type": "application/json" }
              : {}),
          ...(options.headers || {}),
        },
      });

      const text = await response.text();
      let json = null;
      try {
        json = text ? JSON.parse(text) : null;
      } catch {
        throw new Error(`Invalid server response (${response.status})`);
      }

      if (!response.ok && json && json.message) {
        return json;
      }
      if (!response.ok) {
        throw new Error(`Server Error: ${response.status} ${response.statusText}`);
      }
      return json;
    } catch (err) {
      return {
        success: false,
        networkError: true,
        message: err?.message || "Unable to connect to backend server",
      };
    }
  }

  function getImageUrl(imageName) {
    if (!imageName || imageName === "null") return "";
    const trimmed = String(imageName).trim();
    if (!trimmed) return "";
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
      return trimmed;
    }
    return `${IMAGE_BASE}${trimmed.replace(/^\/+/, "")}`;
  }

  function fallbackSvg(label = "PCB") {
    const safe = String(label).slice(0, 18).replace(/[&<>"']/g, "");
    const svg = `<svg xmlns="http://www.w3.org/2000/svg" width="600" height="450" viewBox="0 0 600 450">
      <defs>
        <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0%" stop-color="#1b1c20"/>
          <stop offset="100%" stop-color="#0d0e11"/>
        </linearGradient>
      </defs>
      <rect width="600" height="450" fill="url(#g)"/>
      <rect x="200" y="140" width="200" height="120" rx="16" fill="none" stroke="#ffc107" stroke-opacity="0.4" stroke-width="3"/>
      <path d="M220 200 H380 M300 140 V260" stroke="#ffc107" stroke-opacity="0.2" stroke-width="2"/>
      <text x="300" y="305" text-anchor="middle" fill="#ffc107" font-family="Inter, sans-serif" font-size="22" font-weight="700">${safe}</text>
      <text x="300" y="332" text-anchor="middle" fill="#6b7280" font-family="Inter, sans-serif" font-size="13">PADMAVATHI CEMENT BRICKS</text>
    </svg>`;
    return `data:image/svg+xml;charset=UTF-8,${encodeURIComponent(svg)}`;
  }

  const Api = {
    BASE_URL,
    IMAGE_BASE,
    getImageUrl,
    fallbackSvg,

    testConnection() {
      return request("api/test_connection.php");
    },

    login(email, password) {
      return request("api/auth/login.php", {
        method: "POST",
        body: JSON.stringify({ email, password }),
      });
    },

    register(name, email, password) {
      return request("api/register.php", {
        method: "POST",
        body: JSON.stringify({ name, email, password }),
      });
    },

    adminLogin(email, password) {
      return request("api/admin/auth/login.php", {
        method: "POST",
        body: JSON.stringify({ email, password }),
      });
    },

    getProducts(categoryId = "") {
      const qs = categoryId ? `?category_id=${encodeURIComponent(categoryId)}` : "";
      return request(`api/products/list.php${qs}`);
    },

    getCategories() {
      return request("api/categories/list.php");
    },

    getProductDetails(id) {
      return request(`api/products/details.php?id=${encodeURIComponent(id)}`);
    },

    addProduct(formData) {
      return request("api/products/add.php", {
        method: "POST",
        body: formData,
      });
    },

    updateProduct(formData) {
      return request("api/admin/products/update.php", {
        method: "POST",
        body: formData,
      });
    },

    deleteProduct(id) {
      const fd = new FormData();
      fd.append("id", id);
      return request("api/admin/products/delete.php", {
        method: "POST",
        body: fd,
      });
    },

    createOrder(userId, productId, quantity) {
      const fd = new FormData();
      fd.append("user_id", userId);
      fd.append("product_id", productId);
      fd.append("quantity", quantity);
      return request("api/orders/create.php", {
        method: "POST",
        body: fd,
      });
    },

    getOrders(userId) {
      return request(`api/orders/list.php?user_id=${encodeURIComponent(userId)}`);
    },

    getAdminOrders() {
      return request("api/admin/orders/list.php");
    },

    getStockDashboard() {
      return request("api/admin/stock/dashboard.php");
    },

    getFeedbacks() {
      return request("api/admin/feedbacks/list.php");
    },

    getUserLocation(userId) {
      return request(`api/auth/account/location.php?user_id=${encodeURIComponent(userId)}`);
    },
  };

  window.PCB_API = Api;
})(window);
