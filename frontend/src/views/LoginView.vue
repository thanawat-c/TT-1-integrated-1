<script setup>
import { ref, computed } from "vue";
import { useRouter } from "vue-router";
import { useNotificationStore } from "@/stores";
import { fetcher } from "@/libs";
import { PhHouse, PhUser, PhEye, PhEyeSlash } from "@phosphor-icons/vue";
import Breadcrumb from "@/components/shared/Breadcrumb.vue";
import FieldErrorMessage from "@/components/shared/FieldErrorMessage.vue";
import { jwtDecode } from "jwt-decode";
import { useUserStore } from "@/stores/user";

const router = useRouter();
const notificationStore = useNotificationStore();
const userStore = useUserStore();

const isSubmitting = ref(false);
const showPassword = ref(false);

const form = ref({
  email: "",
  password: "",
});

const errors = ref({});

const isSubmitDisabled = computed(() => {
  if (isSubmitting.value) return true;
  return !form.value.email || !form.value.password || 
         form.value.email.trim() === "" || form.value.password.trim() === "";
});

const breadcrumbItems = [
  { name: "Home", path: "/", icon: PhHouse },
  { name: "Login", icon: PhUser, path: "/signin" },
];

function togglePasswordVisibility() {
  showPassword.value = !showPassword.value;
}

async function handleSubmit() {
  if (isSubmitDisabled.value) return;
  
  isSubmitting.value = true;
  errors.value = {};
  
  try {
    const payload = {
      email: form.value.email?.trim(),
      password: form.value.password
    };
    
    const response = await fetcher.users.authentications(payload);
    
    if (!response  || !response.accessToken) {
      throw new Error("Invalid response from server");
    }

    const accessToken = response.accessToken;

    const decodedToken = jwtDecode(accessToken);

    userStore.setUser({
      id: decodedToken.id ?? null,
      nickname: decodedToken.nickname,
      email: decodedToken.email,
      userType: decodedToken.role,
      accessToken,
    });
  
    
    notificationStore.set({
      message: "เข้าสู่ระบบสำเร็จ! ยินดีต้อนรับกลับ",
      type: "success",
    });
    
    if (decodedToken.role === "SELLER") {
      router.push("/sale-items/list");
    } else {
      router.push("/sale-items");
    }
    
  } catch (error) {

    if (error.status === 401) {
      errors.value.email = error.body.message || "Email or Password is incorrect.";
     
    } else if (error.status === 403) {
      errors.value.email = "You need to activate your accout before signing in.";

      
    } else {
      console.error("Unexpected login error:", error);
      notificationStore.set({
        message: "There is a problem. Please try again later.",
        type: "error",
      });
    }
  } finally {
    isSubmitting.value = false;
  }
}

function handleCancel() {
  router.push("/");
}

function goToRegister() {
  router.push("/register");
}

const handleBlur = (field, event) => {
  const trimmed = form.value[field]?.trim();
  form.value[field] = trimmed;
  if (event) {
    event.target.value = trimmed;
  }
};
</script>

<template>
  <Breadcrumb :items="breadcrumbItems" />

  <div class="max-w-md mx-auto">
    <div class="text-center mb-8">
      <h1 class="text-3xl font-bold text-base-content mb-2">Welcome Back</h1>
      <p class="text-base-content/70">Sign in to your ITB MShop account</p>
    </div>

    <div class="bg-base-100/10 p-8 rounded-2xl shadow-lg border border-base-100/10">
      <form @submit.prevent="handleSubmit" class="space-y-6">
        <div class="flex flex-col gap-2">
          <label class="font-medium text-base-content">
            Email <span class="text-error">*</span>
          </label>
          <input
            v-model="form.email"
            type="email"
            class="itbms-login-email input input-bordered text-base-content"
            placeholder="กรุณากรอกอีเมล"
            required
            @blur="handleBlur('email', $event)"
          />
        </div>

        <div class="flex flex-col gap-2">
          <label class="font-medium text-base-content">
            Password <span class="text-error">*</span>
          </label>
          <div class="relative">
            <input
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              class="itbms-login-password input input-bordered text-base-content pr-12"
              placeholder="กรุณากรอกรหัสผ่าน"
              required
            />
            <button
              type="button"
              @click="togglePasswordVisibility"
              class="absolute right-3 top-1/2 -translate-y-1/2 text-base-content/50 hover:text-base-content transition-colors"
            >
              <PhEye v-if="!showPassword" size="20" />
              <PhEyeSlash v-else size="20" />
            </button>
          </div>
          <FieldErrorMessage :message="errors.password || errors.email" v-if="errors.password || errors.email" />
        </div>

        <div class="text-right">
          <RouterLink
            to="/forgot-password"
            class="text-sm text-primary hover:text-primary-focus transition-colors"
          >
            ลืมรหัสผ่าน?
          </RouterLink>
        </div>

        <div class="flex gap-4 justify-end pt-6 border-t">
          <button
            type="button"
            @click="handleCancel"
            class="itbms-login-cancel-button btn btn-outline btn-secondary"
          >
            Cancel
          </button>
          <button
            type="submit"
            :disabled="isSubmitDisabled"
            :class="[
              'itbms-login-submit-button btn btn-primary',
              { 'btn-disabled': isSubmitDisabled }
            ]"
          >
            <span v-if="isSubmitting" class="loading loading-spinner loading-sm"></span>
            {{ isSubmitting ? 'กำลังเข้าสู่ระบบ...' : 'เข้าสู่ระบบ' }}
          </button>
        </div>
      </form>

      <div class="text-center mt-6 pt-6 border-t">
        <p class="text-base-content/70 mb-2">ยังไม่มีบัญชี?</p>
        <button
          @click="goToRegister"
          class="itbms-go-to-register text-primary hover:text-primary-focus font-medium transition-colors"
        >
          สร้างบัญชีใหม่
        </button>
      </div>
    </div>
  </div>
</template>
