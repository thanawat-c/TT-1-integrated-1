<script setup>
import { PhArrowRight } from "@phosphor-icons/vue";
</script>

<template>
  <div class="fixed inset-0 w-screen h-screen bg-gray-50 flex flex-col items-center justify-center px-6">
    <!-- Center Content -->
    <div class="relative z-10 flex flex-col items-center text-center space-y-8">
      <!-- Heading -->
      <h1 class="text-4xl md:text-6xl font-extrabold text-gray-900">
        Discover <span class="text-indigo-500">Smartphones</span>
      </h1>

      <!-- Subheading -->
      <p class="text-gray-600 text-lg md:text-xl max-w-xl">
        Sleek designs. Powerful performance. Find your perfect phone.
      </p>

      <!-- Buttons -->
      <div class="flex flex-col sm:flex-row gap-4">
        <router-link
          to="/sale-items"
          class="inline-flex items-center gap-2 px-8 py-3 bg-indigo-500 text-white font-semibold rounded-full shadow-md hover:bg-indigo-600 transition"
        >
          Shop Now
          <PhArrowRight size="20" />
        </router-link>

        <router-link
          to="/sale-items/list"
          class="inline-flex items-center gap-2 px-8 py-3 bg-gray-200 text-gray-800 font-semibold rounded-full shadow-md hover:bg-gray-300 transition"
        >
          Seller
          <PhArrowRight size="20" />
        </router-link>
      </div>
    </div>

    <!-- Optional Decorative SVG -->
    <div class="absolute bottom-0 w-full">
      <svg viewBox="0 0 1440 150" fill="none" xmlns="http://www.w3.org/2000/svg" class="w-full h-36">
        <path
          d="M0 80C360 0 1080 160 1440 80V150H0V80Z"
          fill="url(#gradWave)"
          fill-opacity="0.3"
        />
        <defs>
          <linearGradient id="gradWave" x1="0" y1="0" x2="1440" y2="150" gradientUnits="userSpaceOnUse">
            <stop stop-color="#6366f1"/>
            <stop offset="1" stop-color="#ec4899"/>
          </linearGradient>
        </defs>
      </svg>
    </div>
  </div>
</template>

<style scoped>
</style>