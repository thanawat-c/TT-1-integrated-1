import { ref } from "vue";
import { defineStore } from "pinia";

const STORAGE_KEY = "user-store";

const getStorage = (type) => {
  if (typeof window === "undefined") {
    return null;
  }
  try {
    return window[type];
  } catch {
    return null;
  }
};

const local = getStorage("localStorage");
const session = getStorage("sessionStorage");

const readPersistedUser = () => {
  try {
    const serialized =
      (local && local.getItem(STORAGE_KEY)) ||
      (session && session.getItem(STORAGE_KEY));
    return serialized ? JSON.parse(serialized) : null;
  } catch {
    return null;
  }
};

const persistUser = (userState) => {
  const payload = JSON.stringify(userState);
  try {
    if (local) {
      local.setItem(STORAGE_KEY, payload);
    }
    if (session) {
      session.removeItem(STORAGE_KEY);
    }
  } catch {
    // Ignore persistence errors (e.g., storage quota)
  }
};

const clearPersistedUser = () => {
  try {
    local && local.removeItem(STORAGE_KEY);
    session && session.removeItem(STORAGE_KEY);
  } catch {
    // Ignore removal errors
  }
};

export const useUserStore = defineStore("user", () => {
  const defaultUserState = {
    id: null,
    nickname: "",
    email: "",
    userType: "",
    accessToken: "",
  };

  const initialUser = {
    ...defaultUserState,
    ...readPersistedUser(),
  };

  const user = ref(initialUser);

  function setUser(newUser) {
    user.value = { ...defaultUserState, ...newUser };
    persistUser(user.value);
  }

  function updateNickname(nickname) {
    user.value.nickname = nickname;
    persistUser(user.value);
  }

  function updateAccessToken(accessToken) {
    user.value.accessToken = accessToken;
    persistUser(user.value);
  }

  function clearUser() {
    user.value = { ...defaultUserState };
    clearPersistedUser();
  }

  return {
    user,
    setUser,
    updateNickname,
    updateAccessToken,
    clearUser,
  };
});
