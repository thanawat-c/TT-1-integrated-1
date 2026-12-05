<script setup>
import { ref, computed, onMounted } from "vue";
import { useUserStore } from "@/stores/user";
const userStore = useUserStore();
import { jwtDecode } from "jwt-decode";
import { fetcher } from "@/libs";
import ProfileForm from "@/components/profile/ProfileForm.vue";
import ChangePasswordCard from "@/components/profile/ChangePasswordCard.vue";
import router from "@/router";
import { toRaw } from "vue";
import { useNotificationStore } from "../stores";
import Breadcrumb from "@/components/shared/Breadcrumb.vue";
import {
  PhUserCircle,
    PhHouse,
  } from "@phosphor-icons/vue";

const notificationStore = useNotificationStore();
const isLoading = ref(true);
const isEditing = ref(false);
const saving = ref(false);
const profile = ref(null);
const loadingItem = ref(false);
const changePasswordSubmitting = ref(false);
const changePasswordCardRef = ref(null);
const user = userStore.user;

const original = ref(null);

onMounted(async () => {
  isLoading.value = true;
  loadingItem.value = true;

  const decodedToken = jwtDecode(user.accessToken);

  const data = await fetcher.users.get(decodedToken.id, user.accessToken);
  profile.value = data;

  loadingItem.value = false;

  isLoading.value = false;
});

const changed = computed(() => {
  if (!original.value) return true;
  return (
    JSON.stringify(toRaw(profile.value)) !== JSON.stringify(original.value)
  );
});

const allMandatoryValid = computed(() => {
  if (!profile.value) return false;
  const { nickName, fullName, email } = profile.value;
  if (!nickName || !fullName || !email) return false;
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email)) return false;
  return true;
});

const saveEnabled = computed(
  () => changed.value && allMandatoryValid.value && !saving.value
);

async function handleStartEdit() {
  router.push("/profile/edit");
  isEditing.value = true;
}

function handleCancel() {
  router.push("/profile");
  isEditing.value = false;
}

async function saveProfile(payload) {
  if (!saveEnabled.value) return;
  saving.value = true;

  try {
    const newupdate = await fetcher.users.update(
      payload.id,
      {
        nickName: payload.nickName,
        fullName: payload.fullName,
      },
      user.accessToken
    );
    profile.value = newupdate;
    userStore.user.nickname = newupdate.nickName;

    isEditing.value = false;
    notificationStore.set({
      message: "The profile has been updated.",
      type: "success",
    });

    router.push("/profile");
    saving.value = false;
  } catch (e) {
    console.error(e);
  } finally {
    saving.value = false;
  }
}

async function handleChangePassword(payload) {
  if (changePasswordSubmitting.value) return;

  if (!user.accessToken) {
    notificationStore.set({
      message: "Please sign in to change your password.",
      type: "error",
    });
    router.push("/signin");
    return;
  }

  changePasswordSubmitting.value = true;
  try {
    await fetcher.users.changePassword(payload, user.accessToken);
    notificationStore.set({
      message: "Password updated successfully.",
      type: "success",
    });
    changePasswordCardRef.value?.reset();
  } catch (error) {
    const status = error?.status;
    const message = error?.body?.message;

    if (status === 400 || status === 403 || status === 409) {
      notificationStore.set({
        message: message || "Unable to change password.",
        type: "error",
      });
    } else if (status === 401) {
      notificationStore.set({
        message: message || "Current password is incorrect.",
        type: "error",
      });
    } else {
      notificationStore.set({
        message: "There is a problem. Please try again later.",
        type: "error",
      });
    }
  } finally {
    changePasswordSubmitting.value = false;
  }
}
</script>

<template>
  <Breadcrumb
    :items="[
      { name: 'Home', path: '/', icon: PhHouse, class: 'itbms-home-button' },
      {
        name: 'Profile',
        path: '/profile',
        icon: PhUserCircle,
        class: 'itbms-home-button',
      },
      {
        name: isEditing ? 'Edit Profile' : 'View Profile',
        current: true,
        class: 'itbms-back-button',
      },
    ]"
  />
  <ProfileForm
    :initialData="{
      id: profile?.id,
      email: profile?.email,
      fullName: profile?.fullName,
      nickName: profile?.nickName,
      isActive: profile?.isActive,
      phoneNumber: profile?.phoneNumber,
      userType: profile?.userType,
      bankName: profile?.bankName,
      bankAccount: profile?.bankAccount,
      idCardNumber: profile?.idCardNumber,
    }"
    @startEdit="handleStartEdit"
    :isEdit="isEditing"
    :isLoading="isLoading"
    :saving="saving"
    @save="saveProfile"
    @cancel="handleCancel"
    v-if="profile && !isLoading"
  >
  </ProfileForm>
  <ChangePasswordCard
    v-if="profile && !isLoading"
    ref="changePasswordCardRef"
    :submitting="changePasswordSubmitting"
    @submit="handleChangePassword"
  />
</template>
