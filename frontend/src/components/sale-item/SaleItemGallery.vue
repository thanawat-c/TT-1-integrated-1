<script setup>
import SaleItemCard from "./SaleItemCard.vue";

defineProps({
  items: {
    type: Array,
    required: true,
  },
  canPurchase: {
    type: Boolean,
    default: true,
  },
});

</script>

<template>
    <div
      v-if="items.length === 0"
      class="ltbms-no-item w-full flex justify-center items-center text-2xl font-light py-16 text-gray-300"
    >
      No sale items available
    </div>
    <div v-else class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-5 2xl:grid-cols-5 gap-6">
      <SaleItemCard
        v-for="item in items"
        :key="item.id"
        :item="item"
        :can-purchase="canPurchase"
        class="itbms-row"
      />
    </div>
</template>
