<script setup>
defineProps({
  items: {
    type: Array,
    required: true,
  },
});
</script>

<template>
  <div class="breadcrumbs">
    <ul>
      <li
        v-for="(item, index) in items"
        :key="index"
        :class="item.class != null ? item.class : ''"
        class="flex items-center gap-2 text-base-content"
      >
        <component :is="item.icon" />
        <router-link
          :to="item.path"
          :class="[
            item.class != null ? item.class : '',
            index === items.length - 1
              ? 'text-base-content/80 pointer-events-auto'
              : '',
          ]"
          v-if="item.path"
        >
          {{ item.name }}
        </router-link>
        <span class="text-base-content/80 pointer-events-auto" v-else>{{  item.name }}</span>
      </li>
    </ul>
  </div>
</template>
