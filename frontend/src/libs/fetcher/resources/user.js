class UserResource {
  constructor(request) {
    this.request = request;
  }

  async get(id, token) {
    return this.request.get(`/v2/users/${id}`, {
      headers: { Authorization: `Bearer ${token}` },
    });
  }

  async update(id, data, token) {
      const newdata = this.request.put(`/v2/users/${id}`, {
        headers: {
          "Content-Type": "application/json",
          Authorization: `Bearer ${token}`,
        },
        body: JSON.stringify(data),
      });
      return newdata;
  }

  async register(payload) {
    const formData = new FormData();
    formData.append("email", payload.email);
    formData.append("password", payload.password);
    formData.append("nickName", payload.nickName);
    formData.append("fullName", payload.fullName);
    formData.append("userType", payload.userType);

    if (payload.phoneNumber) formData.append("phoneNumber", payload.phoneNumber);
    if (payload.bankAccount) formData.append("bankAccount", payload.bankAccount);
    if (payload.bankName) formData.append("bankName", payload.bankName);
    if (payload.idCardNumber) formData.append("idCardNumber", payload.idCardNumber);
    if (payload.nationalIdPhotoFront) formData.append("nationalIdPhotoFront", payload.nationalIdPhotoFront);
    if (payload.nationalIdPhotoBack) formData.append("nationalIdPhotoBack", payload.nationalIdPhotoBack);

    return this.request.post("/v2/auth/register", { body: formData });
  }

  async authentications(payload) {
    return this.request.post("/v2/auth/login", {
      body: JSON.stringify({ email: payload.email, password: payload.password }),
      headers: { "Content-Type": "application/json" },
    });
  }

  async verifyEmail(token) {
    return this.request.post("/v2/auth/verify-email", {
      body: JSON.stringify({
        token,
      }),
      headers: {
        "Content-Type": "application/json",
      },
    });
  }

  async changePassword(payload, token) {
    return this.request.post("/v2/auth/change-password", {
      body: JSON.stringify(payload),
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${token}`,
      },
    });
  }

  async requestPasswordReset(email) {
    return this.request.post("/v2/auth/forgot-password", {
      body: JSON.stringify({ email }),
      headers: { "Content-Type": "application/json" },
    });
  }

  async resetPassword(payload) {
    return this.request.post("/v2/auth/reset-password", {
      body: JSON.stringify(payload),
      headers: { "Content-Type": "application/json" },
    });
  }

  
}

export default UserResource;
