<script setup>
import { fetcher } from "@/libs";
import { computed, onMounted, ref } from "vue";
import { useUserStore } from "@/stores/user";
import { PhUser } from "@phosphor-icons/vue";

const orders = ref([]);
const userStore = useUserStore();
const pageInfo = ref({
  page: 0,
  size: 5,
  totalPages: 0,
  sort: "orderDate,desc",
});

const activeTab = ref("completed"); // "completed" / "canceled"

onMounted(async () => {
  await fetchOrders();
});

const fetchOrders = async () => {
  const res = await fetcher.order.getOrdersBuyer(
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

const filteredOrders = computed(() => {
  if (!orders.value?.content) return [];
  return orders.value.content.filter(order => {
    if (activeTab.value === "completed") return order.orderStatus === "COMPLETED";
    if (activeTab.value === "canceled") return order.orderStatus === "CANCELLED";
    return false;
  });
});

const groupedOrders = computed(() => {
  const groups = {};
  filteredOrders.value.forEach(order => {
    const dateKey = new Date(order.orderDate).toISOString().split("T")[0];
    if (!groups[dateKey]) groups[dateKey] = [];
    groups[dateKey].push(order);
  });
  return Object.entries(groups)
    .sort((a, b) => new Date(b[0]) - new Date(a[0]))
    .map(([date, orders]) => ({ date, orders }));
});

const calculateTotal = (order) => {
  if (!order.orderItems || !Array.isArray(order.orderItems)) return 0;
  return order.orderItems.reduce(
    (sum, item) => sum + item.price * item.quantity,
    0
  );
};
</script>

<template>
  <div class="max-w-6xl mx-auto p-6">
    <h2 class="text-3xl font-bold mb-6 text-gray-800">Your Orders</h2>

    <!-- Tabs -->
    <div class="flex gap-6 mb-6 border-b pb-2">
      <button
        :class="activeTab === 'completed' ? 'font-medium text-indigo-600 border-b-2 border-indigo-600 pb-1' : 'text-gray-500 hover:text-indigo-600 pb-1'"
        @click="activeTab = 'completed'"
      >
        Completed
      </button>
      <button
        :class="activeTab === 'canceled' ? 'font-medium text-indigo-600 border-b-2 border-indigo-600 pb-1' : 'text-gray-500 hover:text-indigo-600 pb-1'"
        @click="activeTab = 'canceled'"
      >
        Canceled
      </button>
    </div>

    <div class="space-y-8">
      <div
        v-if="!groupedOrders.length"
        class="flex flex-col items-center justify-center py-20 text-gray-500"
      >
        <p class="text-lg font-medium">No {{ activeTab }} orders yet</p>
        <p class="text-sm text-gray-400">
          Once you make a purchase, your {{ activeTab }} orders will appear here.
        </p>
      </div>

      <div v-for="group in groupedOrders" :key="group.date">
        <h3 class="text-xl font-semibold mb-4">{{ group.date }}</h3>

        <div class="space-y-6">
          <div
            v-for="order in group.orders"
            :key="order.id"
            class="bg-white shadow-md rounded-2xl overflow-hidden border"
          >
            <!-- Header -->
            <div class="border-b">
              <div
                class="p-6 flex flex-col md:flex-row justify-between md:items-center gap-4"
              >
                <div class="flex items-center gap-3">
                  <PhUser size="24" weight="regular" class="text-indigo-600" />
                  <div class="text-gray-800 font-semibold">
                    {{ order.seller?.fullName }}
                  </div>
                </div>
                <div
                  class="grid grid-cols-2 md:grid-cols-5 gap-4 text-sm text-gray-600"
                >
                  <div class="flex flex-col">
                    <strong>Order No:</strong> {{ order.id }}
                  </div>
                  <div class="flex flex-col">
                    <strong>Order Date:</strong>
                    {{ new Date(order.orderDate).toLocaleDateString() }}
                  </div>
                  <div class="flex flex-col">
                    <strong>Payment Date:</strong>
                    {{ new Date(order.paymentDate).toLocaleDateString() }}
                  </div>
                  <div class="flex flex-col">
                    <strong>Total:</strong>
                    {{ formatPrice(calculateTotal(order)) }}
                  </div>
                  <div class="flex flex-col">
                    <strong>Status:</strong>
                    <span class="capitalize">{{ order.orderStatus?.toLowerCase() }}</span>
                  </div>
                </div>
              </div>

              <div class="p-4 pt-0 rounded-b-2xl flex flex-col md:flex-col gap-4">
                <div class="text-sm text-gray-700">
                  <strong>Shipped To:</strong>
                  {{ order.shippingAddress || "-" }}
                </div>
                <div class="text-sm text-gray-700">
                  <strong>Note:</strong> {{ order.orderNote || "-" }}
                </div>
              </div>
            </div>

            <!-- Items -->
            <div class="divide-y">
              <div
                v-for="item in order.orderItems"
                :key="item.no"
                class="flex flex-col md:flex-row items-center md:items-start gap-4 p-4 hover:bg-gray-50 transition rounded-lg"
              >
                <img
                  :src="'https://media.studio7thailand.com/153361/iPhone_15_Pink.png'"
                  alt="item"
                  class="w-24 h-24 object-cover rounded-lg border"
                />
                <div class="flex-1">
                  <p class="font-medium text-gray-800">{{ item.description }}</p>
                </div>
                <div class="text-sm text-gray-700 text-right md:text-left w-full md:w-32 mt-2 md:mt-0">
                  <p>Qty: {{ item.quantity }}</p>
                  <p>Price: {{ item.quantity * item.price }}</p>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>