<script setup>
import { computed, onMounted } from "vue";
import { PhCheck, PhInfo, PhWarningCircle, PhWarning, PhX } from "@phosphor-icons/vue";

const props = defineProps({
  message: {
    type: String,
    required: true,
  },
  type: {
    type: String,
    required: true,
  },
});

const emit = defineEmits(["close"]);

const icon = computed(() => {
  return props.type === "success" ? PhCheck : props.type === "info" ? PhInfo : props.type === "warning" ? PhWarningCircle : PhWarning;
});

onMounted(() => {
  setTimeout(() => {
    emit("close");
  }, 3000);
});
</script>

<template>
  <div 
    class="fixed top-6 right-6 z-50 w-full max-w-xs flex justify-end pointer-events-none"
    style="min-width: 320px;"
  >
    <div 
      role="alert" 
      class="flex items-center gap-3 px-4 py-3   shadow-lg border animate-fade-in pointer-events-auto"
      :class="{
        'bg-green-50 border-green-200 text-green-800': type === 'success',
        'bg-blue-50 border-blue-200 text-blue-800': type === 'info',
        'bg-yellow-50 border-yellow-200 text-yellow-900': type === 'warning',
        'bg-red-50 border-red-200 text-red-800': type === 'error'
      }"
    >
      <component :is="icon" class="text-xl" />
      <span class="itbms-message font-medium">{{ message }}</span>
      <button 
        class="ml-auto text-black/40 hover:text-black transition-colors" 
        @click="emit('close')"
      >
        <PhX />
      </button>
    </div>
  </div>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.3s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
