import { ref } from "vue";
import { defineStore } from "pinia";

export const useFilterStore = defineStore("filter", () => {
  const SESSION_STORAGE_KEY = "filter-store";

  const savedFilter = sessionStorage.getItem(SESSION_STORAGE_KEY);
  
  const initialFilter = savedFilter ? JSON.parse(savedFilter) : {
    brandFilter: [],
    priceFilter: null, 
    storageFilter: [], 
    page: 1, 
    pageSize: 10,
    sortField: null,
    sortDirection: null,
    searchKeyword: "",
  };

  const filter = ref(initialFilter);

  function setFilter(newFilter) {
    filter.value = newFilter;
    sessionStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(newFilter));
  }

  function updatePriceFilter(priceFilter) {
    filter.value.priceFilter = priceFilter;
    sessionStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(filter.value));
  }

  function updateStorageFilter(storageFilter) {
    filter.value.storageFilter = storageFilter;
    sessionStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(filter.value));
  }

  function updateSearchKeyword(keyword) {
    filter.value.searchKeyword = keyword;
    filter.value.page = 1; // Reset to first page when searching
    sessionStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(filter.value));
  }

  function clearSearch() {
    filter.value.searchKeyword = "";
    filter.value.page = 1;
    sessionStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(filter.value));
  }

  return { 
    filter, 
    setFilter, 
    updatePriceFilter, 
    updateStorageFilter, 
    updateSearchKeyword,
    clearSearch
  };
});
