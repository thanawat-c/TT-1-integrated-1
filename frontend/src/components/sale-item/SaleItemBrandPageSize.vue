<script setup>
defineProps({
  pageSize: {
    type: Number,
    required: true,
  },
});

const emit = defineEmits(["size-change"]);
</script>

<template>
  <div class="my-4">
    <label class="hidden md:inline mr-2 text-base-content">Show:</label>
    <select
      :value="pageSize"
      @change="emit('size-change', $event.target.value)"
      class="itbms-page-size select select-sm w-16 text-base-content"
    >
      <option :value="5">5</option>
      <option :value="10">10</option>
      <option :value="20">20</option>
    </select>
  </div>
</template>
