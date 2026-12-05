<script setup>
import router from "@/router";
import { computed, ref, watch, onMounted } from "vue";
const emit = defineEmits(["placeorder"]);
import { useUserStore } from "@/stores/user";


const props = defineProps({
  item: {
    type: Object,
    required: true,
  },
  selectedItemIds: {
    type: Array,
    default: () => [],
  },
});

const shipAddress = ref("");
const note = ref("");

const errors = ref({ shipAddress: "" });
const userStore = useUserStore();



onMounted(() => {
  if (userStore.user.id) {
    const userKey = `defaultShipAddress_${userStore.user.id}`;
    const savedAddress = localStorage.getItem(userKey);
    if (savedAddress) shipAddress.value = savedAddress;
  }
});

watch(shipAddress, (newVal) => {
  if (userStore.user.id && newVal.trim()) {
    const userKey = `defaultShipAddress_${userStore.user.id}`;
    localStorage.setItem(userKey, newVal.trim());
  }
});

const totalItems = computed(() => {
  if (!props.item || !Array.isArray(props.item.sellers)) return 0;
  const selectedIds = new Set(props.selectedItemIds);
  return props.item.sellers.reduce((sum, seller) => {
    const sellerTotal = seller.items.reduce((itemSum, eachItem) => {
      if (!selectedIds.has(eachItem.cartItemId)) return itemSum;
      return itemSum + eachItem.quantity;
    }, 0);
    return sum + sellerTotal;
  }, 0);
});

const totalPrice = computed(() => {
  if (!props.item || !Array.isArray(props.item.sellers)) return 0;
  const selectedIds = new Set(props.selectedItemIds);
  return props.item.sellers.reduce((sum, seller) => {
    const sellerTotal = seller.items.reduce((itemSum, eachItem) => {
      if (!selectedIds.has(eachItem.cartItemId)) return itemSum;
      return itemSum + eachItem.quantity * eachItem.price;
    }, 0);
    return sum + sellerTotal;
  }, 0);
});

const canPlaceOrder = computed(() => {
  return totalItems.value > 0 && shipAddress.value.trim().length > 0;
});

const submitOrder = () => {
  if (!canPlaceOrder.value) {
    if (totalItems.value <= 0) {
      router.push("/sale-items");
    }
    return;
  }

  emit("placeorder", {
    shipAddress: shipAddress.value,
    note: note.value,
  });

  note.value = "";
};
</script>

<template>
  <div class="bg-white rounded-2xl shadow-lg p-6 border border-gray-100">
    <h3 class="text-xl font-semibold text-gray-800 mb-4 text-center">🛒 Cart Summary</h3>

    <div class="mb-5">
      <label class="block text-gray-700 font-medium mb-1">📍 Ship To</label>
      <textarea
        v-model="shipAddress"
        rows="3"
        class="w-full border border-gray-300 focus:border-blue-500 focus:ring focus:ring-blue-100 rounded-lg p-2.5 text-sm resize-none"
        placeholder="Enter your shipping address"
      ></textarea>
      <p v-if="errors.shipAddress" class="text-red-500 text-sm mt-1">
        {{ errors.shipAddress }}
      </p>
    </div>

    <div class="mb-5">
      <label class="block text-gray-700 font-medium mb-1">📝 Note (optional)</label>
      <textarea
        v-model="note"
        rows="2"
        class="w-full border border-gray-300 focus:border-blue-500 focus:ring focus:ring-blue-100 rounded-lg p-2.5 text-sm resize-none"
        placeholder="Additional requests or delivery notes"
      ></textarea>
    </div>

    <div class="bg-gray-50 rounded-lg p-4 mb-5 border border-gray-100">
      <div class="flex justify-between mb-2 text-gray-700">
        <span>Total items:</span>
        <span class="font-semibold">{{ totalItems }}</span>
      </div>
      <div class="flex justify-between text-gray-700">
        <span>Total price:</span>
        <span class="font-bold text-blue-600">{{ totalPrice.toLocaleString() }} Baht</span>
      </div>
    </div>

    <button
      class="w-full bg-gradient-to-r from-blue-600 to-blue-500 text-white font-semibold py-2.5 rounded-lg shadow-md hover:from-blue-700 hover:to-blue-600 transition disabled:opacity-50 disabled:cursor-not-allowed"
      :disabled="!canPlaceOrder"
      @click="submitOrder"
    >
      Place Order
    </button>
  </div>
</template>
