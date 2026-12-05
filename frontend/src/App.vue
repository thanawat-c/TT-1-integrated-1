<template>
  <div class="min-h-screen bg-gradient-to-br">
    <div class="fixed inset-0 bg-[radial-gradient(circle_at_50%_120%,rgba(120,119,198,0.15),rgba(0,0,0,0))]"></div>
    <Navbar />
    <main class="relative">
      <Notification 
        v-if="notificationStore.message" 
        :message="notificationStore.message" 
        :type="notificationStore.type" 
        @close="notificationStore.clear" 
        class="fixed top-4 right-4 z-50"
      />
      <div class="min-h-screen pt-24 px-4 py-4 sm:px-6 lg:px-8">
        <div class="max-w-7xl mx-auto">
          <router-view />
        </div>
      </div>
    </main>
  </div>
</template><script setup>
import { useNotificationStore } from "@/stores";
import Notification from "@/components/shared/Notification.vue";
import Navbar from "@/components/layout/Navbar.vue";
const notificationStore = useNotificationStore();
</script>



<style>
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

:root {
  --font-family: 'Inter', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

body {
  font-family: var(--font-family);
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.animate-fade-in {
  animation: fadeIn 0.5s ease-in-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>