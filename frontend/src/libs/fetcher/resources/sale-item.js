class SaleItem {
  constructor(request) {
    this.request = request;
  }

  async get(id = null, version = "v1") {
    if (!id) {
      return this.request.get(`/${version}/sale-items`);
    }
    return this.request.get(`/${version}/sale-items/${id}`);
  }

  async getBySeller(sellerId, params = {}, token) {
    const query = new URLSearchParams();

    Object.entries(params).forEach(([key, value]) => {
      if (value === undefined || value === null || value === "") return;
      query.append(key, value);
    });

    const queryString = query.toString();
    const suffix = queryString ? `?${queryString}` : "";

    return this.request.get(`/v2/sellers/${sellerId}/sale-items${suffix}`, {
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
    });
  }

  async getPaginated(queryString = "") {
    return this.request.get(`/v2/sale-items?${queryString}`);
  }

  async getStorageSizes() {
    return this.request.get("/v2/sale-items/storage-sizes");
  }

  async post(payload, version = "v1", token) {
    const headers = {
      Authorization: `Bearer ${token}`,
    };

    if (version === "v1") {
      headers["Content-Type"] = "application/json";
    }
    return this.request.post(`/${version}/sale-items`, {
      headers,
      body: version === "v1" ? JSON.stringify(payload) : payload,
    });
  }

  async put(id, payload, version = "v1", token) {
    const headers = {
      Authorization: `Bearer ${token}`,
    };

    if (version === "v1") {
      headers["Content-Type"] = "application/json";
    }
    return this.request.put(`/${version}/sale-items/${id}`, {
      headers,
      body: version === "v1" ? JSON.stringify(payload) : payload,
    });
  }

  async delete(id, version = "v1", token) {
    const headers = {
      Authorization: `Bearer ${token}`,
    };

    if (version === "v1") {
      headers["Content-Type"] = "application/json";
    }
    return this.request.delete(`/${version}/sale-items/${id}`, {
      headers,
    });
  }

  async postOrder(orderData, version = "v2", token) {
    const headers = {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    };
    return this.request.post(`/${version}/orders`, orderData, { headers });
  }

  async getCart(token) {
    const headers = {
      Authorization: `Bearer ${token}`,
      "Content-Type": "application/json",
    };
    return this.request.get("/v1/cart", { headers });
  }

  async postCart(cartData, token) {
    return this.request.post("/v1/cart/items", {
      body: JSON.stringify(cartData),
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
    });
  }

  async updateQuantity(quantity, token, cartItemId) {
    return this.request.patch(`/v1/cart/items/${cartItemId}`, {
      body: JSON.stringify({ quantity }),
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
    });
  }

  async removeItem(cartItemId, token) {
    return this.request.delete(`/v1/cart/items/${cartItemId}`, {
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
    });
  }

  async placeOrder(payload, token) {
    return this.request.post("/v2/orders", {
      body: JSON.stringify(payload),
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
    });
  }
}

export default SaleItem;
