<script setup>
import { ref, onMounted, onUnmounted, watch, computed } from "vue";
import { PhX } from "@phosphor-icons/vue";

const props = defineProps({
  selectedPriceRange: {
    type: Object,
    default: null,
  },
});

const emit = defineEmits(["filter-change"]);
const localSelectedPriceRange = ref(
  props.selectedPriceRange ? { ...props.selectedPriceRange } : null
);
const isOpen = ref(false);
const dropdownRef = ref(null);

const customMinPrice = ref("");
const customMaxPrice = ref("");
const validationError = ref("");

watch(
  () => props.selectedPriceRange,
  (newPriceRange) => {
    if (newPriceRange) {
      localSelectedPriceRange.value = { ...newPriceRange };
    } else {
      localSelectedPriceRange.value = null;
    }
  },
  { deep: true }
);

const predefinedPriceRanges = [
  { label: "$0 – 5,000", min: 0, max: 5000 },
  { label: "$5,001 - 10,000", min: 5001, max: 10000 },
  { label: "$10,001 - 20,000", min: 10001, max: 20000 },
  { label: "$20,001 - 30,000", min: 20001, max: 30000 },
  { label: "$30,001 - 40,000", min: 30001, max: 40000 },
  { label: "$40,001 - 50,000", min: 40001, max: 50000 },
];

const isValidPriceRange = computed(() => {
  if (!customMinPrice.value && !customMaxPrice.value) return false;

  const min = parseFloat(customMinPrice.value) || 0;
  const max = parseFloat(customMaxPrice.value) || 0;

  if (customMinPrice.value && customMaxPrice.value) {
    return max >= min;
  }

  return true;
});

const validationMessage = computed(() => {
  if (!customMinPrice.value && !customMaxPrice.value) return "";

  const min = parseFloat(customMinPrice.value) || 0;
  const max = parseFloat(customMaxPrice.value) || 0;

  if (customMinPrice.value && customMaxPrice.value && max < min) {
    return "Max price must be greater than or equal to min price";
  }

  return "";
});

const toggleFilter = () => {
  isOpen.value = !isOpen.value;
  if (isOpen.value) {
    validationError.value = "";
  }
};

const handleClickOutside = (event) => {
  if (dropdownRef.value && !dropdownRef.value.contains(event.target)) {
    isOpen.value = false;
  }
};

const selectPriceRange = (range) => {
  localSelectedPriceRange.value = range;
  emit("filter-change", range);
  isOpen.value = false;
};

const applyCustomPriceRange = () => {
  if (!isValidPriceRange.value) {
    validationError.value = validationMessage.value;
    return;
  }

  if (customMinPrice.value || customMaxPrice.value) {
    const customRange = {
      label: "Custom",
      min: customMinPrice.value ? parseFloat(customMinPrice.value) : null,
      max: customMaxPrice.value ? parseFloat(customMaxPrice.value) : null,
    };
    localSelectedPriceRange.value = customRange;
    emit("filter-change", customRange);
    isOpen.value = false;
    validationError.value = "";
  }
};

const clearPriceRange = () => {
  localSelectedPriceRange.value = null;
  customMinPrice.value = "";
  customMaxPrice.value = "";
  validationError.value = "";
  emit("filter-change", null);
};

const formatPriceRange = (range) => {
  if (!range) {
    return "";
  }

  if (range.label === "Custom") {
    if (range.min && range.max) {
      const result = `$${range.min} - $${range.max}`;
      return result;
    } else if (range.min) {
      const result = `$${range.min}+`;
      return result;
    } else if (range.max) {
      const result = `Up to $${range.max}`;
      return result;
    }
  }

  const result = range.label;
  return result;
};

watch([customMinPrice, customMaxPrice], () => {
  if (validationError.value) {
    validationError.value = "";
  }
});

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
      class="itbms-price-filter border border-base-300 rounded-lg p-2 w-50 cursor-pointer hover:border-base-400 transition-colors"
      @click="toggleFilter"
    >
      <div class="flex flex-col gap-1">
        <div>
          <p class="text-xs font-medium text-base-content/70">Price</p>
        </div>
        <div>
          <span
            v-if="localSelectedPriceRange"
            class="itbms-price-item badge badge-secondary badge-xs flex items-center gap-1"
          >
            {{ formatPriceRange(localSelectedPriceRange) }}
            <button
              @click.stop="clearPriceRange"
              class="itbms-price-item-clear text-xs hover:text-white cursor-pointer"
            >
              <PhX size="10" />
            </button>
          </span>
          <div v-else class="text-base-content/50 text-xs py-1">Select...</div>
        </div>
      </div>
    </div>

    <div
      v-if="isOpen"
      class="absolute top-full left-0 mt-1 bg-base-100 border border-base-300 rounded-lg shadow-lg z-50 w-64"
    >
      <div class="p-3">
        <div class="mb-3">
          <h4 class="text-sm font-medium text-base-content/70 mb-2">
            Predefined Ranges
          </h4>
          <div class="space-y-1">
            <label
              v-for="range in predefinedPriceRanges"
              :key="range.label"
              class="itbms-price-item flex items-center gap-2 cursor-pointer hover:bg-base-200 p-2 rounded text-sm"
            >
              <input
                type="radio"
                :checked="localSelectedPriceRange?.label === range.label"
                name="price-range"
                class="radio radio-xs"
                @change="selectPriceRange(range)"
              />
              <span>{{ range.label }}</span>
            </label>
          </div>
        </div>

        <div class="border-t pt-3">
          <h4 class="text-sm font-medium text-base-content/70 mb-2">
            Custom Range
          </h4>
          <div class="space-y-2">
            <input
              v-model="customMinPrice"
              type="number"
              placeholder="Min price"
              class="itbms-price-item-min input input-xs input-bordered w-full"
              min="0"
              step="0.01"
            />
            <input
              v-model="customMaxPrice"
              type="number"
              placeholder="Max price"
              class="itbms-price-item-max input input-xs input-bordered w-full"
              min="0"
              step="0.01"
            />

            <div
              v-if="validationError"
              class="text-error text-xs bg-error/10 p-2 rounded border border-error/20"
            >
              {{ validationError }}
            </div>

            <button
              @click="applyCustomPriceRange"
              class="btn btn-xs btn-primary w-full"
              :disabled="!isValidPriceRange"
            >
              Apply
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
