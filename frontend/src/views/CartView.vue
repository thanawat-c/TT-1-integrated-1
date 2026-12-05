<script setup>
import { ref, onMounted, computed, watch } from "vue";
import { useRouter } from "vue-router";
import { useNotificationStore } from "@/stores";
import { fetcher } from "@/libs";
import CartItemRow from "@/components/cart/CartItemRow.vue";
import { useUserStore } from "@/stores/user";
import CartTotal from "@/components/cart/CartTotal.vue";
import ConfirmDialog from "../components/shared/ConfirmDialog.vue";
import { notifyCartUpdated } from "@/utils/cartEvents";

const notificationStore = useNotificationStore();
const router = useRouter();
const userStore = useUserStore();

const items = ref({ sellers: [] });
const showConfirmDialog = ref(false);
const itemremove = ref(0);
const warningMessage = ref("");
const selectedCartItemIds = ref(new Set());
const selectAllCheckbox = ref(null);

onMounted(async () => {
  await fetchItems();
});

const fetchItems = async ({ notify = false } = {}) => {
  if (!userStore.user.accessToken || userStore.user.userType === "SELLER") {
    items.value = { sellers: [] };
    selectedCartItemIds.value = new Set();
    return;
  }

  const response = await fetcher.saleItems.getCart(userStore.user.accessToken);
  items.value = response || { sellers: [] };
  const existingIds = new Set(
    items.value?.sellers?.flatMap((seller) =>
      seller.items?.map((item) => item.cartItemId) || []
    ) || []
  );
  selectedCartItemIds.value = new Set(
    [...selectedCartItemIds.value].filter((id) => existingIds.has(id))
  );
  if (notify) {
    notifyCartUpdated();
  }
};

const allCartItems = computed(
  () =>
    items.value?.sellers?.flatMap((seller) => seller.items || []) || []
);

const allCartItemIds = computed(() =>
  allCartItems.value.map((item) => item.cartItemId)
);

const isAllSelected = computed(
  () =>
    allCartItemIds.value.length > 0 &&
    selectedCartItemIds.value.size === allCartItemIds.value.length
);

const isSelectAllIndeterminate = computed(
  () =>
    selectedCartItemIds.value.size > 0 &&
    selectedCartItemIds.value.size < allCartItemIds.value.length
);

watch([isSelectAllIndeterminate, isAllSelected, selectAllCheckbox], () => {
  if (selectAllCheckbox.value) {
    selectAllCheckbox.value.indeterminate = isSelectAllIndeterminate.value;
  }
});

const updateSelection = (updater) => {
  const next = new Set(selectedCartItemIds.value);
  updater(next);
  selectedCartItemIds.value = next;
};

const toggleSelectAll = (event) => {
  if (event.target.checked) {
    updateSelection((next) => {
      allCartItemIds.value.forEach((id) => next.add(id));
    });
  } else {
    selectedCartItemIds.value = new Set();
  }
};

const toggleSellerSelection = (seller) => {
  const sellerItemIds = seller.items?.map((item) => item.cartItemId) || [];
  const allSelected = sellerItemIds.every((id) =>
    selectedCartItemIds.value.has(id)
  );

  if (allSelected) {
    updateSelection((next) => {
      sellerItemIds.forEach((id) => next.delete(id));
    });
  } else {
    updateSelection((next) => {
      sellerItemIds.forEach((id) => next.add(id));
    });
  }
};

const toggleItemSelection = (cartItemId) => {
  const hasItem = selectedCartItemIds.value.has(cartItemId);
  updateSelection((next) => {
    if (hasItem) {
      next.delete(cartItemId);
    } else {
      next.add(cartItemId);
    }
  });
};

const isSellerFullySelected = (seller) => {
  const sellerItemIds = seller.items?.map((item) => item.cartItemId) || [];
  if (!sellerItemIds.length) return false;
  return sellerItemIds.every((id) => selectedCartItemIds.value.has(id));
};

const isSellerIndeterminate = (seller) => {
  const sellerItemIds = seller.items?.map((item) => item.cartItemId) || [];
  if (!sellerItemIds.length) return false;
  const selectedCount = sellerItemIds.filter((id) =>
    selectedCartItemIds.value.has(id)
  ).length;
  return selectedCount > 0 && selectedCount < sellerItemIds.length;
};

const selectedOrderItemsBySeller = computed(() => {
  const selectionMap = new Map();
  items.value?.sellers?.forEach((seller) => {
    const selectedItems = seller.items?.filter((item) =>
      selectedCartItemIds.value.has(item.cartItemId)
    );
    if (selectedItems && selectedItems.length) {
      selectionMap.set(seller.sellerId, selectedItems);
    }
  });
  return selectionMap;
});

const handleDeleteConfirm = async () => {
  try {
    await fetcher.saleItems.removeItem(
      itemremove.value,
      userStore.user.accessToken
    );
    notificationStore.set({
      message: "The item has been deleted.",
      type: "success",
    });
    await fetchItems({ notify: true });
  } catch {
    notificationStore.set({
      message: "An error has occurred, the item does not exist.",
      type: "error",
    });
  } finally {
    showConfirmDialog.value = false;
    itemremove.value = 0;
  }
};

const handleDeleteCancel = () => {
  showConfirmDialog.value = false;
};

const increase = async (payload) => {
  if (payload.quantity + 1 > payload.availableQuantity) {
    notificationStore.set({
      message: "Cannot add more. Stock limit reached.",
      type: "error",
    });
    return;
  }
  payload.quantity += 1;
  try {
    await fetcher.saleItems.updateQuantity(
      payload.quantity,
      userStore.user.accessToken,
      payload.cartItemId
    );
  } catch  {
    notificationStore.set({
      message: "Failed to increase quantity.",
      type: "error",
    });

  }
};


const decrease = async (payload) => {
  itemremove.value = payload.cartItemId;

  if (payload.quantity - 1 === 0) {
    warningMessage.value = "Do you want to remove the sale item from the cart?";
    showConfirmDialog.value = true;
    return;
  }
  payload.quantity -= 1;
  try {
    await fetcher.saleItems.updateQuantity(
      payload.quantity,
      userStore.user.accessToken,
      payload.cartItemId
    );
    notifyCartUpdated();
  } catch {
    notificationStore.set({
      message: "Failed to update quantity.",
      type: "error",
    });
  }
};

const placeOrder = async (data) => {
  try {
    if (!selectedOrderItemsBySeller.value.size) {
      notificationStore.set({
        message: "Please select at least one item to place an order.",
        type: "error",
      });
      return;
    }
    const now = new Date();
    const localISOTime = new Date(now.getTime() + 7 * 60 * 60 * 1000)
      .toISOString()
      .slice(0, -1);

    for (const seller of items.value.sellers || []) {
      const orderItems = selectedOrderItemsBySeller.value.get(
        seller.sellerId
      );

      if (!orderItems || !orderItems.length) {
        continue;
      }

      const payload = {
        buyerId: userStore.user.id,
        sellerId: seller.sellerId,
        orderDate: localISOTime,
        shippingAddress: data.shipAddress,
        orderNote: data.note,
        orderItems,
      };
      await fetcher.saleItems.placeOrder(payload, userStore.user.accessToken);

      for (const eachItem of orderItems) {
        await fetcher.saleItems.removeItem(
          eachItem.cartItemId,
          userStore.user.accessToken
        );
      }
    }

    notificationStore.set({
      message: "Your order has been successfully processed.",
      type: "success",
    });

    selectedCartItemIds.value = new Set();
    await fetchItems({ notify: true });
  } catch (error) {
    console.error(error);
    notificationStore.set({
      message: "Failed to place order.",
      type: "error",
    });
  }
};
</script>

<template>
  <div class="container mx-auto p-6 flex flex-col lg:flex-row gap-6">
    <div
      class="flex-1 bg-white p-6 rounded-2xl shadow-sm border border-gray-100"
    >
      <h2
        class="text-2xl font-semibold mb-6 flex items-center gap-2 text-gray-700"
      >
        🛍️ Shopping Cart
      </h2>

      <div class="flex items-center mb-4 px-1">
        <input
          type="checkbox"
          ref="selectAllCheckbox"
          class="w-4 h-4 accent-indigo-500 cursor-pointer"
          :checked="isAllSelected"
          @change="toggleSelectAll"
        />
        <label
          class="ml-2 text-gray-700 font-medium select-none"
          >Select All</label
        >
      </div>

      <ConfirmDialog
        :show="showConfirmDialog"
        :message="warningMessage"
        :title="'Delete Confirmation'"
        confirmText="Confirm"
        cancelText="Cancel"
        @confirm="handleDeleteConfirm"
        @cancel="handleDeleteCancel"
      />

      <div
        v-if="items?.sellers?.length"
        class="space-y-6 divide-y divide-gray-100"
      >
        <CartItemRow
          v-for="cart in items.sellers"
          :key="cart.sellerId"
          :item="cart"
          :selected-item-ids="Array.from(selectedCartItemIds)"
          :seller-selected="isSellerFullySelected(cart)"
          :seller-indeterminate="isSellerIndeterminate(cart)"
          @inc="increase"
          @dec="decrease"
          @toggle-seller="toggleSellerSelection(cart)"
          @toggle-item="toggleItemSelection"
        />
      </div>

      <div
        v-else
        class="text-center text-gray-500 py-16 flex flex-col items-center justify-center"
      >
        <img
          src="https://cdn-icons-png.flaticon.com/512/2038/2038854.png"
          alt="Empty cart"
          class="w-24 h-24 mb-4 opacity-70"
        />
        <p class="text-lg">Your cart is empty.</p>
        <button
          @click="router.push('/sale-items')"
          class="mt-4 bg-indigo-600 hover:bg-indigo-700 text-white px-5 py-2 rounded-xl transition-all"
        >
          Continue Shopping
        </button>
      </div>
    </div>

    <div
      class="w-full lg:w-1/3 bg-white p-6 rounded-2xl shadow-sm border border-gray-100 h-fit sticky top-6"
    >
      <CartTotal
        :item="items"
        :selected-item-ids="Array.from(selectedCartItemIds)"
        @placeorder="placeOrder"
      />
    </div>
  </div>
</template>
