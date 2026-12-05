<script setup>
import { RouterLink, useRouter } from "vue-router";
import { PhShoppingCart } from "@phosphor-icons/vue";
import { formatter } from "@/utils";
import { computed, ref } from "vue";
import { getImageUrl } from "@/utils";
import { useUserStore } from "@/stores/user";
import { fetcher } from "@/libs";
import { useNotificationStore } from "@/stores";
import { notifyCartUpdated } from "@/utils/cartEvents";

const props = defineProps({
  item: {
    type: Object,
    required: true,
  },
  canPurchase: {
    type: Boolean,
    default: true,
  },
});

const userStore = useUserStore();
const router = useRouter();
const notificationStore = useNotificationStore();
const isAuthenticated = computed(() => !!userStore.user.accessToken);
const isSeller = computed(() => userStore.user.userType === "SELLER");
const canPurchase = computed(() => props.canPurchase && !isSeller.value);

const image = props.item.saleItemImages[0]?.fileName
  ? getImageUrl(props.item.saleItemImages[0]?.fileName)
  : "https://media.studio7thailand.com/153361/iPhone_15_Pink.png";

const cardRef = ref(null);
const mouseX = ref(0);
const mouseY = ref(0);

function handleMouseMove(e) {
  const rect = cardRef.value?.getBoundingClientRect();
  if (!rect) return;
  mouseX.value = e.clientX - rect.left;
  mouseY.value = e.clientY - rect.top;
}
function handleMouseLeave() {
  mouseX.value = 0;
  mouseY.value = 0;
}
async function addItemToCart(item) {
  if (!canPurchase.value) {
    return;
  }
  try {
    await fetcher.saleItems.postCart(
      {
        saleItemId: item.id,
        quantity: 1,
      },
      userStore.user.accessToken
    );
    notifyCartUpdated();
    notificationStore.set({
      message: "เพิ่มสินค้าลงตะกร้าแล้ว",
      type: "success",
    });
  } catch (error) {
    const errorMessage = error?.body?.message || "Something went wrong";

    notificationStore.set({
      message: errorMessage,
      type: "error",
    });
  }
}

function pleaseLogin () {
  notificationStore.set({
      message: "Please login",
      type: "error",
    });
  router.push("/signin");
}
</script>

<template>
  <RouterLink
    :to="{ path: `/sale-items/${item.id}`, query: { ...$route.query } }"
    :ref="cardRef"
    class="card shadow-sm hover:shadow-xl hover:shadow-blue-500/10 transition-all duration-300 hover:-translate-y-1 group overflow-hidden"
    @mousemove="handleMouseMove"
    @mouseleave="handleMouseLeave"
    style="--x: {{mouseX}}px; --y: {{mouseY}}px;"
  >
    <div
      class="pointer-events-none absolute inset-0 z-0"
      :style="{
        background: mouseX
          ? `radial-gradient(400px circle at ${mouseX}px ${mouseY}px, rgba(59,130,246,0.15), transparent 70%)`
          : '',
      }"
    ></div>

    <img
      :src="image"
      alt="item image"
      class="w-full max-w-[160px] mx-auto mb-4 drop-shadow-xl transition-transform duration-300 group-hover:scale-105"
    />

    <div class="card-body mt-4 space-y-4 relative z-10">
  <!-- 🔹 ข้อมูลสินค้า -->
  <div class="flex flex-col gap-1">
    <div class="text-base font-semibold text-base-content">
      {{ formatter.displayOrDash(item.brandName) }}
    </div>
    <div class="text-sm text-base-content/80">
      {{ formatter.displayOrDash(item.model) }}
    </div>
    <div class="text-sm text-base-content/80">
      {{ formatter.displayOrDash(item.color) }}
    </div>
  </div>

  <!-- 🔹 สเปค -->
  <div class="flex items-center text-sm text-base-content/80 bg-base-200 px-3 py-1.5 rounded-lg w-fit">
    <span>{{ formatter.displayOrDash(item.ramGb) }}</span>
    <span class="mx-1">/</span>
    <span>{{ formatter.displayOrDash(item.storageGb) }} GB</span>
  </div>

  <!-- 🔹 ราคา -->
  <div class="flex items-center justify-between">
    <div class="text-lg font-bold text-secondary">
      {{ formatter.price(item.price) }}
      <span class="text-sm font-normal ml-1 text-secondary/80">Baht</span>
    </div>

    <!-- 🔹 จำนวนคงเหลือ -->
    <div class="text-sm font-medium text-base-content/70">
      <span v-if="item.quantity > 0">
        Stock: <span class="font-semibold text-base-content">{{ item.quantity }}</span>
      </span>
      <span v-else class="text-error font-semibold">Sold Out</span>
    </div>
  </div>
</div>
    <div class="px-6 pb-6 ">
      <template v-if="item.quantity > 0 && canPurchase">
        <button
          v-if="isAuthenticated"
          type="button"
          class="btn btn-primary w-full flex items-center justify-center gap-2"
          @click.stop.prevent="addItemToCart(item)"
        >
          <PhShoppingCart class="w-5 h-5" />
          Add to cart
        </button>
        <button
          v-else
          type="button"
          class="btn btn-primary w-full flex items-center justify-center gap-2 "
          @click.stop.prevent="pleaseLogin"
        >
          <PhShoppingCart class="w-5 h-5" />
          Add to cart
        </button>
      </template>
      <div
        v-else-if="item.quantity <= 0"
        class="btn btn-secondary disabled w-full flex items-center justify-center gap-2"
      >
        Sold Out
      </div>
    </div>
  </RouterLink>
</template>

<style scoped>
.animate-fade-in {
  animation: fadeIn 0.7s cubic-bezier(0.4, 0, 0.2, 1) both;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
