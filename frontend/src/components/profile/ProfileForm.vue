<script setup>
import { reactive, watch, computed } from "vue";
import FieldErrorMessage from "../shared/FieldErrorMessage.vue";
import { v } from "@/libs";

const emit = defineEmits(["startEdit", "save", "cancel"]);

const props = defineProps({
  initialData: {
    type: Object,
    required: false,
  },
  saving: {
    type: Boolean,
    required: true,
  },
  isEdit: {
    type: Boolean,
    required: true,
  },
  isLoading: {
    type: Boolean,
    required: true,
  },
});

const form = reactive({
  id: null,
  userType: "BUYER",
  nickName: "",
  fullName: "",
  email: "",
  password: "",
  phoneNumber: "",
  bankAccount: "",
  bankName: "",
  nationalId: "",
  idProvided: false,
  cardPhotoFront: null,
  cardPhotoBack: null,
  ...props.initialData,
});

const errors = reactive({});

const validators = {
  nickName: v.string().required().nonEmpty().minLength(4).maxLength(40),
  fullName: v.string().required().nonEmpty().minLength(4).maxLength(40),
};

const validateField = (field) => {
  if (validators[field]) {
    const error = validators[field].validate(form[field]);
    if (error) errors[field] = error;
    else delete errors[field];
  }
};

watch(
  form,
  () => {
    Object.keys(validators).forEach((field) => validateField(field));
  },
  { deep: true, immediate: true }
);

const canEditField = (field) => {
  if (!props.isEdit) return false;
  if (field === "nickName" || field === "fullName") return true;
  return false;
};

const handleSave = () => {
  if (!props.isEdit) return;
  const payload = {
    nickName: form.nickName,
    fullName: form.fullName,
    userType: form.userType,
    id: form.id,
  };
  emit("save", payload);
};

watch(
  () => props.initialData,
  (newData) => {
    if (newData) Object.assign(form, newData);
  },
  { immediate: true }
);

function maskNumber(num, showLastDigits = 4) {
  if (!num) return "";
  const len = num.length;
  if (len <= showLastDigits) return "x".repeat(len);
  return (
    "x".repeat(len - showLastDigits - 1) + num.slice(-showLastDigits, -1) + "x"
  );
}

const isModified = computed(() => {
  if (!props.initialData) return false;
  return (
    form.nickName !== props.initialData.nickName ||
    form.fullName !== props.initialData.fullName
  );
});

const isSaveDisabled = computed(
  () => Object.keys(errors).length > 0 || props.saving || !isModified.value
);

const handleBlur = (field) => {
  form[field] = form[field]?.trim();
};
</script>

<template>
  <form @submit.prevent="handleSave">
    <div
      class="max-w-4xl mx-auto mt-8 p-6 bg-white rounded-2xl shadow-lg border"
    >
      <div class="flex items-center justify-between mb-4">
        <h2 class="text-2xl font-bold text-gray-800">
          {{ props.isEdit ? "Edit Profile" : "Profile" }}
        </h2>
        <div>
          <button
            v-if="!props.isEdit"
            @click="$emit('startEdit')"
            class="px-4 py-2 rounded-md bg-blue-600 text-white hover:bg-blue-700"
          >
            Edit Profile
          </button>
          <div v-else class="space-x-2">
            <button
              type="submit"
              :disabled="isSaveDisabled"
              class="px-4 py-2 rounded-md bg-green-600 text-white disabled:opacity-60"
            >
              {{ props.saving ? "Saving..." : "Save" }}
            </button>
            <button
              type="button"
              @click="$emit('cancel')"
              class="px-4 py-2 rounded-md bg-gray-200"
            >
              Cancel
            </button>
          </div>
        </div>
      </div>

      <div v-if="isLoading" class="text-center py-12 text-gray-500">
        Loading...
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div class="flex flex-col items-center md:items-start md:col-span-1">
          <div
            class="w-28 h-28 rounded-full bg-gray-100 flex items-center justify-center text-xl font-medium text-gray-500"
          >
            {{ form.nickName.charAt(0).toUpperCase() }}
          </div>
          <div>
            <div class="flex items-baseline space-x-1">
              <div class="mt-2 text-sm text-gray-600">Email</div>
              <label class="block text-sm text-gray-400"> (read-only)</label>
            </div>
            <div class="mt-1 font-medium">{{ form.email }}</div>
          </div>
          <div>
            <div class="flex items-baseline space-x-1">
              <div class="mt-2 text-sm text-gray-600">UserType</div>
              <label class="block text-sm text-gray-400"> (read-only)</label>
            </div>
            <div class="mt-1 font-medium">{{ form.userType }}</div>
          </div>
        </div>

        <div class="md:col-span-2">
          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label class="block text-sm text-gray-600">Nickname</label>
              <input
                v-model="form.nickName"
                :readonly="!canEditField('nickName')"
                class="mt-1 w-full px-3 py-2 border rounded-md"
                @blur="handleBlur('nickName')"
              />
              <FieldErrorMessage
                v-if="errors.nickName"
                :message="errors.nickName"
              />
            </div>

            <div>
              <label class="block text-sm text-gray-600">Full name</label>
              <input
                v-model="form.fullName"
                :readonly="!canEditField('fullName')"
                class="mt-1 w-full px-3 py-2 border rounded-md"
                @blur="handleBlur('fullName')"
              />
              <FieldErrorMessage
                v-if="errors.fullName"
                :message="errors.fullName"
              />
            </div>

            <div v-if="form.userType === 'SELLER'">
              <div class="flex items-baseline space-x-1">
                <label class="block text-sm text-gray-600">Phone number</label>
                <label class="block text-sm text-gray-400"> (read-only)</label>
              </div>
              <input
                :value="maskNumber(form.phoneNumber) || 'Provided'"
                readonly
                class="mt-1 w-full px-3 py-2 border rounded-md bg-gray-50"
              />
            </div>

            <div v-if="form.userType === 'SELLER'" class="sm:col-span-2">
              <div class="flex items-baseline space-x-1">
                <label class="block text-sm text-gray-600">Bank account</label>
                <label class="block text-sm text-gray-400"> (read-only)</label>
              </div>
              <input
                :value="maskNumber(form.bankAccount)"
                readonly
                class="mt-1 w-full px-3 py-2 border rounded-md bg-gray-50"
              />
            </div>

            <div v-if="form.userType === 'SELLER'">
              <div class="flex items-baseline space-x-1">
                <label class="block text-sm text-gray-600">Bank name</label>
                <label class="block text-sm text-gray-400"> (read-only)</label>
              </div>
              <input
                :value="form.bankName || 'Provided'"
                readonly
                class="mt-1 w-full px-3 py-2 border rounded-md bg-gray-50"
              />
            </div>
          </div>

          <div class="mt-6 border-t pt-4 text-sm text-gray-600">
            <strong>Notes:</strong>
            <ul class="list-disc ml-5 mt-2 text-gray-500">
              <li>Only nickname and fullname are editable.</li>
              <li v-if="form.userType === 'BUYER'">
                Email and UserType are read-only.
              </li>
              <li v-if="form.userType === 'SELLER'">
                Email , UserType , Phone number , Bank account and Bank name are
                read-only.
              </li>
              <li>Save button enabled only when mandatory fields valid.</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </form>
</template>
