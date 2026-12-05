class Brand {
    constructor(request) {
      this.request = request;
    }
  
    async get(id = null) {
      if (!id) {
        return this.request.get("/v1/brands");
      }
      return this.request.get(`/v1/brands/${id}`);
    }
    async post(data) {
      return this.request.post("/v1/brands", {
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(data),
      });
    }
  
    async put(id, data) {
      return this.request.put(`/v1/brands/${id}`, {
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify(data),
      });
    }
  
    async delete(id) {
      return this.request.delete(`/v1/brands/${id}`);
    }
  }
  
  export default Brand;
  