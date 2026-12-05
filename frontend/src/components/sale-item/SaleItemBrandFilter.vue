<script setup>
import { ref, onMounted, onUnmounted, watch } from "vue";

const props = defineProps({
  selectedBrands: {
    type: Array,
    required: true,
  },
  allBrands: {
    type: Array,
    required: true,
  },
});

const emit = defineEmits(["filter-change"]);
const localSelectedBrands = ref([...props.selectedBrands]);
const isOpen = ref(false);
const dropdownRef = ref(null);

watch(() => props.selectedBrands, (newBrands) => {
  localSelectedBrands.value = [...newBrands];
}, { deep: true });

const toggleFilter = () => {
  isOpen.value = !isOpen.value;
};

const handleClickOutside = (event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target)) {
    isOpen.value = false;
  }
};

const toggleBrand = (brand) => {
  if (localSelectedBrands.value.includes(brand)) {
    localSelectedBrands.value = localSelectedBrands.value.filter(
      (b) => b !== brand
    );
  } else {
    localSelectedBrands.value.push(brand);
  }
  emit("filter-change", localSelectedBrands.value);
};

onMounted(() => {
  document.addEventListener("click", handleClickOutside);
});

onUnmounted(() => {
  document.removeEventListener("click", handleClickOutside);
});
</script>

<template>
  <div class="relative" ref="dropdownRef">
    <div class="itbms-brand-filter border border-base-300 rounded-lg p-2 w-60 cursor-pointer hover:border-base-400 transition-colors" @click="toggleFilter">
      <div class="flex flex-col gap-1">
        <div>
          <p class="text-xs font-medium text-base-content/70">Brand</p>
        </div>
        <div class="flex flex-wrap gap-1">
          <span
            v-for="brand in localSelectedBrands"
            :key="brand"
            class="itbms-brand-item badge badge-primary badge-xs flex items-center gap-1"
          >
            {{ brand }}
            <button
              @click.stop="toggleBrand(brand)"
              class="itbms-brand-item-clear text-xs hover:text-white cursor-pointer"
            >
              ✕
            </button>
          </span>
          <div
            v-if="localSelectedBrands.length === 0"
            class="text-base-content/50 text-xs py-1"
          >
            Select...
          </div>
        </div>
      </div>
    </div>

    <div v-if="isOpen" class="absolute top-full left-0 mt-1 bg-base-100 border border-base-300 rounded-lg shadow-lg z-50 w-64">
      <div class="p-3">
        <h4 class="text-sm font-medium text-base-content/70 mb-2">Select Brands</h4>
        <div class="space-y-1 max-h-40 overflow-y-auto">
          <label
            v-for="brand in allBrands"
            :key="brand"
            class="flex items-center gap-2 cursor-pointer hover:bg-base-200 p-2 rounded text-sm"
          >
            <input
              type="checkbox"
              :checked="localSelectedBrands.includes(brand)"
              class="checkbox checkbox-xs"
              @change="toggleBrand(brand)"
            />
            <span>{{ brand }}</span>
          </label>
        </div>
      </div>
    </div>
  </div>
</template>
