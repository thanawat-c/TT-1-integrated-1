<script setup>
import { formatter } from "@/utils";
import { computed, ref } from "vue";
import { getImageUrl } from "@/utils";
import {
  PhPencilLine,
  PhTrash,
  PhPlus,
  PhMinus,
  PhShoppingCart,
} from "@phosphor-icons/vue";
import { useUserStore } from "@/stores/user";
import { fetcher } from "@/libs";
import { useNotificationStore } from "@/stores/notification";
import router from "@/router";
import { notifyCartUpdated } from "@/utils/cartEvents";

const props = defineProps({
  item: {
    type: Object,
    required: true,
  },
  canModify: {
    type: Boolean,
    default: false,
  },
  canPurchase: {
    type: Boolean,
    default: true,
  },
});

const quantity = ref(1);
const userStore = useUserStore();
const notificationStore = useNotificationStore();

defineEmits(["edit", "delete"]);

const hoveredIndex = ref(null);
const images = computed(() => {
  if (props.item.saleItemImages && props.item.saleItemImages.length > 0) {
    return [...props.item.saleItemImages].sort(
      (a, b) => a.imageViewOrder - b.imageViewOrder
    );
  }
  return [];
});

const selectedImageIndex = ref(0);

const mainImage = computed(() => {
  if (
    images.value.length > 0 &&
    selectedImageIndex.value < images.value.length
  ) {
    return images.value[selectedImageIndex.value];
  }
  return images.value[0] || null;
});

const selectImage = (index) => {
  if (index >= 0 && index < images.value.length) {
    selectedImageIndex.value = index;
  }
};

const placeholderImage =
  "https://via.placeholder.com/400x400/6b7280/ffffff?text=No+Image";

const increaseQuantity = () => {
  if (quantity.value < props.item.quantity) {
    quantity.value++;
  }
};
const decreaseQuantity = () => {
  if (quantity.value > 1) {
    quantity.value--;
  }
};

const addToCart = async () => {

  if (!userStore.user.accessToken) {
    notificationStore.set({
      message: "te",
      type: "error",
    });
    router.push("/signin"); 
    return;
  }

  try {
    const cart = await fetcher.saleItems.getCart(userStore.user.accessToken);

    const cartItem = cart.sellers
      .flatMap((seller) => seller.items)
      .find((i) => i.saleItemId === props.item.id);

    const alreadyInCartQty = cartItem ? cartItem.quantity : 0;

    const totalQuantity = alreadyInCartQty + quantity.value;
    
    if (quantity.value > props.item.quantity || totalQuantity > props.item.quantity) {
      notificationStore.set({
        message: `คุณเลือกเกินจำนวนสต็อก! เหลือ ${props.item.quantity - alreadyInCartQty} ชิ้น`,
        type: "error",
      });
      return;
    }
    if (cartItem) {
      await fetcher.saleItems.updateQuantity(
        totalQuantity,
        userStore.user.accessToken,
        cartItem.cartItemId
      );
    } else {
      await fetcher.saleItems.postCart(
        {
          saleItemId: props.item.id,
          quantity: quantity.value,
        },
        userStore.user.accessToken
      );
    }

    notifyCartUpdated();

    notificationStore.set({
      message: "เพิ่มสินค้าเรียบร้อย",
      type: "success",
    });
    
  } catch (error) {
    console.error(error);
    notificationStore.set({
      message: "เกิดข้อผิดพลาด",
      type: "error",
    });
  }
};
</script>

<template>
  <div class="pt-5 pb-12">
    <div class="flex gap-8 flex-col md:flex-row">
      <div class="flex-1">
        <div
          class="bg-white/5 backdrop-blur-xl border border-white/10 rounded-2xl p-6 shadow-lg"
        >
          <div class="flex flex-col items-center">
            <!-- รูปภาพหลัก -->
            <div class="relative w-full max-w-md mb-6 group">
              <img
                v-if="mainImage"
                :src="getImageUrl(mainImage.fileName)"
                :alt="mainImage.fileName"
                class="w-full h-auto object-contain transition-transform duration-300 group-hover:scale-105"
              />
              <img
                v-else
                :src="placeholderImage"
                alt="No Image"
                class="w-full h-auto object-contain transition-transform duration-300 group-hover:scale-105 opacity-50"
              />
              <div
                class="absolute inset-0 bg-gradient-to-t from-gray-900/20 to-transparent opacity-0 group-hover:opacity-100 transition-opacity"
              ></div>
            </div>

            <!-- รูปภาพย่อ -->
            <div class="flex gap-4 flex-wrap justify-center">
              <button
                v-for="(img, idx) in images"
                :key="img.id || idx"
                @click="selectImage(idx)"
                class="w-20 h-20 border transition-all duration-200 hover:border-blue-400 hover:shadow-lg hover:shadow-blue-500/20 relative cursor-pointer"
                :class="
                  selectedImageIndex === idx
                    ? 'border-blue-400 shadow-lg shadow-blue-500/20'
                    : 'border-white/10 bg-white/5'
                "
              >
                <img
                  :src="getImageUrl(img.fileName)"
                  :alt="img.fileName"
                  class="w-full h-full object-contain"
                />
                <!-- ลำดับรูปภาพ -->
                <div
                  class="absolute top-1 left-1 bg-primary text-primary-content text-xs px-1 py-0.5 rounded-full"
                >
                  {{ img.imageViewOrder }}
                </div>

                <!-- ชื่อไฟล์ -->
                <div
                  :class="[
                    'absolute left-1 right-1 text-white bg-black bg-opacity-70 text-xs px-2 py-1 rounded',
                    hoveredIndex !== idx ? 'truncate' : '',
                  ]"
                  @mouseenter="hoveredIndex = idx"
                  @mouseleave="hoveredIndex = null"
                >
                  {{ img.originalFileName || "รูปภาพ" }}
                </div>

                <!-- สถานะที่เลือก -->
                <div
                  v-if="selectedImageIndex === idx"
                  class="absolute top-1 right-1 bg-blue-500 text-white text-xs px-1 py-0.5 rounded-full"
                >
                  ✓
                </div>
              </button>

              <!-- แสดงช่องว่างสำหรับรูปภาพที่ยังไม่มี -->
              <div
                v-for="i in Math.max(0, 4 - images.length)"
                :key="`empty-${i}`"
                class="w-20 h-20 border border-white/10 bg-white/5 p-2 flex items-center justify-center text-gray-400"
              >
                <div class="text-center">
                  <div class="text-2xl mb-1">📷</div>
                  <div class="text-xs">ว่าง</div>
                </div>
              </div>
            </div>

            <!-- ข้อความแสดงจำนวนรูปภาพ -->
            <div class="text-sm text-gray-400 mt-3">
              รูปภาพ {{ images.length }}/4
            </div>
          </div>
        </div>
      </div>

      <div class="itbms-row flex-1 space-y-6">
        <div class="backdrop-blur-xl border border-base-100/10 rounded-2xl p-6 shadow-lg">
          <div class="mb-6">
            <h1 class="text-2xl font-bold text-base-content mb-2">{{ formatter.displayOrDash(item.brandName) }}</h1>
            <p class="text-lg text-base-content/80">{{ formatter.displayOrDash(item.model) }}</p>
          </div>

          <div class="mb-6">
            <div class="text-3xl font-bold text-secondary">
              {{ formatter.price(item.price) }}
              <span class="text-base font-normal ml-1 text-secondary/80">Baht</span>
            </div>
          </div>

          <div class="mb-6">
            <h2 class="text-sm font-medium text-base-content/80 mb-2">Description</h2>
            <p class="text-base-content/80 leading-relaxed">{{ formatter.displayOrDash(item.description) }}</p>
          </div>

          <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div class="bg-white/5 p-4">
              <div class="text-sm font-medium text-base-content/80 mb-1">RAM</div>
              <div class="text-base-content/80">
                {{ formatter.displayOrDash(item.ramGb) }}
                <span v-if="item.ramGb != null" class="text-sm text-base-content/60">GB</span>
              </div>
            </div>

            <div class="bg-white/5 p-4">
              <div class="text-sm font-medium text-base-content/80 mb-1">Screen Size</div>
              <div class="text-base-content/80">
                {{ formatter.displayOrDash(item.screenSizeInch) }}
                <span v-if="item.screenSizeInch != null" class="text-sm text-base-content/60">inch</span>
              </div>
            </div>

            <div class="bg-white/5 p-4">
              <div class="text-sm font-medium text-base-content/80 mb-1">Storage</div>
              <div class="text-base-content/80">
                {{ formatter.displayOrDash(item.storageGb) }}
                <span v-if="item.storageGb != null" class="text-sm text-base-content/60">GB</span>
              </div>
            </div>

            <div class="bg-white/5 p-4">
              <div class="text-sm font-medium text-base-content/80 mb-1">Color</div>
              <div class="text-base-content/80">{{ formatter.displayOrDash(item.color) }}</div>
            </div>

            <div class="bg-white/5 p-4">
              <div class="text-sm font-medium text-base-content/80 mb-1">Quantity</div>
              <div class="text-base-content/80">{{ formatter.displayOrDash(item.quantity) }}</div>
            </div>
          </div>

          <div v-if="props.canPurchase">
            <div class="flex gap-3 mt-6 items-center">
              <button @click="decreaseQuantity" class="btn btn-sm btn-outline" :disabled="quantity <= 1">
                <PhMinus class="w-4 h-4" />
              </button>
              <input type="number" v-model="quantity" min="1" :max="item.quantity" class="w-16 text-center input input-bordered" />
              <button @click="increaseQuantity" class="btn btn-sm btn-outline" :disabled="quantity >= item.quantity">
                <PhPlus class="w-4 h-4" />
              </button>
              <span class="text-sm text-gray-500">(Stock: {{ item.quantity }})</span>
            </div>

            <button @click="addToCart" class="btn btn-primary w-full mt-4 flex items-center justify-center gap-2" v-if="item.quantity > 0">
              <PhShoppingCart class="w-5 h-5" /> Add to cart
            </button>
            <RouterLink class="btn btn-secondary disabled w-full mt-4 flex items-center justify-center gap-2" v-else > Sold Out</RouterLink>
          </div>

        </div>


        <div
          v-if="props.canModify"
          class="backdrop-blur-xl border border-base-100/10 rounded-2xl p-6 shadow-lg"
        >
          <div class="flex gap-4">
            <button
              @click="$emit('edit')"
              class="itbms-edit-button btn btn-primary flex-1"
            >
              <PhPencilLine class="w-5 h-5 mr-2" />
              Edit
            </button>
            <button
              @click="$emit('delete')"
              class="itbms-delete-button btn btn-error flex-1"
            >
              <PhTrash class="w-5 h-5 mr-2" />
              Delete
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.group:hover .group-hover\:scale-105 {
  transform: scale(1.05);
}
</style>
