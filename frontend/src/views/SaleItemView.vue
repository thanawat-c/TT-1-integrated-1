<script setup>
import { ref, watch, onMounted, computed } from "vue";
import { fetcher } from "@/libs";
import { useNotificationStore } from "@/stores";
import { useFilterStore } from "@/stores";
import { PhHouse, PhPlus, PhShoppingCart } from "@phosphor-icons/vue";
import Breadcrumb from "@/components/shared/Breadcrumb.vue";
import SaleItemGallery from "@/components/sale-item/SaleItemGallery.vue";
import Pagination from "@/components/shared/Pagination.vue";
import SaleItemBrandSort from "@/components/sale-item/SaleItemBrandSort.vue";
import SaleItemBrandFilter from "@/components/sale-item/SaleItemBrandFilter.vue";
import SaleItemBrandPageSize from "@/components/sale-item/SaleItemBrandPageSize.vue";
import SaleItemPriceFilter from "@/components/sale-item/SaleItemPriceFilter.vue";
import SaleItemStorageFilter from "@/components/sale-item/SaleItemStorageFilter.vue";
import { SALE_ITEMS_CHANNEL } from "@/constants";
import { useUserStore } from "@/stores/user";

const notificationStore = useNotificationStore();
const filterStore = useFilterStore();
const userStore = useUserStore();

const items = ref([]);
const allBrands = ref([]);
const allStorageSizes = ref([]);
const totalPages = ref(1);

const channel = new BroadcastChannel(SALE_ITEMS_CHANNEL.NAME);

onMounted(() => {
  channel.onmessage = (event) => {
    if (
      event.data === SALE_ITEMS_CHANNEL.MESSAGE.ADD ||
      event.data === SALE_ITEMS_CHANNEL.MESSAGE.DELETE
    ) {
      fetchSaleItems();
    }
  };

  fetchSaleItems();
  fetchBrands();
  fetchStorageSizes();
});

const fetchSaleItems = async () => {
  try {
    const url = new URLSearchParams();
    url.append("page", (filterStore.filter.page - 1).toString());
    url.append("size", filterStore.filter.pageSize.toString());

    if (filterStore.filter.sortField && filterStore.filter.sortDirection) {
      url.append("sortField", filterStore.filter.sortField);
      url.append("sortDirection", filterStore.filter.sortDirection);
    }

    if (filterStore.filter.searchKeyword && filterStore.filter.searchKeyword.trim()) {
      url.append("searchKeyword", filterStore.filter.searchKeyword.trim());
    }

    if (
      filterStore.filter.brandFilter &&
      filterStore.filter.brandFilter.length > 0
    ) {
      filterStore.filter.brandFilter.forEach((brand) =>
        url.append("filterBrands", brand)
      );
    }

    if (filterStore.filter.priceFilter) {
      if (filterStore.filter.priceFilter.min !== null) {
        url.append(
          "filterPriceLower",
          filterStore.filter.priceFilter.min.toString()
        );
      }
      if (filterStore.filter.priceFilter.max !== null) {
        url.append(
          "filterPriceUpper",
          filterStore.filter.priceFilter.max.toString()
        );
      }
    }

    if (
      filterStore.filter.storageFilter &&
      filterStore.filter.storageFilter.length > 0
    ) {
      filterStore.filter.storageFilter.forEach((storage) => {
        if (storage === null || storage === "Not specified") {
          url.append("filterStorages", "null");
        } else {
          url.append("filterStorages", storage.toString());
        }
      });
    }

    const finalUrl = url.toString();
    const response = await fetcher.saleItems.getPaginated(finalUrl);
    items.value = response.content;
    totalPages.value = response.totalPages;
  } catch (error) {
    notificationStore.set({
      message: `Failed to fetch sale items. (${error.message})`,
      type: "error",
    });
  }
};

const fetchBrands = async () => {
  try {
    const response = await fetcher.brands.get();
    allBrands.value = response
      .map((brand) => brand.name)
      .sort((a, b) => a.localeCompare(b));
  } catch (error) {
    notificationStore.set({
      message: `Failed to fetch brands. (${error.message})`,
      type: "error",
    });
  }
};

const fetchStorageSizes = async () => {
  try {
    const response = await fetcher.saleItems.getStorageSizes();
    allStorageSizes.value = response;
  } catch (error) {
    console.error("Error fetching storage sizes:", error);
  }
};

watch(
  () => filterStore.filter,
  () => {
    fetchSaleItems();
  }
);

watch(
  () => filterStore.filter.priceFilter,
  () => {
    filterStore.setFilter({ ...filterStore.filter, page: 1 });
    fetchSaleItems();
  }
);

watch(
  () => filterStore.filter.storageFilter,
  () => {
    filterStore.setFilter({ ...filterStore.filter, page: 1 });
    fetchSaleItems();
  }
);

watch(
  () => filterStore.filter.searchKeyword,
  () => {
    filterStore.setFilter({ ...filterStore.filter, page: 1 });
    fetchSaleItems();
  }
);

function onPageChange(newPage) {
  filterStore.setFilter({ ...filterStore.filter, page: newPage });
}

function onSortChange(field, direction) {
  filterStore.setFilter({
    ...filterStore.filter,
    sortField: field,
    sortDirection: direction,
    page: 1,
  });
}

function onFilterChange(brands) {
  filterStore.setFilter({
    ...filterStore.filter,
    brandFilter: brands,
    page: 1,
  });
}

function onSizeChange(newSize) {
  filterStore.setFilter({
    ...filterStore.filter,
    pageSize: Number(newSize),
    page: 1,
  });
}

function onPriceFilterChange(priceRange) {
  filterStore.updatePriceFilter(priceRange);
}

function onStorageFilterChange(storageSizes) {
  filterStore.updateStorageFilter(storageSizes);
}

function clearAllFilters() {
  filterStore.setFilter({
    page: 1,
    pageSize: filterStore.filter.pageSize,
    sortField: "createdOn",
    sortDirection: "asc",
    brandFilter: [],
    priceFilter: null,
    storageFilter: [],
    searchKeyword: "",
  });
}

const hasActiveFilters = computed(() => {
  return (
    filterStore.filter.brandFilter.length > 0 ||
    filterStore.filter.priceFilter !== null ||
    filterStore.filter.storageFilter.length > 0 ||
    (filterStore.filter.searchKeyword && filterStore.filter.searchKeyword.trim())
  );
});

const breadcrumbItems = [
  { name: "Home", path: "/", icon: PhHouse },
  { name: "Sale Item", icon: PhShoppingCart, path: "/sale-items" },
];

const handleAddClick = () => {
  sessionStorage.setItem("returnTo", "/sale-items");
};

const isSeller = computed(() => userStore.user.userType === "SELLER");
</script>

<template>
  <Breadcrumb :items="breadcrumbItems" />

  <div class="flex w-full justify-between items-center mb-7">
    <h1 class="hidden lg:block text-3xl font-bold text-base-content">
      Sale Items
    </h1>
    <div class="flex items-center gap-x-4 gap-y-1 flex-wrap mt-5">
      <SaleItemBrandFilter
        :selectedBrands="filterStore.filter.brandFilter"
        :allBrands="allBrands"
        @filterChange="onFilterChange"
      />
      <SaleItemPriceFilter
        :selectedPriceRange="filterStore.filter.priceFilter"
        @filter-change="onPriceFilterChange"
      />
      <SaleItemStorageFilter
        :selectedStorageSizes="filterStore.filter.storageFilter"
        :allStorageSizes="allStorageSizes"
        @filter-change="onStorageFilterChange"
      />
      <button
        @click="clearAllFilters"
        class="btn btn-sm btn-outline btn-error"
        :disabled="!hasActiveFilters"
        :class="{ 'opacity-50 cursor-not-allowed': !hasActiveFilters }"
      >
        Clear All
      </button>
      <SaleItemBrandPageSize
        :pageSize="filterStore.filter.pageSize"
        @size-change="onSizeChange"
      />
      <SaleItemBrandSort
        :sortField="filterStore.filter.sortField || 'createdOn'"
        :sortDirection="filterStore.filter.sortDirection || 'asc'"
        @sort-change="onSortChange"
      />
    </div>
  </div>
  <RouterLink
    v-if="isSeller"
    to="/sale-items/add"
    @click="handleAddClick"
    class="itbms-sale-item-add btn btn-outline btn-primary mb-5"
  >
    <PhPlus class="mr-1" /> Add Sale Item
  </RouterLink>

  <SaleItemGallery :items="items" :can-purchase="!isSeller" />
  <div class="flex mt-4">
    <Pagination
      :totalPages="totalPages"
      :currentPage="filterStore.filter.page - 1"
      :size="filterStore.filter.pageSize"
      @pageChange="(p) => onPageChange(p + 1)"
      class="mx-auto md:mr-0 md:ml-auto"
    />
  </div>
</template>
