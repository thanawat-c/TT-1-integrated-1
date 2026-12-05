<script setup>
defineProps({
  message: {
    type: String,
    required: true,
  },
});
</script>

<template>
  <p v-if="message" class="itbms-message text-red-500 text-sm ml-2">
    {{ message }}
  </p>
</template>
