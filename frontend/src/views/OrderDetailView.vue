<script setup>
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import { fetcher } from "@/libs";
import { useUserStore } from "@/stores/user";
import { PhCaretRight } from "@phosphor-icons/vue";

const route = useRoute();
const userStore = useUserStore();
const order = ref(null);

onMounted(async () => {
  const id = route.params.id;
  if (!id) return;
  try {
    const res = await fetcher.order.getOrderById(id, userStore.user.accessToken);
    order.value = res;
  } catch (err) {
    console.error("Failed to fetch order:", err);
  }
});

const formatPrice = (price) =>
  new Intl.NumberFormat("en-US", { style: "currency", currency: "THB" })
    .format(price)
    .replace("THB", "฿");

const calculateTotal = (order) => {
  if (!order?.orderItems) return 0;
  return order.orderItems.reduce(
    (sum, item) => sum + item.price * item.quantity,
    0
  );
};
</script>

<template>
  <div class="max-w-5xl mx-auto px-6 py-10">
    <div class="flex items-center mb-10">
      <router-link to="/sale-orders" class="text-3xl font-semibold text-gray-700 hover:text-indigo-600 transition">
        Sale Orders
      </router-link>
      <PhCaretRight size="24" weight="regular" class="mx-2 text-gray-500" />
      <span class="text-3xl font-semibold text-indigo-600">Order Details</span>
    </div>

    <div v-if="!order" class="flex flex-col items-center justify-center py-20 text-gray-400">
      <p class="text-lg font-medium">Loading order details...</p>
    </div>

    <div v-else class="bg-white rounded-3xl shadow-lg border border-gray-100 overflow-hidden">
      <div class="bg-gradient-to-r from-indigo-50 to-white p-8 border-b border-gray-100">
        <div class="grid md:grid-cols-2 gap-6 text-gray-700 text-base">
          <div class="space-y-2">
            <p><span class="font-semibold text-gray-800">Order No:</span> {{ order.id }}</p>
            <p><span class="font-semibold text-gray-800">Buyer:</span> {{ order.buyerName || "N/A" }}</p>
            <p><span class="font-semibold text-gray-800">Order Date:</span> {{ order.orderDate || "-" }}</p>
          </div>
          <div class="space-y-2">
            <p><span class="font-semibold text-gray-800">Payment Date:</span> {{ order.paymentDate || "-" }}</p>
            <p><span class="font-semibold text-gray-800">Status:</span> 
              <span 
                class="px-3 py-1 rounded-full text-sm font-medium"
                :class="{
                        'bg-green-100 text-green-700': order.orderStatus?.toLowerCase() === 'completed',
                        'bg-red-100 text-red-700': order.orderStatus?.toLowerCase() === 'cancelled'
                      }"
              >
                {{ order.orderStatus }}
              </span>
            </p>
            <p><span class="font-semibold text-gray-800">Total:</span> 
              <span class="text-indigo-600 font-semibold">{{ formatPrice(calculateTotal(order)) }}</span>
            </p>
          </div>
        </div>
      </div>

      <div class="px-8 py-6 border-b border-gray-100 bg-gray-50">
        <p><span class="font-semibold text-gray-800">Shipping Address:</span> {{ order.shippingAddress || "-" }}</p>
        <p><span class="font-semibold text-gray-800">Note:</span> {{ order.orderNote || "-" }}</p>
      </div>

      <div class="divide-y">
        <div
          v-for="item in order.orderItems"
          :key="item.id"
          class="flex flex-col md:flex-row items-center gap-6 p-6 hover:bg-gray-50 transition"
        >
          <img
            :src="item.image || 'https://media.studio7thailand.com/153361/iPhone_15_Pink.png'"
            alt="Product"
            class="w-28 h-28 object-cover rounded-xl border border-gray-200 shadow-sm"
          />
          <div class="flex-1">
            <p class="text-lg font-semibold text-gray-800 mb-1">{{ item.description }}</p>
          </div>
          <div class="text-right space-y-1">
            <p class="text-gray-600">Qty: <span class="font-medium text-gray-800">{{ item.quantity }}</span></p>
            <p class="text-gray-600">Price: <span class="font-medium text-gray-800">{{ formatPrice(item.price) }}</span></p>
            <p class="text-indigo-600 font-semibold mt-2">
              {{ formatPrice(item.quantity * item.price) }}
            </p>
          </div>
        </div>
      </div>

      <div class="bg-gray-50 px-8 py-6 flex justify-between items-center">
        <p class="text-lg font-semibold text-gray-800">Grand Total</p>
        <p class="text-2xl font-bold text-indigo-600">{{ formatPrice(calculateTotal(order)) }}</p>
      </div>
    </div>
  </div>
</template>