<script setup>
import { formatter } from "@/utils";
import { PhPencilSimple, PhTrash } from "@phosphor-icons/vue";

defineProps({
  items: {
    type: Array,
    required: true,
  },
});

defineEmits(["edit", "delete"]);
</script>

<template>
  <div class="overflow-x-auto">
    <table class="table min-w-full">
      <thead class="bg-gray-100">
        <tr>
          <th class="px-6 py-3">ID</th>
          <th class="px-6 py-3">Name</th>
          <th class="px-6 py-3">Action</th>
        </tr>
      </thead>
      <tbody v-if="items.length > 0">
        <tr
          v-for="brand in items"
          :key="brand.id"
          class="itbms-row hover:bg-base-300"
        >
          <td class="itbms-id px-4 py-2">
            {{ brand.id }}
          </td>
          <td class="itbms-name px-4 py-2">
            {{ formatter.displayOrDash(brand.name) }}
          </td>
          <td class="px-4 py-2">
            <div class="inline-flex space-x-2">
              <button
                class="itbms-edit-button btn btn-soft btn-info btn-square"
                @click="$emit('edit', brand)"
              >
                <PhPencilSimple :size="18" />
              </button>
              <button
                class="itbms-delete-button btn btn-soft btn-error btn-square"
                @click="$emit('delete', brand)"
              >
                <PhTrash :size="18" />
              </button>
            </div>
          </td>
        </tr>
      </tbody>
      <tbody v-else>
        <tr>
          <td colspan="3" class="text-center py-4 text-gray-500">
            No data available
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
