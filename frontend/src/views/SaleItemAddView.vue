<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import Breadcrumb from "../components/shared/Breadcrumb.vue";
import { useNotificationStore, useUserStore } from "../stores";
import { PhHouse, PhShoppingCart } from "@phosphor-icons/vue";
import SaleItemForm from "../components/sale-item/SaleItemForm.vue";
import { fetcher } from "@/libs";
import { SALE_ITEMS_CHANNEL } from "@/constants";

const router = useRouter();
const notificationStore = useNotificationStore();
const userStore = useUserStore();

const brands = ref([]);
const loadingBrands = ref(false);
const saving = ref(false);
const returnTo = ref("");

const channel = new BroadcastChannel(SALE_ITEMS_CHANNEL.NAME);

onMounted(() => {
  const directto = sessionStorage.getItem("returnTo");
  returnTo.value = directto;
});

const handleSave = async (payload) => {
  saving.value = true;
  try {
    if (payload.quantity === null) {
      payload.quantity = 1;
    }

    const formData = new FormData();

    formData.append("model", payload.model);
    formData.append("brand.id", payload.brand.id);
    formData.append("description", payload.description);
    formData.append("price", payload.price);
    if (payload.ramGb) formData.append("ramGb", payload.ramGb);
    if (payload.screenSizeInch)
      formData.append("screenSizeInch", payload.screenSizeInch);
    if (payload.storageGb) formData.append("storageGb", payload.storageGb);
    if (payload.color) formData.append("color", payload.color);
    if (payload.quantity) formData.append("quantity", payload.quantity);

    if (payload.images && payload.images.length > 0) {
      const compacted = [...payload.images]
        .sort((a, b) => (a.imageViewOrder ?? 999) - (b.imageViewOrder ?? 999))
        .map((img, i) => ({ ...img, imageViewOrder: i + 1 }));

      compacted.forEach((image, index) => {
        formData.append(`images[${index}].imageFile`, image.imageFile);
        formData.append(`images[${index}].imageViewOrder`, image.imageViewOrder);
      });
    }

    if (returnTo.value) {
      await fetcher.saleItems.post(formData, "v2", userStore.user.accessToken);
      channel.postMessage(SALE_ITEMS_CHANNEL.MESSAGE.ADD);
      notificationStore.set({
        message: "The sale item has been successfully added.",
        type: "success",
      });
      sessionStorage.removeItem("returnTo");
      router.push(returnTo.value);
    }
  } catch (error) {
    console.error("Error creating sale item:", error);
    notificationStore.set({
      message: "Failed to add sale item",
      type: "error",
    });
  } finally {
    saving.value = false;
  }
};

const handleCancel = () => {
  router.push(returnTo.value);
};

onMounted(async () => {
  try {
    const response = await fetcher.brands.get();
    brands.value = response;
  } catch (error) {
    if (error.status === 404) {
      notificationStore.set({
        message: "Failed to fetch brands.",
        type: "error",
      });
    } else {
      notificationStore.set({
        message: "Failed to fetch brands.",
        type: "error",
      });
    }
  }
});

const breadcrumbItems = [
  { name: "Home", path: "/", icon: PhHouse },
  {
    name: "Sale Item",
    path: "/sale-items",
    current: true,
    icon: PhShoppingCart,
  },
  { name: "New Sale Item", path: "", current: true, icon: null },
];
</script>

<template>
  <Breadcrumb :items="breadcrumbItems" />
  <SaleItemForm
    :brands="brands"
    :loadingBrands="loadingBrands"
    :saving="saving"
    :isEdit="false"
    @save="handleSave"
    @cancel="handleCancel"
  />
</template>
