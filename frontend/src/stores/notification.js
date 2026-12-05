import { ref } from "vue";
import { defineStore } from "pinia";

export const useNotificationStore = defineStore("notification", () => {
  const message = ref(null);
  const type = ref(null);

  function set({ message: newMessage, type: newType = "success" }) {
    message.value = newMessage;
    type.value = newType;
  }
  
  function clear() {
    message.value = null;
    type.value = null;
  }

  return { message, type, set, clear };
});
