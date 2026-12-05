<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useNotificationStore } from "@/stores";
import { fetcher } from "@/libs";
import Breadcrumb from "@/components/shared/Breadcrumb.vue";
import { PhHouse, PhLock } from "@phosphor-icons/vue";

const route = useRoute();
const router = useRouter();
const notificationStore = useNotificationStore();

const token = ref("");
const newPassword = ref("");
const confirmPassword = ref("");
const errors = ref({});
const submitting = ref(false);
const tokenInvalid = ref(false);

const breadcrumbItems = [
  { name: "Home", path: "/", icon: PhHouse },
  { name: "Reset Password", icon: PhLock, path: "/reset-password" },
];

onMounted(() => {
  const queryToken = route.query.token;
  if (typeof queryToken === "string" && queryToken.trim() !== "") {
    token.value = queryToken.trim();
  } else {
    tokenInvalid.value = true;
    notificationStore.set({
      message: "Reset link is invalid or missing.",
      type: "error",
    });
  }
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

const validate = () => {
  const result = {};
  if (!newPassword.value || newPassword.value.trim() === "") {
    result.newPassword = "Please enter a new password.";
  } else if (!meetsPasswordPolicy(newPassword.value.trim())) {
    result.newPassword = "New password must be 8-14 chars and include upper, lower, number, and special character.";
  }

  if (!confirmPassword.value || confirmPassword.value.trim() === "") {
    result.confirmPassword = "Please confirm your new password.";
  } else if (confirmPassword.value !== newPassword.value) {
    result.confirmPassword = "Passwords do not match.";
  } else if (!meetsPasswordPolicy(confirmPassword.value.trim())) {
    result.confirmPassword = "Confirm password must be 8-14 chars and include upper, lower, number, and special character.";
  }

  errors.value = result;
  return Object.keys(result).length === 0;
};

const isSubmitDisabled = computed(() => {
  if (submitting.value || tokenInvalid.value) return true;
  return newPassword.value === "" || confirmPassword.value === "";
});

async function handleSubmit() {
  if (!validate() || isSubmitDisabled.value) return;

  submitting.value = true;
  try {
    await fetcher.users.resetPassword({
      token: token.value,
      newPassword: newPassword.value.trim(),
      confirmPassword: confirmPassword.value.trim(),
    });
    notificationStore.set({
      message: "Password has been reset. Please sign in with your new password.",
      type: "success",
    });
    router.push("/signin");
  } catch (error) {
    const message = error?.body?.message;
    notificationStore.set({
      message: message || "Reset link is invalid or expired.",
      type: "error",
    });
  } finally {
    submitting.value = false;
  }
}
</script>

<template>
  <Breadcrumb :items="breadcrumbItems" />
  <div class="max-w-md mx-auto">
    <div class="text-center mb-8">
      <h1 class="text-3xl font-bold text-base-content mb-2">
        Reset Password
      </h1>
      <p class="text-base-content/70">
        Choose a new password for your account. Make sure it’s something secure and memorable.
      </p>
    </div>

    <div class="bg-base-100/10 p-8 rounded-2xl shadow-lg border border-base-100/10">
      <form class="space-y-6" @submit.prevent="handleSubmit">
        <div class="flex flex-col gap-2">
          <label class="font-medium text-base-content">
            New password <span class="text-error">*</span>
          </label>
          <input
            v-model="newPassword"
            type="password"
            class="input input-bordered text-base-content"
            placeholder="Enter new password"
            required
          />
          <p v-if="errors.newPassword" class="text-sm text-error">
            {{ errors.newPassword }}
          </p>
        </div>

        <div class="flex flex-col gap-2">
          <label class="font-medium text-base-content">
            Confirm new password <span class="text-error">*</span>
          </label>
          <input
            v-model="confirmPassword"
            type="password"
            class="input input-bordered text-base-content"
            placeholder="Confirm new password"
            required
          />
          <p v-if="errors.confirmPassword" class="text-sm text-error">
            {{ errors.confirmPassword }}
          </p>
        </div>

        <button
          type="submit"
          class="btn btn-primary w-full"
          :disabled="isSubmitDisabled"
        >
          <span v-if="submitting" class="loading loading-spinner loading-sm"></span>
          {{ submitting ? "Updating..." : "Reset password" }}
        </button>
      </form>
    </div>
  </div>
</template>
