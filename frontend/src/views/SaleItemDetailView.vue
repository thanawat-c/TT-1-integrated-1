<script setup>
import SaleItemDetail from "@/components/sale-item/SaleItemDetail.vue";
import { useRoute, useRouter } from "vue-router";
import { ref, onMounted, computed } from "vue";
import { fetcher } from "@/libs";
import { useNotificationStore, useUserStore } from "@/stores";
import Breadcrumb from "@/components/shared/Breadcrumb.vue";
import { PhHouse, PhShoppingCart } from "@phosphor-icons/vue";
import ConfirmDialog from "@/components/shared/ConfirmDialog.vue";
import { SALE_ITEMS_CHANNEL } from "@/constants";

const route = useRoute();
const item = ref(null);
const router = useRouter();

const notificationStore = useNotificationStore();
const userStore = useUserStore();

const channel = new BroadcastChannel(SALE_ITEMS_CHANNEL.NAME);
const isSeller = computed(() => userStore.user.userType === "SELLER");
const canModify = computed(() => {
  if (!isSeller.value || !item.value) {
    return false;
  }
  return item.value?.sellerId === userStore.user.id;
});

onMounted(async () => {
  try {
    const response = await fetcher.saleItems.get(route.params.id, "v2");
    item.value = response;
  } catch (error) {
    if (error.status === 404) {
      notificationStore.set({
        message: "The requested sale item does not exist.",
        type: "error",
      });
      router.push({ name: "sale-items" });
    } else {
      notificationStore.set({
        message: "Failed to fetch sale item.",
        type: "error",
      });
    }
  }
});

const breadcrumbItems = computed(() => {
  return [
    {
      name: "Home",
      path: "/sale-items",
      icon: PhHouse,
      class: "itbms-home-button"
    },
    {
      name: "Sale Item",
      class: "itbms-home-button",
      path: { path: "/sale-items", query: { ...route.query } }, 
      icon: PhShoppingCart,
    },
    {
      name: item.value?.brandName + " " + item.value?.model,
      path: `/sale-items/${item.value?.id}`,
      icon: PhShoppingCart,
    },
  ];
});

const showConfirmDialog = ref(false);
const deleting = ref(false);

const handleDeleteConfirm = async () => {
  if (!canModify.value) return;
  deleting.value = true;
  try {
    await fetcher.saleItems.delete(item.value?.id, "v2", userStore.user.accessToken);
    channel.postMessage(SALE_ITEMS_CHANNEL.MESSAGE.DELETE);
    notificationStore.set({ message: "The sale item has been deleted.", type: "success" });
    router.push("/sale-items");
  } catch {
    notificationStore.set({ message: "Failed to delete sale item.", type: "error" });
  } finally {
    deleting.value = false;
    showConfirmDialog.value = false;
  }
};

const handleDeleteCancel = () => {
  showConfirmDialog.value = false;
};

const handleEdit = () => {
  if (!canModify.value) return;
  router.push(`/sale-items/${item.value?.id}/edit`);
};

const handleDelete = () => {
  if (!canModify.value) return;
  showConfirmDialog.value = true;
};

</script>

<template>
  <Breadcrumb :items="breadcrumbItems" />
  <div v-if="item">
    <SaleItemDetail
      :item="item"
      :can-modify="canModify"
      :can-purchase="!isSeller"
      @delete="handleDelete"
      @edit="handleEdit"
    />
  </div>
  <div v-else>
    <div
      class="bg-white/5 backdrop-blur-xl border border-white/10 rounded-2xl p-6 shadow-lg text-center"
    >
      <span class="text-white/70">No item found</span>
    </div>
  </div>

  <ConfirmDialog
      :show="showConfirmDialog"
      :message="'Do you want to delete this sale item?'"
      :title="'Delete Confirmation'"
      confirmText="Confirm"
      cancelText="Cancel"
      @confirm="handleDeleteConfirm"
      @cancel="handleDeleteCancel"
    />
</template>

<style scoped></style>
