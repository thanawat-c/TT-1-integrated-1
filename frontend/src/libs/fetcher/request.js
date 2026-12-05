import { useUserStore } from "@/stores";
import { useNotificationStore } from "@/stores/notification";

const SIGNIN_ROUTE = "/signin";
const isBrowser = typeof window !== "undefined";

let cachedUserStore;
let cachedNotificationStore;

const getUserStore = () => {
  if (cachedUserStore) {
    return cachedUserStore;
  }
  try {
    cachedUserStore = useUserStore();
  } catch {
    cachedUserStore = null;
  }
  return cachedUserStore;
};

const getNotificationStore = () => {
  if (cachedNotificationStore) {
    return cachedNotificationStore;
  }
  try {
    cachedNotificationStore = useNotificationStore();
  } catch {
    cachedNotificationStore = null;
  }
  return cachedNotificationStore;
};

const createError = (status, message) => ({
  status,
  message,
});

export default class Request {
  constructor(baseUrl) {
    this.baseUrl = baseUrl;
    this.isRefreshing = false;
    this.refreshSubscribers = [];
  }

  setAccessToken(token) {
    try {
      const userStore = getUserStore();
      if (userStore) {
        userStore.updateAccessToken(token);
      }
    } catch (error) {
      console.error("Failed to set access token in user store", error);
    }
  }

  notify(message) {
    if (!message) {
      return;
    }
    const notificationStore = getNotificationStore();
    if (notificationStore) {
      notificationStore.set({ message, type: "error" });
    }
  }

  redirectToSignin() {
    if (!isBrowser) {
      return;
    }
    if (window.location.pathname === SIGNIN_ROUTE) {
      return;
    }
    window.location.href = SIGNIN_ROUTE;
  }

  clearAuthState() {
    const userStore = getUserStore();
    if (userStore) {
      userStore.clearUser();
    }
  }

  handleRefreshFailure(status, message, notifyMessage) {
    const error = createError(status, message);
    this.clearAuthState();
    this.onRefreshFailed(error);
    if (notifyMessage) {
      this.notify(notifyMessage);
    }
    this.redirectToSignin();
    return error;
  }

  onRefreshed(token) {
    this.refreshSubscribers.forEach(({ resolve }) => {
      if (typeof resolve === "function") {
        resolve(token);
      }
    });
    this.refreshSubscribers = [];
  }

  onRefreshFailed(error) {
    this.refreshSubscribers.forEach(({ reject }) => {
      if (typeof reject === "function") {
        reject(error);
      }
    });
    this.refreshSubscribers = [];
  }

  addRefreshSubscriber(subscriber) {
    this.refreshSubscribers.push(subscriber);
  }

  async refreshAccessToken() {
    try {
      const response = await fetch(`${this.baseUrl}/v2/auth/refresh`, {
        method: "POST",
        credentials: "include",
        headers: {
          "Content-Type": "application/json",
        },
      });

      if (response.status === 200) {
        const data = await response.json();
        if (data?.accessToken) {
          this.setAccessToken(data.accessToken);
          this.onRefreshed(data.accessToken);
          return data.accessToken;
        }

        const error = this.handleRefreshFailure(
          500,
          "No access token in refresh response",
          "There is a problem. Please try again later."
        );
        throw error;
      }

      const errorBody = await response.json().catch(() => ({}));
      const messageFromServer = errorBody?.message;

      if (response.status === 400 || response.status === 401) {
        const error = this.handleRefreshFailure(
          response.status,
          messageFromServer || "Session expired. Please sign in again.",
          "Session expired. Please sign in again."
        );
        throw error;
      }

      if (response.status === 403) {
        const error = this.handleRefreshFailure(
          403,
          messageFromServer || "The user has not been activated.",
          "The user has not been activated."
        );
        throw error;
      }

      const error = this.handleRefreshFailure(
        response.status,
        messageFromServer || "There is a problem. Please try again later.",
        "There is a problem. Please try again later."
      );
      throw error;
    } catch (error) {
      if (error?.status) {
        throw error;
      }
      const fallbackError = this.handleRefreshFailure(
        0,
        "Failed to refresh token",
        "There is a problem. Please try again later."
      );
      throw fallbackError;
    }
  }

  async get(path, options = {}) {
    return this._request("GET", path, options);
  }

  async post(path, options = {}) {
    return this._request("POST", path, options);
  }

  async put(path, options = {}) {
    return this._request("PUT", path, options);
  }

  async patch(path, options = {}) {
    return this._request("PATCH", path, options);
  }

  async delete(path, options = {}) {
    return this._request("DELETE", path, options);
  }

  async _request(method, path, options = {}, isRetry = false) {
    try {
      const headers = new Headers(options.headers || {});

      const response = await fetch(`${this.baseUrl}${path}`, {
        method,
        ...options,
        headers,
        credentials: "include",
      });

      if (
        response.status === 401 &&
        !isRetry &&
        path !== "/v2/auth/refresh" &&
        path !== "/v2/auth/login"
      ) {
        if (this.isRefreshing) {
          return new Promise((resolve, reject) => {
            this.addRefreshSubscriber({
              resolve: (newToken) => {
                headers.set("Authorization", `Bearer ${newToken}`);
                this._request(method, path, { ...options, headers }, true)
                  .then(resolve)
                  .catch(reject);
              },
              reject,
            });
          });
        }

        this.isRefreshing = true;

        try {
          const newToken = await this.refreshAccessToken();
          headers.set("Authorization", `Bearer ${newToken}`);
          return this._request(method, path, { ...options, headers }, true);
        } finally {
          this.isRefreshing = false;
        }
      }

      if (!response.ok) {
        const errorBody = await response.json().catch(() => ({}));
        throw {
          status: response.status,
          statusText: response.statusText,
          body: errorBody,
        };
      }

      if (response.status === 204 || response.status === 202) {
        return null;
      }

      const contentType = response.headers.get("content-type");
      if (!contentType || !contentType.includes("application/json")) {
        return null;
      }

      return await response.json();
    } catch (err) {
      console.error(err);
      throw err;
    }
  }
}
