<script setup>
import { ref, onMounted, computed } from "vue";
import { useRouter } from "vue-router";
import BrandTable from "../components/brand/BrandTable.vue";
import ConfirmDialog from "../components/shared/ConfirmDialog.vue";
import { fetcher } from "@/libs";
import { useNotificationStore } from "@/stores";
import Breadcrumb from "../components/shared/Breadcrumb.vue";
import { PhPlus } from "@phosphor-icons/vue";

const router = useRouter();
const notificationStore = useNotificationStore();
const brands = ref([]);
const showConfirmDialog = ref(false);
const deleting = ref(false);
const selectbrand = ref();

const hasSaleItemsDialog = ref(false); 
const warningMessage = ref(""); 

onMounted(async () => {
  await loadBrands();
});

const handleDelete = async (brand) => {
  try {
    const brandById = await fetcher.brands.get(brand.id); 

    const isUsed = brandById.noOfSaleItems > 0;

    if (isUsed) {
      warningMessage.value = `Delete ${brand.name} is not allowed. There are sale items with the ${brand.name} brand.`;
      hasSaleItemsDialog.value = true;
    } else {
        warningMessage.value = `Do you want to delete ${brand.name} brand?`;

      selectbrand.value = brand;
      showConfirmDialog.value = true;
    }
  } catch {
    notificationStore.set({ message: "Failed to check sale items.", type: "error" });
  }
};

const handleDeleteConfirm = async () => {
  deleting.value = true;  
  try {    
    await fetcher.brands.delete(selectbrand.value.id);
    notificationStore.set({ message: "The brand has been deleted.", type: "success" });
    await loadBrands();
    router.push("/brands");
  } catch {
    notificationStore.set({ message: "An error has occurred, the brand does not exist.", type: "error" });
  } finally {
    deleting.value = false;
    showConfirmDialog.value = false;
  }
};

const handleDeleteCancel = () => {
  showConfirmDialog.value = false;
};

const loadBrands = async () => {
  try {
    const response = await fetcher.brands.get();
    brands.value = response;
  } catch {
    notificationStore.set({ message: "Failed to load brands", type: "error" });
  }
};

const handleWarningClose = () => {
  hasSaleItemsDialog.value = false;
};

const handleEdit = (brand) => {
  selectbrand.value = brand;
  router.push(`/brands/${brand.id}`);
};

const breadcrumbItems = computed(() => [
  { name: "Home", path: "/", class: "home" },
  { name: "Sale Items List", path: "/sale-items/list", class: "Itbms-item-list" },
  { name: "Brand List", path: "", class: "itbms-manage-brand" }
]);
</script>

<template>
  <div class="flex justify-between"> 
    <div class="flex justify-center items-center">
      <Breadcrumb :items="breadcrumbItems" />
    </div>
  </div>

  <div class="pt-4">
    <div class="flex items-center">
      <h1 class="text-2xl font-bold mb-4">Brand List</h1>
      <RouterLink
        to="/brands/add"
        class="itbms-add-button border btn btn-outline btn-error ml-auto"
      >
        <PhPlus />
        Add Brand
      </RouterLink>
    </div>
  </div>

  <div class="pt-4">
    <BrandTable 
      :items="brands"
      @edit="handleEdit"
      @delete="handleDelete"
    />

    <ConfirmDialog
      :show="showConfirmDialog"
      :message="warningMessage"
      :title="'Delete Confirmation'"
      confirmText="Confirm"
      cancelText="Cancel"
      @confirm="handleDeleteConfirm"
      @cancel="handleDeleteCancel"
    />

    <ConfirmDialog
      :show="hasSaleItemsDialog"
      :message="warningMessage"
      :title="'Cannot Delete Brand'"
      :confirmText="null"
      cancelText="Cancel"
      @cancel="handleWarningClose"
    />
  </div>
</template>