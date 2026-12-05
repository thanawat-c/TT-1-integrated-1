<script setup>
import SaleItemTable from "./SaleItemTable.vue";
import { useRouter } from "vue-router";
import { ref } from "vue";
import { fetcher } from "@/libs";
import { useNotificationStore, useUserStore } from "@/stores";
import ConfirmDialog from "@/components/shared/ConfirmDialog.vue";

const router = useRouter();
const selectedItem = ref(null);
const notificationStore = useNotificationStore();
const userStore = useUserStore();

defineProps({
  items: {
    type: Array,
    required: true,
  },
});

const showConfirmDialog = ref(false);
const deleting = ref(false);

const handleDeleteConfirm = async () => {
  deleting.value = true;
  try {
    await fetcher.saleItems.delete(selectedItem.value?.id, "v2", userStore.user.accessToken);
    notificationStore.set({
      message: "The sale item has been deleted.",
      type: "success",
    });
    await router.replace({ path: "/", query: { redirect: "sale-items/list" } });
    await router.replace("/sale-items/list");
  } catch {
    notificationStore.set({
      message: "Failed to delete sale item.",
      type: "error",
    });
  } finally {
    deleting.value = false;
    showConfirmDialog.value = false;
  }
};

const handleDeleteCancel = () => {
  showConfirmDialog.value = false;
};

const handleEdit = (item) => {
  router.push(`/sale-items/${item.id}/edit`);
};

const handleDelete = (item) => {
  selectedItem.value = item;
  showConfirmDialog.value = true;
};
</script>

<template>
  <div
    v-if="items.length === 0"
    class="ltbms-no-item w-full flex justify-center items-center text-2xl font-light py-16 text-gray-300"
  >
    No sale items available
  </div>
  <div v-else>
    <SaleItemTable :items="items" @delete="handleDelete" @edit="handleEdit" />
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
