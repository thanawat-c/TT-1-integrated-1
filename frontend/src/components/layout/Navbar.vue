<script setup>
import {
  PhUserCircle,
  PhShoppingCart,
  PhMagnifyingGlass,
  PhList,
  PhX,
  PhUser,
  PhStorefront,
  PhShoppingBag
} from "@phosphor-icons/vue";
import { ref, computed, watch, onMounted, onUnmounted } from "vue";
import { useRoute } from "vue-router";
import { useFilterStore } from "@/stores";
import { useUserStore } from "@/stores/user";
import { fetcher } from "@/libs";
import router from "@/router";
import { useNotificationStore } from "@/stores";

const route = useRoute();
const filterStore = useFilterStore();
const userStore = useUserStore();
const notificationStore = useNotificationStore();


const isHome = computed(() => route.path === "/");
const isSaleItemsPage = computed(() => route.path === "/sale-items");

const iconClass = computed(() =>
  isHome.value ? "text-blue-500" : "text-blue-900"
);

const mobileMenuOpen = ref(false);
const searchKeyword = ref(filterStore.filter.searchKeyword || "");
const accountMenuOpen = ref(false);

const nickname = computed(() => userStore.user.nickname);
const type = computed(() => userStore.user.userType);
const isSeller = computed(() => type.value === "SELLER");

const isLoggedIn = computed(() => !!userStore.user.accessToken);
const showCartIcon = computed(() => !isSeller.value );

const cartData = ref({ sellers: [] });
const orders = ref([]);

const cartItemCount = computed(() => {
  if (!cartData.value || !Array.isArray(cartData.value.sellers)) return 0;
  return cartData.value.sellers.reduce((sum, seller) => {
    const sellerItems = Array.isArray(seller.items) ? seller.items : [];
    const sellerTotal = sellerItems.reduce(
      (itemSum, item) => itemSum + item.quantity,
      0
    );
    return sum + sellerTotal;
  }, 0);
});

onMounted(async () => {
  if (isLoggedIn.value && !isSeller.value) {
    await fetchItems();
    await fetchOrder();
  }
  if (typeof window !== "undefined") {
    window.addEventListener("cart:updated", handleCartUpdated);
  }
});



const pageInfo = ref({
  page: 0,
  size: 5,
  totalPages: 0,
  sort: "orderDate,desc",
});

const fetchOrder = async () => {
  try {
    const res = await fetcher.order.getOrdersSeller(
      userStore.user.id,
      userStore.user.accessToken,
      pageInfo.value.page,
      pageInfo.value.size,
      pageInfo.value.sort
    );
    orders.value = res || { sellers: [] };
  } catch {
    notificationStore.set({
      essage: "Failed to fetch order",
       type: "error",
     });

  }
};

const newOrderCount = computed(
  () => orders.value?.content?.filter((order) => order.orderView === false).length || 0
);

const fetchItems = async () => {
  if (!isLoggedIn.value || isSeller.value) {
    cartData.value = { sellers: [] };
    return;
  }
  try {
    const response = await fetcher.saleItems.getCart(
      userStore.user.accessToken
    );

    cartData.value = response || { sellers: [] };
  } catch {
    cartData.value = { sellers: [] };
  }
};

const handleCartUpdated = async () => {
  if (!isLoggedIn.value || isSeller.value) {
    cartData.value = { sellers: [] };
    return;
  }
  await fetchItems();
};

watch(
  () => userStore.user.accessToken,
  async (token) => {
    if (token && !isSeller.value) {
      await fetchItems();
    } else {
      cartData.value = { sellers: [] };
    }
  }
);

watch(
  () => isSeller.value,
  async (seller) => {
    if (seller) {
      cartData.value = { sellers: [] };
    } else if (isLoggedIn.value) {
      await fetchItems();
    }
  }
);

const handleCartClick = (event) => {
  if (isLoggedIn.value && cartItemCount.value === 0) {
    event.preventDefault();
  }
};

const handleMobileCartClick = (event) => {
  if (isLoggedIn.value && cartItemCount.value === 0) {
    event.preventDefault();
    return;
  }
  toggleMobileMenu();
};

watch(
  () => filterStore.filter.searchKeyword,
  (newKeyword) => {
    searchKeyword.value = newKeyword || "";
  }
);

function toggleMobileMenu() {
  mobileMenuOpen.value = !mobileMenuOpen.value;
}

function handleSearch() {
  if (isSaleItemsPage.value) {
    filterStore.updateSearchKeyword(searchKeyword.value);
  }
}

function handleClearSearch() {
  searchKeyword.value = "";
  if (isSaleItemsPage.value) {
    filterStore.clearSearch();
  }
}

function handleKeyPress(event) {
  if (event.key === "Enter") {
    handleSearch();
  }
}

async function toggleAccountMenu() {
  accountMenuOpen.value = !accountMenuOpen.value;
  if (accountMenuOpen.value && type.value === "SELLER") {
    await fetchOrder();
  }
}

function closeAccountMenu() {
  accountMenuOpen.value = false;
}

function handleClickOutside(event) {
  if (accountMenuOpen.value) {
    const accountButton = event.target.closest("button");
    const accountMenu = event.target.closest(".account-menu");
    if (!accountButton && !accountMenu) {
      accountMenuOpen.value = false;
    }
  }
}

onMounted(() => {
  document.addEventListener("click", handleClickOutside);
});

onUnmounted(() => {
  document.removeEventListener("click", handleClickOutside);
  if (typeof window !== "undefined") {
    window.removeEventListener("cart:updated", handleCartUpdated);
  }
});

async function logout() {
  await fetcher.auth.logout(userStore.user.accessToken);
  userStore.clearUser();

  closeAccountMenu();
  router.push("/signin");
}
</script>

<template>
  <nav
    class="navbar fixed top-0 left-0 w-full z-50 bg-white/20 backdrop-blur-xl shadow-lg border-b border-white/10 transition-all duration-300"
  >
    <div
      class="w-full max-w-[1440px] mx-auto px-4 sm:px-6 lg:px-8 flex items-center justify-between h-16"
    >
      <div class="flex items-center gap-4">
        <button
          @click="toggleMobileMenu"
          class="btn btn-ghost btn-circle lg:hidden hover:scale-105 transition-transform"
        >
          <PhList
            size="24"
            weight="regular"
            :class="[iconClass, 'group-hover:text-blue-400 transition-colors']"
          />
        </button>

        <router-link to="/">
          <div
            class="text-2xl font-bold bg-gradient-to-r from-blue-400 to-fuchsia-400 bg-clip-text text-transparent hover:scale-105 transition-transform cursor-pointer drop-shadow"
          >
            ITB MShop
          </div>
        </router-link>
      </div>

      <div class="hidden lg:flex flex-1 justify-center max-w-md mx-8" v-if="isLoggedIn">
        <div class="relative w-full group">
          <input
            v-model="searchKeyword"
            @keypress="handleKeyPress"
            :class="iconClass"
            class="input input-bordered w-full pl-10 pr-10 bg-white/30 focus:bg-white/60 focus:text-blue-900 focus:ring-2 focus:ring-blue-300/40 border-none shadow transition-all duration-200"
            type="text"
            placeholder="Search for phones..."
          />
          <button
            @click="handleSearch"
            class="absolute left-3 top-1/2 -translate-y-1/2 hover:text-blue-300 transition-colors cursor-pointer"
            :class="iconClass"
          >
            <PhMagnifyingGlass size="20" />
          </button>
          <button
            v-if="searchKeyword"
            @click="handleClearSearch"
            class="absolute right-3 top-1/2 -translate-y-1/2 hover:text-red-400 transition-colors"
            :class="iconClass"
          >
            <PhX size="16" />
          </button>
        </div>
      </div>

      <div class="flex items-center gap-2 lg:gap-4">
        <router-link
          v-if="showCartIcon && isLoggedIn"
          :to="isLoggedIn ? '/cart' : '/signin'"
          class="btn btn-ghost btn-circle relative hover:scale-110 transition-transform group"
          :class="{
            'pointer-events-none opacity-50 cursor-not-allowed':
              isLoggedIn && cartItemCount === 0,
          }"
          @click="handleCartClick"
        >
          <PhShoppingCart
            size="24"
            weight="regular"
            :class="[iconClass, 'group-hover:text-blue-400 transition-colors']"
          />
          <span
            class="absolute -top-1 -right-1 badge badge-blue-400 badge-sm animate-pulse"
            >{{ cartItemCount }}</span
          >
        </router-link>
        <div class="relative">
          <button @click="toggleAccountMenu">
            <RouterLink to="/signin" class="flex items-center gap-2">
              <button @click="toggleAccountMenu" class="btn" v-if="!isLoggedIn">
                <PhUserCircle size="24" class="text-blue-900" />
                <p v-if="!isLoggedIn">SIGNIN</p>
              </button>
            </RouterLink>
            <button class="btn" v-if="isLoggedIn">
              <div v-if="isLoggedIn" class="flex items-center gap-1">
                <PhUserCircle size="24" class="text-blue-900" />
                <p>{{ nickname }}</p>
              </div>
            </button>
          </button>

          <div
            v-if="accountMenuOpen"
            class="account-menu absolute right-0 mt-3 w-56 bg-white/95 backdrop-blur-xl rounded-2xl shadow-2xl border border-gray-200 overflow-hidden z-50"
          >
            <ul class="divide-y divide-gray-100">
              <li v-if="isLoggedIn" class="py-1">
                <router-link
                  to="/profile"
                  @click="closeAccountMenu"
                  class="flex items-center gap-3 px-4 py-2 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors"
                >
                  <PhUserCircle size="20" weight="regular" />
                  <span class="font-medium">Profile</span>
                </router-link>
              </li>
              <li v-if="isLoggedIn" class="py-1">
                <router-link
                  v-if="type === 'SELLER'"
                  to="/sale-orders"
                  @click="closeAccountMenu"
                  class="relative flex items-center gap-3 px-4 py-2 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors"
                >
                  <PhStorefront size="20" weight="regular" />
                  <span class="font-medium">Orders</span>

                  <span
                    v-if="newOrderCount > 0"
                    class="absolute right-3 top-2 bg-red-500 text-white text-xs font-bold rounded-full px-2 py-0.5"
                  >
                    {{ newOrderCount }}
                  </span>
                </router-link>

                <router-link
                  v-else-if="type === 'BUYER'"
                  to="/your-orders"
                  @click="closeAccountMenu"
                  class="flex items-center gap-3 px-4 py-2 text-gray-700 hover:bg-blue-50 hover:text-blue-600 transition-colors"
                >
                  <PhShoppingBag size="20" weight="regular" />
                  <span class="font-medium">Your Orders</span>
                </router-link>
              </li>
              <li v-if="isLoggedIn" class="py-1">
                <router-link
                  to="/"
                  @click="logout"
                  class="flex items-center gap-3 px-4 py-2 text-gray-700 hover:bg-red-50 hover:text-red-600 transition-colors"
                >
                  <PhUser size="20" weight="regular" />
                  <span class="font-medium">Logout</span>
                </router-link>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>

    <div
      v-if="mobileMenuOpen"
      class="lg:hidden fixed inset-0 bg-black/40 z-50 backdrop-blur-sm transition-opacity duration-300"
    >
      <div
        class="absolute right-0 top-0 h-full w-64 bg-white/80 shadow-lg backdrop-blur-xl transform transition-transform duration-300"
      >
        <div class="p-4">
          <div class="flex items-center justify-between mb-6">
            <h2 class="text-lg font-semibold text-blue-900">Menu</h2>
            <button
              @click="toggleMobileMenu"
              class="btn btn-ghost btn-circle hover:scale-105 transition-transform"
            >
              <PhList size="24" weight="regular" class="text-blue-900" />
            </button>
          </div>
          <div class="relative mb-6 group">
            <input
              v-model="searchKeyword"
              @keypress="handleKeyPress"
              class="input input-bordered w-full pl-10 pr-10 bg-white text-blue-900 placeholder-blue-400 focus:bg-white focus:ring-2 focus:ring-blue-300/40 border-none shadow transition-all duration-200"
              type="text"
              placeholder="Search for phones..."
            />
            <button
              @click="handleSearch"
              class="absolute left-3 top-1/2 -translate-y-1/2 text-blue-400 group-hover:text-blue-600 transition-colors cursor-pointer"
            >
              <PhMagnifyingGlass size="20" />
            </button>
            <button
              v-if="searchKeyword"
              @click="handleClearSearch"
              class="absolute right-3 top-1/2 -translate-y-1/2 hover:text-red-400 transition-colors text-blue-400"
            >
              <PhX size="16" />
            </button>
          </div>
          <div class="space-y-4">
            <router-link
              v-if="showCartIcon"
              :to="isLoggedIn ? '/cart' : '/signin'"
              @click="handleMobileCartClick"
              class="flex items-center gap-3 p-2 hover:bg-blue-50 rounded-lg transition-colors group"
              :class="{
                'pointer-events-none opacity-50 cursor-not-allowed':
                  isLoggedIn && cartItemCount === 0,
              }"
            >
              <PhShoppingCart
                size="20"
                weight="regular"
                class="text-blue-900 group-hover:text-blue-400 transition-colors"
              />
              <span>Cart</span>
              <span
                class="badge badge-blue-400 badge-sm ml-auto animate-pulse"
                >{{ cartItemCount }}</span
              >
            </router-link>
            <router-link
              to="/register"
              @click="toggleMobileMenu"
              class="flex items-center gap-3 p-2 hover:bg-blue-50 rounded-lg transition-colors group"
            >
              <PhUser
                size="20"
                weight="regular"
                class="text-blue-900 group-hover:text-fuchsia-400 transition-colors"
              />
              <span>Register</span>
            </router-link>
            <router-link
              to="/signin"
              @click="toggleMobileMenu"
              class="flex items-center gap-3 p-2 hover:bg-blue-50 rounded-lg transition-colors group"
            >
              <PhUser
                size="20"
                weight="regular"
                class="text-blue-900 group-hover:text-fuchsia-400 transition-colors"
              />
              <span>Login</span>
            </router-link>
          </div>
        </div>
      </div>
    </div>
  </nav>
</template>
