<script setup>
import { ref, onMounted, onUnmounted, computed } from "vue";

const props = defineProps({
  totalPages: {
    type: Number,
    required: true,
  },
  currentPage: {
    type: Number,
    required: true,
  },
  size: {
    type: Number,
    required: true,
  },
});

const emit = defineEmits(["page-change"]);
const isMobile = ref(window.innerWidth < 768);

onMounted(() => {
  window.addEventListener("resize", () => {
    isMobile.value = window.innerWidth < 768;
  });
});

onUnmounted(() => {
  window.removeEventListener("resize", () => {
    isMobile.value = window.innerWidth < 768;
  });
});

const pages = computed(() => {
  const total = props.totalPages;
  const current = props.currentPage ;
  const max = isMobile.value ? 3 : 10;
  let start = Math.max(0, current - Math.floor(max / 2));
  let end = start + max;
  if (end > total) {
    end = total;
    start = Math.max(0, end - max);
  }
  return Array.from({ length: end - start }, (_, i) => start + i);
});
</script>

<template>
  <div class="join">
    <button
      class="itbms-page-first join-item btn"
      :disabled="currentPage === 0"
      @click="emit('page-change', 0)"
    >
      <span v-if="!isMobile">First</span>
      <span v-else>{{ '<<' }}</span>
    </button>
    <button
      class="itbms-page-prev join-item btn"
      :disabled="currentPage === 0"
      @click="emit('page-change', currentPage - 1)"
    >
      <span v-if="!isMobile">Prev</span>
      <span v-else>{{ '<' }}</span>
    </button>
    <button
      v-for="p in pages"
      :key="p"
      :class="[{ 'btn-active': currentPage === p }, `itbms-page-${p}`]"
      class="join-item btn"
      @click="emit('page-change', p )"
    >
      {{ p + 1 }}
    </button>
    <button
      class="itbms-page-next join-item btn"
      :disabled="currentPage + 1 >= totalPages"
      @click="emit('page-change', currentPage + 1)"
    >
      <span v-if="!isMobile">Next</span>
      <span v-else>{{ '>' }}</span>
    </button>
    <button
      class="itbms-page-last join-item btn"
      :disabled="currentPage + 1 >= totalPages"
      @click="emit('page-change', totalPages - 1)"
    >
      <span v-if="!isMobile">Last</span>
      <span v-else>{{ '>>' }}</span>
    </button>
  </div>
</template>
