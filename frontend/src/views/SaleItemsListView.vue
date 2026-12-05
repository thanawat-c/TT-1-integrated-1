<script setup>
import { ref, onMounted, computed } from "vue";
import SaleItemTableRow from "@/components/sale-item/SaleItemTableRow.vue";
import { PhPlus, PhGear } from "@phosphor-icons/vue";
import Breadcrumb from "../components/shared/Breadcrumb.vue";
import { useNotificationStore } from "@/stores/notification";
import { fetcher } from "@/libs";
import { useRouter } from "vue-router";
import { useUserStore } from "@/stores/user";

const notificationStore = useNotificationStore();
const router = useRouter();
const userStore = useUserStore();

const items = ref([]);
const allItems = ref([]);
const brands = ref([]);
const loading = ref(false);

const isAuthenticated = computed(() => !!userStore.user.accessToken);
const isSeller = computed(() => userStore.user.userType === "SELLER");
const sellerId = computed(() => userStore.user.id);

onMounted(async () => {
  if (!isAuthenticated.value) {
    notificationStore.set({
      message: "Please sign in as a seller to manage sale items.",
      type: "error",
    });
    router.replace("/signin");
    return;
  }

  if (!isSeller.value || !sellerId.value) {
    notificationStore.set({
      message: "Only sellers can access the sale item list.",
      type: "error",
    });
    router.replace("/sale-items");
    return;
  }

  await Promise.all([fetchSaleItems(), fetchBrands()]);
});

const fetchSaleItems = async () => {
  if (!sellerId.value) return;
  loading.value = true;
  try {
    const response = await fetcher.saleItems.getBySeller(sellerId.value, {
      page: 0,
      size: 50,
      sortField: "id",
      sortDirection: "asc",
    }, userStore.user.accessToken);
    const content = response?.content ?? [];
    allItems.value = content;
    items.value = content;
  } catch (error) {
    if (error.status === 401 || error.status === 403) {
      notificationStore.set({
        message: "You are not authorized to access the sale item list.",
        type: "error",
      });
      router.replace("/sale-items");
      return;
    }
    notificationStore.set({
      message: `Failed to fetch sale items. (${error.body?.message || error.statusText || "Unknown error"})`,
      type: "error",
    });
  } finally {
    loading.value = false;
  }
};

const fetchBrands = async () => {
  try {
    const response = await fetcher.brands.get();
    brands.value = response.map((brand) => brand.name);
  } catch (error) {
    notificationStore.set({
      message: `Failed to fetch brands. (${error.message})`,
      type: "error",
    });
  }
};

const breadcrumbItems = computed(() => [
  { name: "Home", path: "/", class: "home" },
  { name: "Sale Items List", path: "", class: "Itbms-item-list" },
]);

const handleAddClick = () => {
  sessionStorage.setItem("returnTo", "/sale-items/list");
};
</script>

<template>
  <div class="flex justify-between">
    <div class="flex justify-center items-center">
      <Breadcrumb :items="breadcrumbItems" />
    </div>
    <div class="flex flex-col sm:flex-row gap-2 sm:gap-4">
      <RouterLink
        v-if="isSeller"
        :to="'/sale-items/add'"
        @click="handleAddClick"
        class="itbms-sale-item-add inline-flex items-center gap-2 px-4 py-2 text-sm font-medium text-blue-600 bg-white border border-blue-600 rounded-md hover:bg-blue-600 hover:text-white transition-colors duration-200 w-full sm:w-auto justify-center"
      >
        <PhPlus />
        <span class="hidden sm:inline">Add Sale Item</span>
        <span class="sm:hidden">Add</span>
      </RouterLink>
      <RouterLink
        to="/brands"
        class="itbms-manage-brand inline-flex items-center gap-2 px-4 py-2 text-sm font-medium text-red-600 bg-white border border-red-600 rounded-md hover:bg-red-600 hover:text-white transition-colors duration-200 w-full sm:w-auto justify-center"
      >
        <PhGear :size="18" />
        <span class="hidden sm:inline">Manage Brand</span>
        <span class="sm:hidden">Brands</span>
      </RouterLink>
    </div>
  </div>

  <div class="pt-4">
    <h1 class="text-2xl font-bold mb-4">Sale Items List</h1>

    <div v-if="loading" class="flex justify-center items-center py-8">
      <div
        class="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-600"
      ></div>
    </div>

    <SaleItemTableRow v-else :items="items" />
  </div>
</template>
