<script setup>
import { v } from "@/libs";
import { reactive, watch, toRaw, ref, computed } from "vue";
import FieldErrorMessage from "@/components/shared/FieldErrorMessage.vue";
import ImageUploader from "@/components/sale-item/ImageUploader.vue";

const props = defineProps({
  initialData: {
    type: Object,
    required: false,
  },
  brands: {
    type: Array,
    required: true,
  },
  loadingBrands: {
    type: Boolean,
    required: true,
  },
  saving: {
    type: Boolean,
    required: true,
  },
  isEdit: {
    type: Boolean,
    required: true,
  },
});

const emit = defineEmits(["save", "cancel"]);

const form = reactive(
  props.initialData
    ? { ...props.initialData }
    : {
        brand: {
          id: null,
          name: null,
        },
        model: null,
        price: null,
        description: null,
        ramGb: null,
        screenSizeInch: null,
        storageGb: null,
        color: null,
        quantity: null,
      }
);

const images = ref([]);
const imageUploaderRef = ref(null);

const formSchema = v.object({
  brand: v
    .object({
      id: v.number().required("Brand must be selected."),
      name: v.string().required().minLength(1).maxLength(30),
    })
    .required("Brand must be selected."),
  model: v
    .string()
    .required("Model is required")
    .minLength(1, "Model must be 1-60 characters long.")
    .maxLength(60, "Model must be 1-60 characters long."),
  description: v
    .string()
    .required("Description is required")
    .minLength(1, "Description must be 1-16,384 characters long.")
    .maxLength(16384, "Description must be 1-16,384 characters long."),
  price: v.number().required().min(0, "Price must be non-negative integer."),
  ramGb: v
    .number()
    .min(1, "RAM size must be positive integer or not specified."),
  screenSizeInch: v
    .number()
    .min(
      0.01,
      "Screen size must be positive number with at most 2 decimal points or not specified."
    )
    .maxDecimalPlaces(
      2,
      "Screen size must be positive number with at most 2 decimal points or not specified."
    ),
  storageGb: v
    .number()
    .min(1, "Storage size must be positive integer or not specified."),
  color: v
    .string()
    .maxLength(40, "Color must be 1-40 characters long or not specified."),
  quantity: v.number().min(0, "Quantity must be non-negative integer."),
});

const errorsMassge = ref({});

watch(
  form,
  (val) => {
    const formData = { ...val };

    for (const key in formData) {
      if (formData[key] === "") {
        const field = formSchema.getField(key);
        formData[key] = field?.isRequired() ? "" : null;
      }
    }

    errorsMassge.value = formSchema.validate(toRaw(formData)) || {};
  },
  { deep: true, immediate: true }
);

const handleSave = () => {
  let imageData;
  
  if (props.isEdit) {
    imageData = imageUploaderRef.value?.getImageDataWithStatus() || [];
    
    emit("save", {
      ...toRaw(form),
      imageInfos: imageData,
    });
  } else {
    imageData = imageUploaderRef.value?.getImageData() || [];
    emit("save", {
      ...toRaw(form),
      images: imageData,
    });
  }
};

const handleBlur = (field) => {
  form[field] = form[field]?.trim();
};
    const hasRealImageChanges = computed(() => {
  if (!props.isEdit || !imageUploaderRef.value) return false;
  
  const currentImages = imageUploaderRef.value.getImageDataWithStatus();
  const initialImages = props.initialData?.saleItemImages || [];
  
      const hasDeletedImages = currentImages.some(img => img.status === "DELETE");
  
      const hasMovedImages = currentImages.some(img => img.status === "MOVE");
  
      const hasNewImages = currentImages.some(img => img.status === "NEW");
  
      const currentImageCount = currentImages.filter(img => img.status !== "DELETE").length;
  const initialImageCount = initialImages.length;
  const imageCountChanged = currentImageCount !== initialImageCount;
  
  return hasDeletedImages || hasMovedImages || hasNewImages || imageCountChanged;
});

    const isSaveDisabled = computed(() => {
  if (Object.keys(errorsMassge.value).length > 0 || props.saving) return true;

  if (props.isEdit) {
    const formUnchanged = JSON.stringify(toRaw(form)) === JSON.stringify(props.initialData);
    const noImageChanges = !hasRealImageChanges.value;
    return formUnchanged && noImageChanges;
  }

  return false;
});

const handleImagesChanged = () => {
};
</script>
<template>
  <form
    @submit.prevent="handleSave"
    class="bg-white p-10 rounded-3xl shadow-lg flex flex-col gap-10 border border-gray-100"
  >
    <div class="grid grid-cols-1 lg:grid-cols-2 gap-10">
      <!-- Image Uploader -->
      <div>
        <ImageUploader
          ref="imageUploaderRef"
          :initial-images="props.initialData?.saleItemImages || []"
          :sale-item-id="props.initialData?.id"
          @update:images="images = $event"
          @images-changed="handleImagesChanged"
        />
      </div>

      <!-- Form Fields -->
      <div class="flex flex-col gap-5">
        <!-- Brand -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">Brand</label>
          <select
            v-model="form.brand"
            class="select input-bordered text-gray-800"
            :disabled="loadingBrands"
            required
          >
            <option value="" disabled selected>Select a brand</option>
            <option v-for="brand in brands" :key="brand.id" :value="brand">
              {{ brand.name }}
            </option>
          </select>
          <FieldErrorMessage :message="errorsMassge.brand?.id" v-if="errorsMassge.brand?.id" />
        </div>

        <!-- Model -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">Model</label>
          <input
            v-model="form.model"
            class="input input-bordered text-gray-800"
            required
            @blur="handleBlur('model')"
          />
          <FieldErrorMessage :message="errorsMassge.model" v-if="errorsMassge.model" />
        </div>

        <!-- Price -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">Price (฿)</label>
          <input
            v-model="form.price"
            type="number"
            min="0"
            step="any"
            class="input input-bordered text-gray-800"
            required
          />
          <FieldErrorMessage :message="errorsMassge.price" v-if="errorsMassge.price" />
        </div>

        <!-- Description -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">Description</label>
          <textarea
            v-model="form.description"
            class="textarea textarea-bordered text-gray-800"
            required
            @blur="handleBlur('description')"
          />
          <FieldErrorMessage :message="errorsMassge.description" v-if="errorsMassge.description" />
        </div>

        <!-- RAM -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">RAM (GB)</label>
          <input
            v-model="form.ramGb"
            type="number"
            min="0"
            step="any"
            class="input input-bordered text-gray-800"
          />
          <FieldErrorMessage :message="errorsMassge.ramGb" v-if="errorsMassge.ramGb" />
        </div>

        <!-- Screen Size -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">Screen Size (Inches)</label>
          <input
            v-model="form.screenSizeInch"
            type="number"
            min="0"
            step="any"
            class="input input-bordered text-gray-800"
          />
          <FieldErrorMessage :message="errorsMassge.screenSizeInch" v-if="errorsMassge.screenSizeInch" />
        </div>

        <!-- Storage -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">Storage (GB)</label>
          <input
            v-model="form.storageGb"
            type="number"
            min="0"
            step="any"
            class="input input-bordered text-gray-800"
          />
          <FieldErrorMessage :message="errorsMassge.storageGb" v-if="errorsMassge.storageGb" />
        </div>

        <!-- Color -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">Color</label>
          <input
            v-model="form.color"
            class="input input-bordered text-gray-800"
            @blur="handleBlur('color')"
          />
          <FieldErrorMessage :message="errorsMassge.color" v-if="errorsMassge.color" />
        </div>

        <!-- Quantity -->
        <div class="flex flex-col gap-2">
          <label class="font-semibold text-gray-800">Quantity</label>
          <input
            v-model="form.quantity"
            type="number"
            class="input input-bordered text-gray-800"
          />
          <FieldErrorMessage :message="errorsMassge.quantity" v-if="errorsMassge.quantity" />
        </div>
      </div>
    </div>

    <!-- Buttons -->
    <div class="flex gap-4 justify-end mt-8">
      <button
        type="submit"
        class="btn btn-primary px-6 py-2 rounded-xl font-semibold text-white hover:bg-indigo-700 transition disabled:opacity-50"
        :disabled="isSaveDisabled"
      >
        {{ isEdit ? "Update Item" : "Add Item" }}
      </button>
      <button
        type="button"
        class="btn btn-outline btn-secondary px-6 py-2 rounded-xl font-semibold hover:bg-gray-100 transition"
        @click="$emit('cancel')"
      >
        Cancel
      </button>
    </div>
  </form>
</template>
