<script setup>
import { ref, onMounted } from "vue";
import { useRouter } from "vue-router";
import Breadcrumb from "../components/shared/Breadcrumb.vue";
import { useNotificationStore } from "../stores";
import { fetcher } from "@/libs";
import BrandForm from "@/components/brand/BrandForm.vue";

const router = useRouter();
const notificationStore = useNotificationStore();

const brands = ref([]);
const loadingBrands = ref(false);
const saving = ref(false);

const handleSave = async (payload) => {
  saving.value = true;
  try {
    await fetcher.brands.post(payload);
    notificationStore.set({
      message: "The brand has been added.",
      type: "success",
    });
    router.push("/brands");
  } catch {
    notificationStore.set({
      message: "The brand could not be added.",
      type: "error",
    });
  } finally {
    saving.value = false;
  }
};

const handleCancel = () => {
  router.push("/brands");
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
  { name: "Home", path: "/", class: "home" },
  {
    name: "Sale Items List",
    path: "/sale-items/list",
    class: "Itbms-item-list",
  },
  { name: "Brand List", path: "/brands", class: "itbms-manage-brand" },
  { name: "New Brand", path: "", class: "new-brand" },
];
</script>

<template>
  <div>
    <div class="pt-4">
      <Breadcrumb :items="breadcrumbItems" />
    </div>
    <div class="pt-20">
      <BrandForm
        :brands="brands"
        :loadingBrands="loadingBrands"
        :saving="saving"
        :isEdit="false"
        @save="handleSave"
        @cancel="handleCancel"
      />
    </div>
  </div>
</template>
