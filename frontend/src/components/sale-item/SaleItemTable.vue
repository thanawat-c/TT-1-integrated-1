<script setup>
import { formatter } from "@/utils";
import { PhPencilSimple, PhTrash } from "@phosphor-icons/vue";

defineProps({
  items: {
    type: Array,
    required: true,
  },
});
const emit = defineEmits(["edit", "delete"]);

const handleAddClick = (item) => {
  sessionStorage.setItem("returnTo", "/sale-items/list");
  emit("edit", item);
};
</script>

<template>
  <div class="overflow-x-auto">
    <table class="min-w-full border-collapse">
      <thead class="bg-gray-100">
        <tr>
          <th class="itbms-id px-8 py-4 text-left font-medium text-gray-700">id</th>
          <th class="itbms-brand px-8 py-4 text-left font-medium text-gray-700">Brand</th>
          <th class="itbms-model px-8 py-4 text-left font-medium text-gray-700">Model</th>
          <th class="itbms-ramGb px-8 py-4 text-left font-medium text-gray-700">RAM</th>
          <th class="itbms-storageGb px-8 py-4 text-left font-medium text-gray-700">Storage</th>
          <th class="itbms-color px-8 py-4 text-left font-medium text-gray-700">Color</th>
          <th class="itbms-price px-8 py-4 text-left font-medium text-gray-700">Price</th>
          <th class="px-8 py-4 text-left font-medium text-gray-700">Action</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="item in items" :key="item.id" class="itbms-row hover:bg-gray-50 border-b border-gray-200">
          <td class="itbms-id px-4 py-2">{{ item.id }}</td>
          <td class="itbms-brand px-4 py-2">
            {{ formatter.displayOrDash(item.brandName) }}
          </td>
          <td class="itbms-model px-4 py-2">
            {{ formatter.displayOrDash(item.model) }}
          </td>
          <td class="itbms-ramGb px-4 py-2">
            {{ formatter.displayOrDash(item.ramGb) }}
          </td>
          <td class="itbms-storageGb px-4 py-2">
            {{ formatter.displayOrDash(item.storageGb) }}
          </td>
          <td class="itbms-color px-4 py-2">
            {{ formatter.displayOrDash(item.color) }}
          </td>
          <td class="itbms-price px-4 py-2">
            {{ formatter.price(item.price) }}
          </td>
          <td class="px-4 py-2">
            <div class="inline-flex justify-center items-center gap-2">
              <button
                @click="handleAddClick(item)"
                class="itbms-edit-button p-2 text-blue-600 bg-blue-50 border border-blue-200 rounded-md hover:bg-blue-100 hover:border-blue-300 transition-colors duration-200"
              >
                <PhPencilSimple :size="18" />
              </button>
              <button
                @click="$emit('delete', item)"
                class="itbms-delete-button p-2 text-red-600 bg-red-50 border border-red-200 rounded-md hover:bg-red-100 hover:border-red-300 transition-colors duration-200"
              >
                <PhTrash :size="18" />
              </button>
            </div>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
