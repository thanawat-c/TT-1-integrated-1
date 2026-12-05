<script setup>
import { ref, computed, watch } from "vue";
import { useRouter } from "vue-router";
import { useNotificationStore } from "@/stores";
import { PhHouse, PhUser } from "@phosphor-icons/vue";
import { fetcher } from "@/libs";
import { v } from "@/libs/validator/validator";
import Breadcrumb from "@/components/shared/Breadcrumb.vue";
import FieldErrorMessage from "@/components/shared/FieldErrorMessage.vue";

const router = useRouter();
const notificationStore = useNotificationStore();

const accountType = ref("buyer");
const isSubmitting = ref(false);

const form = ref({
  nickname: "",
  email: "",
  password: "",
  fullname: "",
  mobile: "",
  bankAccountNo: "",
  bankName: "",
  cardNo: "",
  cardPhotoFront: null,
  cardPhotoBack: null,
});

const errors = ref({});

const validators = {
  nickname: v.string().required().nonEmpty().minLength(4).maxLength(40),
  email: v.string().required().nonEmpty().email(),
  password: v.string().required().nonEmpty()
    .minLength(8, "Password must be at least 8 characters")
    .pattern(
      /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]/,
      "Password must contain at least one uppercase letter, one lowercase letter, one number, and one special character"
    ),
  fullname: v.string().required().nonEmpty().minLength(4).maxLength(40),
  mobile: v.string().required().nonEmpty(),
  bankAccountNo: v.string().required().nonEmpty(),
  bankName: v.string().required().nonEmpty(),
  cardNo: v.string().required().nonEmpty(),
};

const validateField = (field, value) => {
  if (validators[field]) {
    const error = validators[field].validate(value);
    if (error) {
      errors.value[field] = error;
    } else {
      delete errors.value[field];
    }
  }
};

watch(
  () => form.value.nickname,
  (newValue) => validateField("nickname", newValue)
);

watch(
  () => form.value.email,
  (newValue) => validateField("email", newValue)
);

watch(
  () => form.value.password,
  (newValue) => validateField("password", newValue)
);

watch(
  () => form.value.fullname,
  (newValue) => validateField("fullname", newValue)
);

watch(
  () => form.value.mobile,
  (newValue) => {
    if (accountType.value === "seller") {
      validateField("mobile", newValue);
    }
  }
);

watch(
  () => form.value.bankAccountNo,
  (newValue) => {
    if (accountType.value === "seller") {
      validateField("bankAccountNo", newValue);
    }
  }
);

watch(
  () => form.value.bankName,
  (newValue) => {
    if (accountType.value === "seller") {
      validateField("bankName", newValue);
    }
  }
);

watch(
  () => form.value.cardNo,
  (newValue) => {
    if (accountType.value === "seller") {
      validateField("cardNo", newValue);
    }
  }
);

watch(
  () => form.value.cardPhotoFront,
  (newValue) => {
    if (accountType.value === "seller") {
      if (!newValue) {
        errors.value.cardPhotoFront = "Front photo is required";
      } else {
        delete errors.value.cardPhotoFront;
      }
    }
  }
);

watch(
  () => form.value.cardPhotoBack,
  (newValue) => {
    if (accountType.value === "seller") {
      if (!newValue) {
        errors.value.cardPhotoBack = "Back photo is required";
      } else {
        delete errors.value.cardPhotoBack;
      }
    }
  }
);

const isSubmitDisabled = computed(() => {
  if (isSubmitting.value) return true;

  if (Object.keys(errors.value).length > 0) return true;

  const requiredFields = ["nickname", "email", "password", "fullname"];
  if (accountType.value === "seller") {
    requiredFields.push("mobile", "bankAccountNo", "bankName", "cardNo");
  }

  const missingText = requiredFields.some(
    (field) => !form.value[field] || String(form.value[field]).trim() === ""
  );
  const missingPhotos =
    accountType.value === "seller" &&
    (!form.value.cardPhotoFront || !form.value.cardPhotoBack);
  return missingText || missingPhotos;
});

const breadcrumbItems = [
  { name: "Home", path: "/", icon: PhHouse },
  { name: "Register", icon: PhUser, path: "/register" },
];

function toggleAccountType(type) {
  accountType.value = type;
  if (type === "buyer") {
    form.value.mobile = "";
    form.value.bankAccountNo = "";
    form.value.bankName = "";
    form.value.cardNo = "";
    form.value.cardPhotoFront = null;
    form.value.cardPhotoBack = null;
    delete errors.value.mobile;
    delete errors.value.bankAccountNo;
    delete errors.value.bankName;
    delete errors.value.cardNo;
    delete errors.value.cardPhotoFront;
    delete errors.value.cardPhotoBack;
  } else if (type === "seller") {
    if (form.value.mobile !== undefined && form.value.mobile !== "") {
      validateField("mobile", form.value.mobile);
    }
    if (form.value.bankAccountNo !== undefined && form.value.bankAccountNo !== "") {
      validateField("bankAccountNo", form.value.bankAccountNo);
    }
    if (form.value.bankName !== undefined && form.value.bankName !== "") {
      validateField("bankName", form.value.bankName);
    }
    if (form.value.cardNo !== undefined && form.value.cardNo !== "") {
      validateField("cardNo", form.value.cardNo);
    }
    if (!form.value.cardPhotoFront) {
      errors.value.cardPhotoFront = "Front photo is required";
    }
    if (!form.value.cardPhotoBack) {
      errors.value.cardPhotoBack = "Back photo is required";
    }
  }
}

function handleFileUpload(field, event) {
  const file = event.target.files[0];
  if (file) {
    form.value[field] = file;
  }
}

async function handleSubmit() {
  if (isSubmitDisabled.value) return;
  isSubmitting.value = true;

  try {
    const payload = {
      email: form.value.email,
      password: form.value.password,
      nickName: form.value.nickname,
      fullName: form.value.fullname,
      userType: accountType.value === "seller" ? "SELLER" : "BUYER",
      phoneNumber:
        accountType.value === "seller" ? form.value.mobile : undefined,
      bankAccount:
        accountType.value === "seller" ? form.value.bankAccountNo : undefined,
      bankName:
        accountType.value === "seller" ? form.value.bankName : undefined,
      idCardNumber:
        accountType.value === "seller" ? form.value.cardNo : undefined,
      nationalIdPhotoFront:
        accountType.value === "seller" ? form.value.cardPhotoFront : undefined,
      nationalIdPhotoBack:
        accountType.value === "seller" ? form.value.cardPhotoBack : undefined,
    };

    Object.keys(payload).forEach(
      (k) => payload[k] === undefined && delete payload[k]
    );
    await fetcher.users.register(payload);

    notificationStore.set({
      message: "สมัครสมาชิกสำเร็จ",
      type: "success",
    });
    router.push("/signin");
  } catch (error) {
    const backendMessage =
      error?.body?.message ||
      error?.statusText ||
      "เกิดข้อผิดพลาด กรุณาลองใหม่";
    notificationStore.set({
      message: `สมัครสมาชิกไม่สำเร็จ: ${backendMessage}`,
      type: "error",
    });
  } finally {
    isSubmitting.value = false;
  }
}

function handleCancel() {
  router.push("/");
}

const handleBlur = (field, event) => {
  if (form.value[field] && typeof form.value[field] === "string") {
    const trimmed = form.value[field].trim();
    form.value[field] = trimmed;
    if (event && event.target) {
      event.target.value = trimmed;
    }
    validateField(field, trimmed);
  }
};

const handleInput = (field) => {
  if (form.value[field] && typeof form.value[field] === "string") {
    const trimmed = form.value[field].trim();
    validateField(field, trimmed);
  }
};
</script>

<template>
  <Breadcrumb :items="breadcrumbItems" />

  <div class="max-w-2xl mx-auto">
    <div class="text-center mb-8">
      <h1 class="text-3xl font-bold text-base-content mb-2">Create Account</h1>
      <p class="text-base-content/70">Join ITB MShop as a buyer or seller</p>
    </div>

    <div
      class="bg-base-100/10 p-8 rounded-2xl shadow-lg border border-base-100/10"
    >
      <div class="flex bg-base-200 rounded-lg p-1 mb-8">
        <button
          @click="toggleAccountType('buyer')"
          :class="[
            'flex-1 py-3 px-6 rounded-md font-medium transition-all duration-200',
            accountType === 'buyer'
              ? 'bg-primary text-primary-content shadow-lg'
              : 'text-base-content/70 hover:text-base-content',
          ]"
          class="itbms-account-type"
        >
          Buyer
        </button>
        <button
          @click="toggleAccountType('seller')"
          :class="[
            'flex-1 py-3 px-6 rounded-md font-medium transition-all duration-200',
            accountType === 'seller'
              ? 'bg-primary text-primary-content shadow-lg'
              : 'text-base-content/70 hover:text-base-content',
          ]"
          class="itbms-account-type"
        >
          Seller
        </button>
      </div>

      <!-- Registration Form -->
      <form @submit.prevent="handleSubmit" class="space-y-6">
        <!-- Common Fields -->
        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
          <div class="flex flex-col gap-2">
            <label class="font-medium text-base-content">
              Nickname <span class="text-error">*</span>
            </label>
            <input
              v-model.trim="form.nickname"
              type="text"
              class="itbms-nickname input input-bordered text-base-content"
              placeholder="Enter your nickname"
              required
              @blur="handleBlur('nickname', $event)"
              @input="handleInput('nickname')"
            />
            <FieldErrorMessage
              :message="errors.nickname"
              v-if="errors.nickname"
            />
          </div>

          <div class="flex flex-col gap-2">
            <label class="font-medium text-base-content">
              Email <span class="text-error">*</span>
            </label>
            <input
              v-model.trim="form.email"
              type="email"
              class="itbms-email input input-bordered text-base-content"
              placeholder="Enter your email"
              required
              @blur="handleBlur('email', $event)"
              @input="handleInput('email')"
            />
            <FieldErrorMessage :message="errors.email" v-if="errors.email" />
          </div>

          <div class="flex flex-col gap-2">
            <label class="font-medium text-base-content">
              Password <span class="text-error">*</span>
            </label>
            <input
              v-model="form.password"
              type="password"
              class="itbms-password input input-bordered text-base-content"
              placeholder="Enter your password"
              required
              @blur="handleBlur('password', $event)"
              @input="handleInput('password')"
            />
            <FieldErrorMessage
              :message="errors.password"
              v-if="errors.password"
            />
          </div>

          <div class="flex flex-col gap-2">
            <label class="font-medium text-base-content">
              Full Name <span class="text-error">*</span>
            </label>
            <input
              v-model.trim="form.fullname"
              type="text"
              class="itbms-fullname input input-bordered text-base-content"
              placeholder="Enter your full name"
              required
              @blur="handleBlur('fullname', $event)"
              @input="handleInput('fullname')"
            />
            <FieldErrorMessage
              :message="errors.fullname"
              v-if="errors.fullname"
            />
          </div>
        </div>

        <!-- Seller Specific Fields -->
        <div v-if="accountType === 'seller'" class="space-y-6 border-t pt-6">
          <h3 class="text-lg font-semibold text-base-content">
            Seller Information
          </h3>

          <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
            <div class="flex flex-col gap-2">
              <label class="font-medium text-base-content">
                Mobile <span class="text-error">*</span>
              </label>
              <input
                v-model.trim="form.mobile"
                type="tel"
                class="itbms-mobile input input-bordered text-base-content"
                placeholder="Enter your mobile number"
                required
                @blur="handleBlur('mobile', $event)"
                @input="handleInput('mobile')"
              />
              <FieldErrorMessage
                :message="errors.mobile"
                v-if="errors.mobile"
              />
            </div>

            <div class="flex flex-col gap-2">
              <label class="font-medium text-base-content">
                Bank Account No. <span class="text-error">*</span>
              </label>
              <input
                v-model.trim="form.bankAccountNo"
                type="text"
                class="itbms-bank-account-no input input-bordered text-base-content"
                placeholder="Enter bank account number"
                required
                @blur="handleBlur('bankAccountNo', $event)"
                @input="handleInput('bankAccountNo')"
              />
              <FieldErrorMessage
                :message="errors.bankAccountNo"
                v-if="errors.bankAccountNo"
              />
            </div>

            <div class="flex flex-col gap-2">
              <label class="font-medium text-base-content">
                Bank Name <span class="text-error">*</span>
              </label>
              <input
                v-model.trim="form.bankName"
                type="text"
                class="itbms-bank-name input input-bordered text-base-content"
                placeholder="Enter bank name"
                required
                @blur="handleBlur('bankName', $event)"
                @input="handleInput('bankName')"
              />
              <FieldErrorMessage
                :message="errors.bankName"
                v-if="errors.bankName"
              />
            </div>

            <div class="flex flex-col gap-2">
              <label class="font-medium text-base-content">
                National Card No. <span class="text-error">*</span>
              </label>
              <input
                v-model.trim="form.cardNo"
                type="text"
                class="itbms-card-no input input-bordered text-base-content"
                placeholder="Enter national ID number"
                required
                @blur="handleBlur('cardNo', $event)"
                @input="handleInput('cardNo')"
              />
              <FieldErrorMessage
                :message="errors.cardNo"
                v-if="errors.cardNo"
              />
            </div>
          </div>

          <!-- National Card Photo Upload -->
          <div class="space-y-4">
            <label class="font-medium text-base-content">
              National Card Photo <span class="text-error">*</span>
            </label>
            <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
              <div class="flex flex-col gap-2">
                <label class="text-sm text-base-content/70">Front side</label>
                <input
                  type="file"
                  accept="image/*"
                  @change="handleFileUpload('cardPhotoFront', $event)"
                  class="itbms-card-photo-front file-input file-input-bordered w-full"
                />
                <FieldErrorMessage
                  :message="errors.cardPhotoFront"
                  v-if="errors.cardPhotoFront"
                />
              </div>

              <div class="flex flex-col gap-2">
                <label class="text-sm text-base-content/70">Back side</label>
                <input
                  type="file"
                  accept="image/*"
                  @change="handleFileUpload('cardPhotoBack', $event)"
                  class="itbms-card-photo-back file-input file-input-bordered w-full"
                />
                <FieldErrorMessage
                  :message="errors.cardPhotoBack"
                  v-if="errors.cardPhotoBack"
                />
              </div>
            </div>
          </div>
        </div>

        <!-- Action Buttons -->
        <div class="flex gap-4 justify-end pt-6 border-t">
          <button
            type="button"
            @click="handleCancel"
            class="itbms-cancel-button btn btn-outline btn-secondary"
          >
            Cancel
          </button>
          <button
            type="submit"
            :disabled="isSubmitDisabled"
            :class="[
              'itbms-submit-button btn btn-primary',
              { 'btn-disabled': isSubmitDisabled },
            ]"
          >
            <span
              v-if="isSubmitting"
              class="loading loading-spinner loading-sm"
            ></span>
            {{ isSubmitting ? "Registering..." : "Submit" }}
          </button>
        </div>
      </form>

      <!-- Login Link -->
      <div class="text-center mt-6 pt-6 border-t">
        <p class="text-base-content/70 mb-2">Already have an account?</p>
        <router-link
          to="/signin"
          class="itbms-go-to-login text-primary hover:text-primary-focus font-medium transition-colors"
        >
          Sign in to your account
        </router-link>
      </div>
    </div>
  </div>
</template>
