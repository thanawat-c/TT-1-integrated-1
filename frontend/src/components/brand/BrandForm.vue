<script setup>
import { ref, watch, toRaw, computed, reactive } from "vue";
import { v } from "@/libs";
import FieldErrorMessage from "@/components/shared/FieldErrorMessage.vue";

const props = defineProps({
  initialData: {
    type: Object,
    required: false,
  },
  saving: Boolean,
  isEdit: Boolean,
});

const emit = defineEmits(["save", "cancel"]);

const form = reactive(
  props.initialData
    ? { ...props.initialData }
    : {
        name: "",
        url: "",
        active: true,
        country: "",
      }
);

const formSchema = v.object({
  name: v.string().required().minLength(1, "Brand name must be 1-30 characters long.").maxLength(30, "Brand name must be 1-30 characters long."),
  url: v.string().url("Brand URL must be a valid URL or not specified."),
  active: v.boolean(),
  country: v.string().minLength(1, "Brand country of origin must be 1-80 characters long or not specified.").maxLength(80, "Brand country of origin must be 1-80 characters long or not specified."),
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
  const current = toRaw(form);

  const mergedForm = {
    name: current.name.trim(),
    websiteUrl: current.url.trim() === "" ? null : current.url.trim(),
    countryOfOrigin:
      current.country.trim() === "" ? null : current.country.trim(),
    isActive: !!current.active,
  };

  emit("save", mergedForm);
};

const handleBlur = (field) => {
  form[field] = form[field].trim();
};

const isSaveDisabled = computed(() => {
  return (
    Object.keys(errorsMassge.value).length > 0 ||
    props.saving ||
    (props.isEdit &&
      JSON.stringify(toRaw(form)) === JSON.stringify(props.initialData))
  );
});
</script>

<template>
  <form
    @submit.prevent="handleSave"
    class="bg-base-100/10 p-10 rounded-2xl shadow-lg flex flex-col gap-10 border border-base-100/10 max-w-4xl mx-auto"
  >
    <div class="grid grid-cols-1 md:grid-cols-2 gap-10">
      <div class="flex flex-col gap-2">
        <label class="font-medium text-base-content"
          >Brand Name
          <span class="text-error">*</span>
        </label>
        <input
          v-model="form.name"
          class="itbms-name input input-bordered text-base-content"
          required
          @blur="handleBlur('name')"
        />
        <FieldErrorMessage :message="errorsMassge.name" v-if="errorsMassge.name" />
      </div>

      <div class="flex flex-col gap-2">
        <label class="font-medium text-base-content">Website URL</label>
        <input
          v-model="form.url"
          class="itbms-websiteUrl input input-bordered text-base-content"
          @blur="handleBlur('url')"
        />
        <FieldErrorMessage :message="errorsMassge.url" v-if="errorsMassge.url" />
      </div>

      <div class="flex flex-col gap-2">
        <label class="font-medium text-base-content">Country Of Origin</label>
        <input
          v-model="form.country"
          class="itbms-countryOfOrigin input input-bordered text-base-content"
          @blur="handleBlur('country')"
        />
        <FieldErrorMessage :message="errorsMassge.country" v-if="errorsMassge.country" />
      </div>
      <div class="flex flex-col gap-2">
        <label class="font-medium text-base-content">Active</label>
        <input
          v-model="form.active"
          type="checkbox"
          class="itbms-isActive toggle toggle-success self-start"
        />
      </div>
    </div>

    <div class="flex gap-4 justify-end mt-8">
      <button
        type="submit"
        class="itbms-save-button btn btn-primary"
        :class="{ 'btn-disabled': isSaveDisabled }"
        :disabled="isSaveDisabled"
      >
        Save
      </button>

      <button
        type="button"
        class="itbms-cancel-button btn btn-outline btn-secondary"
        @click="$emit('cancel')"
      >
        Cancel
      </button>
    </div>
  </form>
</template>
