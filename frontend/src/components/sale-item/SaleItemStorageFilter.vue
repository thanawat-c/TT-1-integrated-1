<script setup>
import { ref, onMounted, onUnmounted, watch } from "vue";
import { PhX } from "@phosphor-icons/vue";

const props = defineProps({
  selectedStorageSizes: {
    type: Array,
    default: () => [],
  },
  allStorageSizes: {
    type: Array,
    default: () => [],
  },
});

const emit = defineEmits(["filter-change"]);
const localSelectedStorageSizes = ref([...props.selectedStorageSizes]);
const isOpen = ref(false);
const dropdownRef = ref(null);
const storageSizes = ref([]);
const loading = ref(false);

watch(
  () => props.selectedStorageSizes,
  (newStorageSizes) => {
    localSelectedStorageSizes.value = [...newStorageSizes];
  },
  { deep: true }
);

watch(
  () => props.allStorageSizes,
  (newStorageSizes) => {
    if (newStorageSizes && newStorageSizes.length > 0) {
      storageSizes.value = [...newStorageSizes, "Not specified"];
    }
  },
  { deep: true, immediate: true }
);

const toggleFilter = () => {
  isOpen.value = !isOpen.value;
};

const handleClickOutside = (event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target)) {
    isOpen.value = false;
  }
};

const toggleStorageSize = (storage) => {
  const normalized = storage === "Not specified" ? null : storage;

  if (localSelectedStorageSizes.value.includes(normalized)) {
    localSelectedStorageSizes.value = localSelectedStorageSizes.value.filter(
      (s) => s !== normalized
    );
  } else {
    localSelectedStorageSizes.value.push(normalized);
  }

  emit("filter-change", localSelectedStorageSizes.value);
};

const formatStorageSize = (storage) => {
  if (storage === null || storage === undefined || storage === "null") {
    return null;
  }
  return `${storage} GB`;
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
    <div
      class="itbms-storage-filter border border-base-300 rounded-lg p-2 w-45 cursor-pointer hover:border-base-400 transition-colors"
      @click="toggleFilter"
    >
      <div class="flex flex-col gap-1">
        <div>
          <p class="text-xs font-medium text-base-content/70">Storage Size</p>
        </div>
        <div class="flex flex-wrap gap-1">
          <span
            v-for="storage in localSelectedStorageSizes"
            :key="storage"
            class="itbms-storage-size-item badge badge-accent badge-xs flex items-center gap-1"
          >
            <p v-if="storage !== null">{{ storage }} GB</p>
            <p v-else>Not specified</p>
            <button
              @click.stop="toggleStorageSize(storage)"
              class="itbms-storage-size-item-clear text-xs hover:text-white cursor-pointer"
            >
              <PhX size="10" />
            </button>
          </span>
          <div
            v-if="localSelectedStorageSizes.length === 0"
            class="text-base-content/50 text-xs py-1"
          >
            Select...
          </div>
        </div>
      </div>
    </div>

    <div
      v-if="isOpen"
      class="absolute top-full left-0 mt-1 bg-base-100 border border-base-300 rounded-lg shadow-lg z-50 w-64"
    >
      <div class="p-3">
        <h4 class="text-sm font-medium text-base-content/70 mb-2">
          Select Storage Size(s)
        </h4>

        <div v-if="loading" class="flex justify-center items-center py-3">
          <div class="loading loading-spinner loading-sm"></div>
          <span class="ml-2 text-xs text-base-content/70">Loading...</span>
        </div>

        <div v-else class="space-y-1 max-h-40 overflow-y-auto">
          <label
            v-for="storage in storageSizes"
            :key="storage"
            class="flex items-center gap-2 cursor-pointer hover:bg-base-200 p-2 rounded text-sm"
          >
            <input
              type="checkbox"
              :checked="localSelectedStorageSizes.includes(storage)"
              class="checkbox checkbox-xs"
              @change="toggleStorageSize(storage)"
            />
            <span>{{ formatStorageSize(storage) }}</span>
          </label>
        </div>

        <div
          v-if="!loading && storageSizes.length === 0"
          class="text-center py-3 text-base-content/50 text-xs"
        >
          No storage sizes available
        </div>
      </div>
    </div>
  </div>
</template>
