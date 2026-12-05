<script setup>
import { ref, onMounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import Breadcrumb from "../components/shared/Breadcrumb.vue";
import { useNotificationStore, useUserStore } from "../stores";
import { PhHouse, PhShoppingCart } from "@phosphor-icons/vue";
import { fetcher } from "@/libs";
import SaleItemForm from "../components/sale-item/SaleItemForm.vue";

const route = useRoute();
const router = useRouter();
const notificationStore = useNotificationStore();
const userStore = useUserStore();

const brands = ref([]);
const saving = ref(false);
const item = ref(null);
const loadingBrands = ref(false);
const loadingItem = ref(false);
const returnTo = ref("");

onMounted(async () => {
  try {
    const directto = sessionStorage.getItem("returnTo");
    returnTo.value = directto;
    
    loadingItem.value = true;
    const saleItemResponse = await fetcher.saleItems.get(route.params.id, "v2");
    item.value = saleItemResponse;

    loadingBrands.value = true;
    const brandResponse = await fetcher.brands.get();
    brands.value = brandResponse;

    loadingItem.value = false;
    loadingBrands.value = false;

    item.value.brand = brands.value.find(
      (brand) => brand.name === item.value.brandName
    );
    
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

const handleSave = async (payload) => {
  saving.value = true;
  try {
    if (payload.quantity === null) {
      payload.quantity = 1;
    }
    const id = item.value.id;

    const formData = new FormData();

    const pickDetail = (src) => ({
      brandId: src?.brand?.id ?? null,
      model: src?.model ?? null,
      description: src?.description ?? null,
      price: src?.price ?? null,
      ramGb: src?.ramGb ?? null,
      screenSizeInch: src?.screenSizeInch ?? null,
      storageGb: src?.storageGb ?? null,
      color: src?.color ?? null,
      quantity: src?.quantity ?? null,
    });

    const initialDetail = pickDetail(item.value);
    const payloadDetail = pickDetail(payload);
    const formChanged = JSON.stringify(initialDetail) !== JSON.stringify(payloadDetail);

    if (formChanged || !Array.isArray(payload.imageInfos) || payload.imageInfos.length === 0) {
      formData.append("saleItem.model", payload.model);
      formData.append("saleItem.brand.id", payload.brand.id);
      formData.append("saleItem.description", payload.description);
      formData.append("saleItem.price", payload.price);
      if (payload.ramGb !== null && payload.ramGb !== undefined) formData.append("saleItem.ramGb", payload.ramGb);
      if (payload.screenSizeInch !== null && payload.screenSizeInch !== undefined) formData.append("saleItem.screenSizeInch", payload.screenSizeInch);
      if (payload.storageGb !== null && payload.storageGb !== undefined) formData.append("saleItem.storageGb", payload.storageGb);
      if (payload.color) formData.append("saleItem.color", payload.color);
      if (payload.quantity !== null && payload.quantity !== undefined) formData.append("saleItem.quantity", payload.quantity);
    }

    if (Array.isArray(payload.imageInfos) && payload.imageInfos.length > 0) {
      const nonDeletedImages = payload.imageInfos.filter(img => img.status !== "DELETE");
      const deleteImages = payload.imageInfos.filter(img => img.status === "DELETE");

      const compacted = nonDeletedImages
        .sort((a, b) => (a.imageViewOrder ?? 999) - (b.imageViewOrder ?? 999))
        .map((img, i) => ({ ...img, imageViewOrder: i + 1 }));
      
      const finalImages = [...compacted, ...deleteImages];

      finalImages.forEach((image, index) => {
        formData.append(`imageInfos[${index}].id`, image.id ?? "");
        formData.append(`imageInfos[${index}].fileName`, image.fileName ?? "");
        formData.append(`imageInfos[${index}].imageViewOrder`, image.imageViewOrder);
        formData.append(`imageInfos[${index}].status`, image.status);
        if (image.imageFile) {
          formData.append(`imageInfos[${index}].imageFile`, image.imageFile);
        }
      });
    }

    await fetcher.saleItems.put(id, formData, "v2", userStore.user.accessToken);

    notificationStore.set({ message: "The sale item has been updated.", type: "success" });
    const directto = sessionStorage.getItem("returnTo");
    returnTo.value = directto;
    if (directto) {
      sessionStorage.removeItem("returnTo");
      router.push(directto);
    } else {
      router.push({ name: "sale-items", query: { refresh: 1 } });
    }
  } catch {
    notificationStore.set({ message: "Failed to update sale item", type: "error" });
  } finally {
    saving.value = false;
  }
};

const handleCancel = () => {
  
  if (returnTo.value === "/sale-items/list") {
    sessionStorage.removeItem("returnTo");
    router.push("/sale-items/list");
  }else{
    router.push(`/sale-items/${route.params.id}`);
  }
};

const breadcrumbItems = computed(() => [
  { name: "Home", path: "/", icon: PhHouse, class: "itbms-home-button" },
  { name: "Sale Item", path: "/sale-items", icon: PhShoppingCart, class: "itbms-home-button" },

  item.value
    ? {
        name: item.value.brandName + " " + item.value.model,
        path: `/sale-items/${item.value.id}`,
        class: "itbms-back-button"
      }
    : { name: "...", path: "#" },
  { name: "Edit Sale Item", current: true },
]);
</script>

<template>
  <Breadcrumb :items="breadcrumbItems" />
  <SaleItemForm
    :initialData="{
      brand: item.brand,
      model: item.model,
      description: item.description,
      price: item.price,
      ramGb: item.ramGb,
      storageGb: item.storageGb,
      screenSizeInch: item.screenSizeInch,
      color: item.color,
      quantity: item.quantity,
      saleItemImages: item.saleItemImages,
    }"
    :brands="brands"
    :loadingBrands="loadingBrands"
    :saving="saving"
    :isEdit="true"
    @save="handleSave"
    @cancel="handleCancel"
    v-if="item && !loadingItem"
  />
</template>
