class auth {
    constructor(request) {
      this.request = request;
    }
  
    async post(payload, version = "v1") {
      return this.request.post(`/${version}/sale-items`, {
        headers: version === "v1" ? { "Content-Type": "application/json" } : undefined,
        body: version === "v1" ? JSON.stringify(payload) : payload,
      });
    }
    
    async login(payload) {
         const res = this.request.post("/v2/auth/login", {
          body: JSON.stringify({
            email: payload.email,
            password: payload.password,
          }),
          headers: {
            "Content-Type": "application/json",
          },
        });

        if (!res.ok) {
            const errorData = await res.json();
            throw {
              status: res.status,
              message: errorData.message,
            };
          }
        
          return res.json();
      }
      async logout(token) {
        return this.request.post("/v2/auth/logout",
          {
            headers: {
              "Content-Type": "application/json",
              Authorization: `Bearer ${token}` 
            },
            withCredentials: true, 
          }
        );
      }
  
  }
  
  export default auth;
  