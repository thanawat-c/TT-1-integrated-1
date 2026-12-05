<script setup>
import { ref, computed } from "vue";
import { useNotificationStore } from "@/stores";
import { fetcher } from "@/libs";
import Breadcrumb from "@/components/shared/Breadcrumb.vue";
import { PhHouse, PhEnvelopeSimple } from "@phosphor-icons/vue";

const notificationStore = useNotificationStore();

const email = ref("");
const errors = ref("");
const submitting = ref(false);
const submitted = ref(false);

const isSubmitDisabled = computed(() => {
  if (submitting.value) return true;
  return email.value.trim() === "";
});

const breadcrumbItems = [
  { name: "Home", path: "/", icon: PhHouse },
  { name: "Forgot Password", icon: PhEnvelopeSimple, path: "/forgot-password" },
];

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

async function handleSubmit() {
  if (isSubmitDisabled.value) return;

  errors.value = "";

  const trimmedEmail = email.value.trim();

  if (!emailPattern.test(trimmedEmail)) {
    errors.value = "Please enter a valid email address.";
    return;
  }

  submitting.value = true;
  try {
    await fetcher.users.requestPasswordReset(trimmedEmail);
    submitted.value = true;
    notificationStore.set({
      message: "If the email is registered, a reset link has been sent.",
      type: "success",
    });
  } catch (error) {
    console.error("Failed to request password reset:", error);
    if (error?.status === 429) {
      notificationStore.set({
        message: error?.body?.message || "You have requested password reset too frequently. Please try again later.",
        type: "error",
      });
    } else {
      notificationStore.set({
        message: "There is a problem. Please try again later.",
        type: "error",
      });
    }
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
        Forgot Password
      </h1>
      <p class="text-base-content/70">
        Enter the email associated with your account and we'll send you a link to reset your password.
      </p>
    </div>

    <div class="bg-base-100/10 p-8 rounded-2xl shadow-lg border border-base-100/10">
      <form @submit.prevent="handleSubmit" class="space-y-6">
        <div class="flex flex-col gap-2">
          <label class="font-medium text-base-content">
            Email <span class="text-error">*</span>
          </label>
          <input
            v-model="email"
            type="email"
            class="input input-bordered text-base-content"
            placeholder="Enter your email"
            required
          />
          <p v-if="errors" class="text-sm text-error">
            {{ errors }}
          </p>
        </div>

        <p v-if="submitted" class="text-sm text-success">
          If the email is registered, a reset link has been sent.
        </p>

        <button
          type="submit"
          class="btn btn-primary w-full"
          :disabled="isSubmitDisabled"
        >
          <span v-if="submitting" class="loading loading-spinner loading-sm"></span>
          {{ submitting ? "Sending..." : "Send reset link" }}
        </button>
      </form>
    </div>
  </div>
</template>
