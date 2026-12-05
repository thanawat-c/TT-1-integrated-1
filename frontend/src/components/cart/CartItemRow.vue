<script setup>
import { ref, watch } from "vue";
import { useRouter } from "vue-router";

const emit = defineEmits(["inc", "dec", "toggle-seller", "toggle-item"]);

const props = defineProps({
  item: {
    type: Object,
    required: true,
  },
  selectedItemIds: {
    type: Array,
    default: () => [],
  },
  sellerSelected: {
    type: Boolean,
    default: false,
  },
  sellerIndeterminate: {
    type: Boolean,
    default: false,
  },
});

const router = useRouter();
const sellerCheckbox = ref(null);

watch(
  () => props.sellerIndeterminate,
  (value) => {
    if (sellerCheckbox.value) {
      sellerCheckbox.value.indeterminate = value;
    }
  },
  { immediate: true }
);

const increaseQuantity = (quantity) => {
  emit("inc", quantity);
};
const decreaseQuantity = (quantity) => {
  emit("dec", quantity);
};

const toggleSeller = () => {
  emit("toggle-seller");
};

const toggleItem = (cartItemId) => {
  emit("toggle-item", cartItemId);
};

const goToDetail = (saleItemId) => {
  router.push(`/sale-items/${saleItemId}`);
};


</script>

<template>
  <div class="mb-8">
    <div class="flex items-center mb-3">
      <input type="checkbox" ref="sellerCheckbox" :checked="sellerSelected"
        class="w-4 h-4 text-indigo-600 accent-indigo-600 cursor-pointer" @change="toggleSeller" />
      <button class="font-semibold text-gray-700 ml-2 text-lg">
        {{ item.sellerNickName }}
      </button>
    </div>

    <div v-for="eachitem in item.items" :key="eachitem.cartItemId"
      class="flex items-center justify-between bg-gray-50 hover:bg-gray-100 border border-gray-200 rounded-xl p-4 mb-4 transition-all">
      <input type="checkbox" class="w-4 h-4 mr-3 accent-indigo-600 cursor-pointer"
        :checked="selectedItemIds.includes(eachitem.cartItemId)" @change="toggleItem(eachitem.cartItemId)" />

      <img
        :src="eachitem.thumbnailFileName ? eachitem.thumbnailFileName : 'https://media.studio7thailand.com/153361/iPhone_15_Pink.png'"
        alt="item" class="w-20 h-20 rounded-lg object-cover border border-gray-200 shadow-sm cursor-pointer"
        @click="goToDetail(eachitem.saleItemId)" />

      <div class="flex-1 ml-4 cursor-pointer" @click="goToDetail(eachitem.saleItemId)">
        <p class="font-semibold text-gray-800 text-lg">
          {{ eachitem.model }}
        </p>
        <p class="text-gray-500 text-sm">
          Color: {{ eachitem.color }} | Brand: {{ eachitem.brandName }}
        </p>
        <p v-if="eachitem.ramGb || eachitem.storageGb" class="text-gray-500 text-sm">
          <span v-if="eachitem.ramGb">{{ eachitem.ramGb }} GB RAM</span>
          <span v-if="eachitem.ramGb && eachitem.storageGb" class="mx-1 text-gray-400">•</span>
          <span v-if="eachitem.storageGb">{{ eachitem.storageGb }} GB Storage</span>
        </p>
        <p class="text-gray-600 text-sm mt-1">
          Stock: {{ eachitem.availableQuantity }}
        </p>

        <div class="flex items-center mt-3">
          <button
            class="w-8 h-8 flex items-center justify-center border border-gray-300 rounded-l-lg text-gray-700 hover:bg-gray-200 transition"
            @click.stop="decreaseQuantity(eachitem)">
            −
          </button>
          <input type="text"
            class="w-12 h-8 text-center border-t border-b border-gray-300 bg-white text-gray-800 text-sm"
            :value="eachitem.quantity" readonly />
          <button
            class="w-8 h-8 flex items-center justify-center border border-gray-300 rounded-r-lg text-gray-700 hover:bg-gray-200 transition"
            @click.stop="increaseQuantity(eachitem)">
            +
          </button>
        </div>
      </div>

      <div class="ml-6 text-right">
        <p class="text-indigo-600 font-semibold text-lg">
          ฿{{ (eachitem.price * eachitem.quantity).toLocaleString() }}
        </p>
        <p class="text-gray-500 text-sm">฿{{ eachitem.price }}/unit</p>
      </div>
    </div>
  </div>
</template>
