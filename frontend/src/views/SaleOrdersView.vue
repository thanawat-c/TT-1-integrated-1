<script setup>
import { fetcher } from "@/libs";
import { computed, onMounted, ref } from "vue";
import { useUserStore } from "@/stores/user";
import { useRouter } from "vue-router";

const orders = ref([]);
const userStore = useUserStore();
const router = useRouter();
const activeTab = ref("new");

const pageInfo = ref({
  page: 0,
  size: 5,
  totalPages: 0,
  sort: "orderDate,desc",
});

onMounted(async () => {
  await fetchOrders();
});

const fetchOrders = async () => {
  const res = await fetcher.order.getOrdersSeller(
    userStore.user.id,
    userStore.user.accessToken,
    pageInfo.value.page,
    pageInfo.value.size,
    pageInfo.value.sort
  );
  orders.value = res;
};

const formatPrice = (price) =>
  new Intl.NumberFormat("en-US", { style: "currency", currency: "THB" })
    .format(price)
    .replace("THB", "฿");

const calculateTotal = (order) =>
  order?.orderItems?.reduce((sum, item) => sum + item.price * item.quantity, 0) || 0;

const filteredOrders = computed(() => {
  if (!orders.value?.content) return [];
  const tab = activeTab.value.toLowerCase();
  return orders.value.content.filter((o) => {
    if (tab === "new") return o.orderView === false;
    if (tab === "canceled") return o.orderStatus?.toLowerCase() === "cancelled";
    if (tab === "all") return o.orderStatus?.toLowerCase() === "completed";
    return false;
  });
});

const groupedFilteredOrders = computed(() => {
  if (activeTab.value === "new") return null; 
  const groups = {};
  filteredOrders.value.forEach((order) => {
    const date = new Date(order.orderDate).toISOString().split("T")[0];
    (groups[date] ||= []).push(order);
  });
  return Object.entries(groups)
    .sort((a, b) => new Date(b[0]) - new Date(a[0]))
    .map(([date, orders]) => ({ date, orders }));
});

const viewOrder = async (order) => {
  try {
    if (order.orderView === false) {
      await fetcher.order.updateQuantity(order.id, userStore.user.accessToken);
    }
    router.push(`/sale-orders/${order.id}`);
  } catch (err) {
    console.error("Error viewing order:", err);
  }
};
</script>

<template>
  <div class="max-w-6xl mx-auto px-6 py-10">
    <div class="mb-10">
      <router-link to="/sale-orders" class="text-3xl font-semibold text-gray-700 hover:text-indigo-600 transition">
        Sale Orders
      </router-link>
    </div>

    <!-- Tabs -->
    <div class="flex gap-6 mb-8 border-b pb-2">
      <button
        :class="activeTab === 'new' ? 'font-medium text-indigo-600 border-b-2 border-indigo-600 pb-1' : 'text-gray-500 hover:text-indigo-600 pb-1'"
        @click="activeTab = 'new'"
      >New Orders</button>
      <button
        :class="activeTab === 'canceled' ? 'font-medium text-indigo-600 border-b-2 border-indigo-600 pb-1' : 'text-gray-500 hover:text-indigo-600 pb-1'"
        @click="activeTab = 'canceled'"
      >Canceled Orders</button>
      <button
        :class="activeTab === 'all' ? 'font-medium text-indigo-600 border-b-2 border-indigo-600 pb-1' : 'text-gray-500 hover:text-indigo-600 pb-1'"
        @click="activeTab = 'all'"
      >All Orders</button>
    </div>

    <div class="space-y-6">
      <!-- ไม่มีออร์เดอร์ -->
      <div v-if="!filteredOrders.length" class="flex flex-col items-center justify-center py-20 text-gray-400">
        <p class="text-lg font-medium">No orders yet</p>
        <p class="text-sm text-gray-400">Once you make a purchase, your orders will appear here.</p>
      </div>

      <!-- New Orders -->
      <template v-if="activeTab === 'new'">
        <div v-for="order in filteredOrders" :key="order.id" class="order-card">
          <div class="bg-white rounded-3xl shadow-md border border-gray-100 overflow-hidden hover:shadow-lg transition">
            <!-- Order Info -->
            <div class="p-6 grid md:grid-cols-2 gap-6 text-gray-700">
              <div class="space-y-2">
                <p><span class="font-semibold text-gray-800">Buyer:</span> {{ order.buyer.username || "-" }}</p>
                <p><span class="font-semibold text-gray-800">Order No:</span> {{ order.id }}</p>
                <p><span class="font-semibold text-gray-800">Order Date:</span> {{ new Date(order.orderDate).toLocaleDateString() }}</p>
              </div>
              <div class="space-y-2 text-right">
                <p><span class="font-semibold text-gray-800">Payment Date:</span> {{ new Date(order.paymentDate).toLocaleDateString() }}</p>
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
                <p><span class="font-semibold text-gray-800">Total:</span> <span class="text-indigo-600 font-semibold">{{ formatPrice(calculateTotal(order)) }}</span></p>
              </div>
            </div>

            <!-- Shipping & Note -->
            <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
              <div class="text-sm text-gray-700">
                <p><span class="font-semibold">Shipped To:</span> {{ order.shippingAddress || "-" }}</p>
                <p><span class="font-semibold">Note:</span> {{ order.orderNote || "-" }}</p>
              </div>
              <button
                @click="viewOrder(order)"
                class="px-4 py-2 bg-indigo-600 text-white rounded-lg text-sm font-medium hover:bg-indigo-700 transition"
              >
                View
              </button>
            </div>

            <!-- Order Items -->
            <div class="divide-y">
              <div
                v-for="item in order.orderItems"
                :key="item.no"
                class="flex flex-col md:flex-row items-center gap-4 p-6 hover:bg-gray-50 transition rounded-xl"
              >
                <img
                  :src="'https://media.studio7thailand.com/153361/iPhone_15_Pink.png'"
                  alt="item"
                  class="w-28 h-28 object-cover rounded-xl border border-gray-200 shadow-sm"
                />
                <div class="flex-1">
                  <p class="text-lg font-semibold text-gray-800 mb-1">{{ item.description }}</p>
                </div>
                <div class="text-right space-y-1">
                  <p class="text-gray-600">Qty: <span class="font-medium text-gray-800">{{ item.quantity }}</span></p>
                  <p class="text-gray-600">Price: <span class="font-medium text-gray-800">{{ formatPrice(item.price) }}</span></p>
                  <p class="text-indigo-600 font-semibold mt-2">{{ formatPrice(item.quantity * item.price) }}</p>
                </div>
              </div>
            </div>

            <div class="px-6 py-4 bg-gray-50 flex justify-between items-center">
              <p class="text-lg font-semibold text-gray-800">Grand Total</p>
              <p class="text-2xl font-bold text-indigo-600">{{ formatPrice(calculateTotal(order)) }}</p>
            </div>
          </div>
        </div>
      </template>

      <!-- Canceled / Completed Orders -->
      <template v-else>
        <div v-for="group in groupedFilteredOrders" :key="group.date">
          <h3 class="text-xl font-semibold my-4">{{ group.date }}</h3>
          <div class="space-y-6">
            <div
              v-for="order in group.orders"
              :key="order.id"
              class="bg-white rounded-3xl shadow-md border border-gray-100 overflow-hidden hover:shadow-lg transition"
            >
              <!-- Order Info -->
              <div class="p-6 grid md:grid-cols-2 gap-6 text-gray-700">
                <div class="space-y-2">
                  <p><span class="font-semibold text-gray-800">Buyer:</span> {{ order.buyer.username || "-" }}</p>
                  <p><span class="font-semibold text-gray-800">Order No:</span> {{ order.id }}</p>
                  <p><span class="font-semibold text-gray-800">Order Date:</span> {{ order.orderDate }}</p>
                </div>
                <div class="space-y-2 text-right">
                  <p><span class="font-semibold text-gray-800">Payment Date:</span> {{ order.paymentDate}}</p>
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
                  <p><span class="font-semibold text-gray-800">Total:</span> <span class="text-indigo-600 font-semibold">{{ formatPrice(calculateTotal(order)) }}</span></p>
                </div>
              </div>

              <!-- Shipping & Note -->
              <div class="px-6 py-4 border-t border-gray-100 bg-gray-50 flex flex-col md:flex-row justify-between items-start md:items-center gap-4">
                <div class="text-sm text-gray-700">
                  <p><span class="font-semibold">Shipped To:</span> {{ order.shippingAddress || "-" }}</p>
                  <p><span class="font-semibold">Note:</span> {{ order.orderNote || "-" }}</p>
                </div>
              </div>

              <!-- Order Items -->
              <div class="divide-y">
                <div
                  v-for="item in order.orderItems"
                  :key="item.no"
                  class="flex flex-col md:flex-row items-center gap-4 p-6 hover:bg-gray-50 transition rounded-xl"
                >
                  <img
                    :src="'https://media.studio7thailand.com/153361/iPhone_15_Pink.png'"
                    alt="item"
                    class="w-28 h-28 object-cover rounded-xl border border-gray-200 shadow-sm"
                  />
                  <div class="flex-1">
                    <p class="text-lg font-semibold text-gray-800 mb-1">{{ item.description }}</p>
                  </div>
                  <div class="text-right space-y-1">
                    <p class="text-gray-600">Qty: <span class="font-medium text-gray-800">{{ item.quantity }}</span></p>
                    <p class="text-gray-600">Price: <span class="font-medium text-gray-800">{{ formatPrice(item.price) }}</span></p>
                    <p class="text-indigo-600 font-semibold mt-2">{{ formatPrice(item.quantity * item.price) }}</p>
                  </div>
                </div>
              </div>

              <div class="px-6 py-4 bg-gray-50 flex justify-between items-center">
                <p class="text-lg font-semibold text-gray-800">Grand Total</p>
                <p class="text-2xl font-bold text-indigo-600">{{ formatPrice(calculateTotal(order)) }}</p>
              </div>
            </div>
          </div>
        </div>
      </template>
    </div>
  </div>
</template>