<script setup>
import { computed } from "vue";

const props = defineProps({
  show: Boolean,
  title: { type: String, default: "Delete Confirmation" },
  message: { type: String, default: "Do you want to delete this sale item?" },
  confirmText: { type: String, default: "Confirm" },
  cancelText: { type: String, default: "Cancel" },
  type: {
    type: String,
    default: "danger",
    validator: (value) => ["danger", "warning", "info"].includes(value),
  },
});

defineEmits(["confirm", "cancel"]);

const iconConfig = computed(() => ({
  danger: {
    icon: "M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z",
    color: "red",
    bgColor: "bg-red-500/10",
    textColor: "text-red-500",
    buttonColor: "bg-red-500 hover:bg-red-600",
    buttonFocus: "focus:ring-red-500",
  },
  warning: {
    icon: "M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z",
    color: "yellow",
    bgColor: "bg-yellow-500/10",
    textColor: "text-yellow-500",
    buttonColor: "bg-yellow-500 hover:bg-yellow-600",
    buttonFocus: "focus:ring-yellow-500",
  },
  info: {
    icon: "M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z",
    color: "blue",
    bgColor: "bg-blue-500/10",
    textColor: "text-blue-500",
    buttonColor: "bg-blue-500 hover:bg-blue-600",
    buttonFocus: "focus:ring-blue-500",
  },
}));

const currentConfig = computed(() => iconConfig.value[props.type]);

</script>

<template>
  <div
    v-if="show"
    class="modal"
    :class="{ 'modal-open': show }"
    tabindex="0"
    role="dialog"
    aria-modal="true"
    :aria-labelledby="'dialog-title'"
  >
    <div
      class="modal-box relative text-base-content rounded-2xl p-8 shadow-2xl w-full max-w-md mx-4 border border-white/10"
      @click.stop
    >
      <div class="flex justify-center mb-6">
        <div
          :class="[
            currentConfig.bgColor,
            'w-16 h-16 rounded-full flex items-center justify-center',
          ]"
        >
          <svg
            :class="[currentConfig.textColor, 'w-8 h-8']"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              :d="currentConfig.icon"
            />
          </svg>
        </div>
      </div>

      <h2
        id="dialog-title"
        class="text-2xl font-bold text-base-content text-center mb-3"
      >
        {{ title }}
      </h2>
      <p class="itbms-message text-base-content/80 text-center mb-8">{{ message }}</p>

      <div class="flex gap-4 justify-center">
        <button
        v-if="cancelText !== null"

          class="itbms-cancel-button btn btn-outline"
          @click="$emit('cancel')"
        >
          {{ cancelText }}
        </button>
        <button
        v-if="confirmText !== null"
          class="itbms-confirm-button btn btn-primary"
          @click="$emit('confirm')"
        >
          {{ confirmText }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped></style>
