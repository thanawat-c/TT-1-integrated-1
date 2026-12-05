<script setup>
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useNotificationStore } from "@/stores";
import { PhHouse, PhCheckCircle, PhXCircle } from "@phosphor-icons/vue";
import Breadcrumb from "@/components/shared/Breadcrumb.vue";
import { fetcher } from "@/libs";

const route = useRoute();
const router = useRouter();
const notificationStore = useNotificationStore();

const isLoading = ref(true);
const verificationResult = ref(null);
const error = ref(null);

const breadcrumbItems = [
  { name: "Home", path: "/", icon: PhHouse },
  { name: "Email Verification", icon: PhCheckCircle, path: "/verify-email" },
];

onMounted(async () => {
  const token = route.query.token;

  if (!token) {
    error.value = "No verification token provided";
    isLoading.value = false;
    return;
  }

  try {
    const result = await fetcher.users.verifyEmail(token);

    verificationResult.value = result;

    notificationStore.set({
      message: "Email verified successfully!",
      type: "success",
    });

    setTimeout(() => {
      router.push("/signin");
    }, 3000);
  } catch {
    error.value = "Failed to verify email. Please try again.";
    notificationStore.set({
      message: "Failed to verify email. Please try again.",
      type: "error",
    });
  } finally {
    isLoading.value = false;
  }
});

function goToLogin() {
  router.push("/signin");
}

function goToHome() {
  router.push("/");
}
</script>

<template>
  <Breadcrumb :items="breadcrumbItems" />

  <div class="max-w-2xl mx-auto">
    <div
      class="bg-base-100/10 p-8 rounded-2xl shadow-lg border border-base-100/10"
    >
      <!-- Loading State -->
      <div v-if="isLoading" class="text-center py-12">
        <div class="loading loading-spinner loading-lg mb-4"></div>
        <h2 class="text-2xl font-bold text-base-content mb-2">
          Verifying Email...
        </h2>
        <p class="text-base-content/70">
          Please wait while we verify your email address.
        </p>
      </div>

      <!-- Success State -->
      <div v-else-if="verificationResult && !error" class="text-center py-12">
        <PhCheckCircle class="w-20 h-20 text-success mx-auto mb-6" />
        <h2 class="text-3xl font-bold text-success mb-4">
          Email Verified Successfully!
        </h2>
        <p class="text-base-content/80 mb-8">
          Welcome {{ verificationResult.nickname }}! Your email has been verified.
        </p>

        <div class="space-y-4">
          <p class="text-base-content/70">
            You will be redirected to login page in 3 seconds...
          </p>

          <div class="flex gap-4 justify-center">
            <button @click="goToLogin" class="btn btn-primary">
              Go to Login Now
            </button>
            <button @click="goToHome" class="btn btn-outline">
              Go to Home
            </button>
          </div>
        </div>
      </div>

      <!-- Error State -->
      <div v-else class="text-center py-12">
        <PhXCircle class="w-20 h-20 text-error mx-auto mb-6" />
        <h2 class="text-3xl font-bold text-error mb-4">Verification Failed</h2>
        <p class="text-base-content/80 mb-8">
          {{ error || "An error occurred during email verification." }}
        </p>

        <div class="bg-error/10 border border-error/20 rounded-lg p-4 mb-8">
          <h3 class="font-semibold text-error mb-2">Possible reasons:</h3>
          <ul class="text-left text-base-content/70 space-y-1">
            <li>• The verification link has expired</li>
            <li>• The verification link has already been used</li>
            <li>• The verification link is invalid</li>
          </ul>
        </div>

        <div class="flex gap-4 justify-center">
          <button @click="goToLogin" class="btn btn-primary">
            Go to Login
          </button>
          <button @click="goToHome" class="btn btn-outline">Go to Home</button>
        </div>
      </div>
    </div>
  </div>
</template>
