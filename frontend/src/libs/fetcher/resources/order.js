class order {
    constructor(request) {
      this.request = request;
    }
  
    async getOrdersBuyer(buyerId, token, page = 0, size = 10, sort = "id,desc") {
      const headers = {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      };
    
      const params = new URLSearchParams({ page, size, sort }).toString();
    
      return this.request.get(`/v2/users/${buyerId}/orders?${params}`, { headers });
    }

    async getOrdersSeller(sellerId, token, page = 0, size = 10, sort = "orderDate,desc") {
      const headers = {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      };
  
      const params = new URLSearchParams({ page, size, sort }).toString();
  
      return this.request.get(`/v2/sellers/${sellerId}/orders?${params}`, { headers });
    }

    async updateQuantity(orderid, token) {
      const headers = {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      };
        return this.request.patch(`/v2/orders/${orderid}`, { headers });

    }

    async getOrderById(orderId, token) {
      const headers = {
        Authorization: `Bearer ${token}`,
        "Content-Type": "application/json",
      };
    
      return this.request.get(`/v2/orders/${orderId}`, { headers });
    }
  
  }
  
  export default order;
  