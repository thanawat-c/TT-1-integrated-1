<script setup>
import { reactive, computed } from "vue";
import FieldErrorMessage from "@/components/shared/FieldErrorMessage.vue";

const props = defineProps({
  submitting: {
    type: Boolean,
    default: false,
  },
});

const emit = defineEmits(["submit"]);

const form = reactive({
  currentPassword: "",
  newPassword: "",
  confirmNewPassword: "",
});

const touched = reactive({
  currentPassword: false,
  newPassword: false,
  confirmNewPassword: false,
  form: false,
});

const SPECIAL_CHARS = "!@#$%^&*()_+[]{}|;:',.<>?/`~\"\\-=";

const meetsPasswordPolicy = (value) => {
  if (!value) return false;
  if (value.length < 8 || value.length > 14) return false;

  const hasLower = /[a-z]/.test(value);
  const hasUpper = /[A-Z]/.test(value);
  const hasDigit = /\d/.test(value);
  const hasSpecial = Array.from(value).some((ch) => SPECIAL_CHARS.includes(ch));
  return hasLower && hasUpper && hasDigit && hasSpecial;
};

const validationErrors = computed(() => {
  const errors = {};

  if (!form.currentPassword || form.currentPassword.trim() === "") {
    errors.currentPassword = "Please enter your current password.";
  }

  if (!form.newPassword || form.newPassword.trim() === "") {
    errors.newPassword = "Please enter a new password.";
  } else if (form.newPassword === form.currentPassword) {
    errors.newPassword = "New password must be different from current password.";
  } else if (!meetsPasswordPolicy(form.newPassword)) {
    errors.newPassword = "New password must be 8-14 chars and include upper, lower, number, and special character.";
  }

  if (!form.confirmNewPassword || form.confirmNewPassword.trim() === "") {
    errors.confirmNewPassword = "Please confirm your new password.";
  } else if (form.confirmNewPassword !== form.newPassword) {
    errors.confirmNewPassword = "Passwords do not match.";
  } else if (!meetsPasswordPolicy(form.confirmNewPassword)) {
    errors.confirmNewPassword = "Confirm password must be 8-14 chars and include upper, lower, number, and special character.";
  }

  return errors;
});

const hasErrors = computed(() => Object.keys(validationErrors.value).length > 0);

const showError = (field) => touched[field] && validationErrors.value[field];

const handleBlur = (field) => {
  touched[field] = true;
  form[field] = form[field]?.trim();
};

const handleSubmit = () => {
  touched.currentPassword = true;
  touched.newPassword = true;
  touched.confirmNewPassword = true;
  touched.form = true;

  if (hasErrors.value || props.submitting) {
    return;
  }

  emit("submit", {
    currentPassword: form.currentPassword.trim(),
    newPassword: form.newPassword.trim(),
    confirmNewPassword: form.confirmNewPassword.trim(),
  });
};

const reset = () => {
  form.currentPassword = "";
  form.newPassword = "";
  form.confirmNewPassword = "";
  touched.currentPassword = false;
  touched.newPassword = false;
  touched.confirmNewPassword = false;
  touched.form = false;
};

defineExpose({
  reset,
});
</script>

<template>
  <div class="max-w-4xl mx-auto mt-12 p-6 bg-white rounded-2xl shadow-lg border">
    <h2 class="text-2xl font-bold text-gray-800 mb-4">Change Password</h2>
    <p class="text-sm text-gray-500 mb-6">
      Set a new password to keep your account secure. Your new password must be at least 8 characters long.
    </p>
    <form class="space-y-4" @submit.prevent="handleSubmit">
      <div>
        <label class="block text-sm text-gray-600 mb-1" for="currentPassword">
          Current password
        </label>
        <input
          id="currentPassword"
          type="password"
          class="w-full px-3 py-2 border rounded-md"
          v-model="form.currentPassword"
          @blur="handleBlur('currentPassword')"
        />
        <FieldErrorMessage
          v-if="showError('currentPassword')"
          :message="validationErrors.currentPassword"
        />
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label class="block text-sm text-gray-600 mb-1" for="newPassword">
            New password
          </label>
          <input
            id="newPassword"
            type="password"
            class="w-full px-3 py-2 border rounded-md"
            v-model="form.newPassword"
            @blur="handleBlur('newPassword')"
          />
          <FieldErrorMessage
            v-if="showError('newPassword')"
            :message="validationErrors.newPassword"
          />
        </div>
        <div>
          <label class="block text-sm text-gray-600 mb-1" for="confirmNewPassword">
            Confirm new password
          </label>
          <input
            id="confirmNewPassword"
            type="password"
            class="w-full px-3 py-2 border rounded-md"
            v-model="form.confirmNewPassword"
            @blur="handleBlur('confirmNewPassword')"
          />
          <FieldErrorMessage
            v-if="showError('confirmNewPassword')"
            :message="validationErrors.confirmNewPassword"
          />
        </div>
      </div>

      <div class="flex justify-end pt-4 border-t">
        <button
          type="submit"
          class="px-4 py-2 rounded-md bg-blue-600 text-white hover:bg-blue-700 disabled:opacity-60"
          :disabled="props.submitting || hasErrors"
        >
          <span v-if="props.submitting" class="loading loading-spinner loading-sm mr-2"></span>
          {{ props.submitting ? "Updating..." : "Update password" }}
        </button>
      </div>
    </form>
  </div>
</template>
