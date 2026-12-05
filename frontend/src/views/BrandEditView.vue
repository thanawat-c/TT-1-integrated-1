<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useNotificationStore } from "../stores";
import { fetcher } from "@/libs";
import Breadcrumb from "../components/shared/Breadcrumb.vue";
import BrandForm from "../components/brand/BrandForm.vue";

const route = useRoute();
const router = useRouter();
const notificationStore = useNotificationStore();

const loadingBrands = ref(false);
const saving = ref(false);
const brand = ref(null);

onMounted(async () => {
  try {
    loadingBrands.value = true;
    const brandResponse = await fetcher.brands.get(route.params.id);
    brand.value = brandResponse;
    loadingBrands.value = false;

  } catch (error) {
    loadingBrands.value = false;
    if (error.status === 404) {
      notificationStore.set({
        message: "The brand does not exist.",
        type: "error",
      });
      router.push({ name: "brands-list" });
    } else {
      notificationStore.set({
        message: "Failed to fetch brand.",
        type: "error",
      });
    }
  }
});

const handleSave = async (payload) => {
  saving.value = true;
  try {
    const id = brand.value.id;
    payload.id = id;
    await fetcher.brands.put(id, payload);
    notificationStore.set({
      message: "The brand has been updated.",
      type: "success",
    });
    router.push("/brands");
  } catch {
    notificationStore.set({
      message: "Failed to update brand",
      type: "error",
    });
  } finally {
    saving.value = false;
  }
};

const handleCancel = () => {
  router.push("/brands");
};

const breadcrumbItems = computed(() => [
  { name: "Home", path: "/", class: "home" },
  {
    name: "Sale Items List",
    path: "/sale-items/list",
    class: "Itbms-item-list",
  },
  { name: "Brand List", path: "/brands", class: "itbms-manage-brand" },
  { name: brand.value ? brand.value.name : "New Brand", path: "", class: "" },
]);

const initialData = computed(() => {
  if (!brand.value) return null;
  return {
    name: brand.value.name,
    url: brand.value.websiteUrl,
    active: brand.value.isActive,
    country: brand.value.countryOfOrigin,
  };
});
</script>

<template>
  <div>
    <div class="pt-4">
    <Breadcrumb :items="breadcrumbItems" />
  </div>
    <div class="pt-20">
    <BrandForm
      v-if="initialData"
      :initialData="initialData"
      :saving="saving"
      :isEdit="true"
      @save="handleSave"
      @cancel="handleCancel"
    />
  </div>
  </div>
</template>
