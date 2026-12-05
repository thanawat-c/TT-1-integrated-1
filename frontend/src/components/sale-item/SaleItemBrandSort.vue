<script setup>
import {
  PhFunnelSimpleX,
  PhSortAscending,
  PhSortDescending,
} from "@phosphor-icons/vue";

defineProps({
  sortField: {
    type: String,
    required: true,
  },
  sortDirection: {
    type: String,
    required: true,
  },
});

const emit = defineEmits(["sort-change"]);
</script>

<template>
  <div class="dropdown dropdown-end">
    <button class="btn btn-sm btn-outline">
      <PhSortAscending size="16" />
      Sort
    </button>
    <ul tabindex="0" class="dropdown-content menu p-2 shadow bg-base-100 rounded-box w-52">
      <li>
        <button
          class="flex items-center gap-2"
          :class="{ 'bg-primary text-primary-content': !sortField || sortField === 'createdOn' }"
          @click="emit('sort-change', 'createdOn', 'asc')"
        >
          <PhFunnelSimpleX size="16" />
          <span>Default (Created Date)</span>
        </button>
      </li>
      
      <li>
        <button
          class="flex items-center gap-2"
          :class="{ 'bg-primary text-primary-content': sortField === 'brandName' && sortDirection === 'asc' }"
          @click="emit('sort-change', 'brandName', 'asc')"
        >
          <PhSortAscending size="16" />
          <span>Brand Name (A-Z)</span>
        </button>
      </li>
      <li>
        <button
          class="flex items-center gap-2"
          :class="{ 'bg-primary text-primary-content': sortField === 'brandName' && sortDirection === 'desc' }"
          @click="emit('sort-change', 'brandName', 'desc')"
        >
          <PhSortDescending size="16" />
          <span>Brand Name (Z-A)</span>
        </button>
      </li>
      
      <li>
        <button
          class="flex items-center gap-2"
          :class="{ 'bg-primary text-primary-content': sortField === 'price' && sortDirection === 'asc' }"
          @click="emit('sort-change', 'price', 'asc')"
        >
          <PhSortAscending size="16" />
          <span>Price (Low to High)</span>
        </button>
      </li>
      <li>
        <button
          class="flex items-center gap-2"
          :class="{ 'bg-primary text-primary-content': sortField === 'price' && sortDirection === 'desc' }"
          @click="emit('sort-change', 'price', 'desc')"
        >
          <PhSortDescending size="16" />
          <span>Price (High to Low)</span>
        </button>
      </li>
      
      <li>
        <button
          class="flex items-center gap-2"
          :class="{ 'bg-primary text-primary-content': sortField === 'storageGb' && sortDirection === 'asc' }"
          @click="emit('sort-change', 'storageGb', 'asc')"
        >
          <PhSortAscending size="16" />
          <span>Storage (Low-High)</span>
        </button>
      </li>
      <li>
        <button
          class="flex items-center gap-2"
          :class="{ 'bg-primary text-primary-content': sortField === 'storageGb' && sortDirection === 'desc' }"
          @click="emit('sort-change', 'storageGb', 'desc')"
        >
          <PhSortDescending size="16" />
          <span>Storage (High-Low)</span>
        </button>
      </li>
    </ul>
  </div>
</template>
