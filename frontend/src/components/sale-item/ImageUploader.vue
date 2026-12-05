<script setup>
import { ref, computed, watch } from "vue";
import { getImageUrl } from "@/utils";
import { PhArrowLeft, PhArrowRight, PhTrash } from "@phosphor-icons/vue";
import { useNotificationStore } from "@/stores";

const props = defineProps({
  initialImages: {
    type: Array,
    default: () => [],
  },
  saleItemId: {
    type: Number,
    default: null,
  },
});

const emit = defineEmits(["update:images", "images-changed"]);
const notificationStore = useNotificationStore();

const fileInput = ref(null);
const images = ref([
  { order: 1, preview: null, fileName: null, file: null },
  { order: 2, preview: null, fileName: null, file: null },
  { order: 3, preview: null, fileName: null, file: null },
  { order: 4, preview: null, fileName: null, file: null },
]);

const hoveredIndex = ref(null);

const deletedImages = ref([]);

const movedImages = ref([]);



const canAddMoreImages = computed(() => {
  const currentCount = images.value.filter(
    (img) => img.preview && (img.fileName || img.file) && !img.isDeleted
  ).length;
  return currentCount < 4;
});

const availableImageCount = computed(() => {
  const currentCount = images.value.filter(
    (img) => img.preview && (img.fileName || img.file) && !img.isDeleted
  ).length;
  return 4 - currentCount;
});

const mainImage = computed(() => {
  const mainImg = images.value.find((img) => img.isMain && !img.isDeleted);
  return (
    mainImg ||
    images.value.find((img) => img.preview && (img.fileName || img.file) && !img.isDeleted)
  );
});

const displayImages = computed(() => {
  return images.value;
});

watch(
  () => props.initialImages,
  (newImages) => {
    deletedImages.value = [];
    movedImages.value = [];

    if (newImages && newImages.length > 0) {
      images.value = images.value.map((slot, index) => {
        const existingImage = newImages.find(
          (img) => img.imageViewOrder === index + 1
        );
        if (existingImage) {
          const updatedSlot = {
            ...slot,
            id: existingImage.id,
            fileName: existingImage.fileName,
            originalFileName: existingImage.originalFileName,
            preview: getImageUrl(existingImage.fileName),
            isMain: index === 0,
          };
          return updatedSlot;
        }
        return slot;
      });
    }
  },
  { immediate: true }
);

const handleFileSelect = (event) => {
  const files = Array.from(event.target.files);
  if (files.length === 0) return;

  const invalidFiles = files.filter((file) => !file.type.startsWith("image/"));
  if (invalidFiles.length > 0) {
    notificationStore.set({
      message: "Please select only picture files.",
      type: "error",
    });
    return;
  }

  const oversizedFiles = files.filter((file) => file.size > 2 * 1024 * 1024);
  const validFiles = files.filter((file) => file.size <= 2 * 1024 * 1024);
  
  if (oversizedFiles.length > 0) {
    notificationStore.set({
      message: "The picture file size cannot be larger than 2MB.",
      type: "error",
    });
  }
  
  if (validFiles.length === 0) {
    return;
  }

  const currentImageCount = images.value.filter(
    (img) => img.preview && (img.fileName || img.file)
  ).length;
  const availableSlots = 4 - currentImageCount;

  const filesToUpload = validFiles.slice(0, availableSlots);

  if (validFiles.length > availableSlots) {
    notificationStore.set({
      message: "Maximum 4 pictures are allowed",
      type: "error",
    });
  }

  const emptySlots = images.value
    .map((img, index) => ({ img, index }))
    .filter(({ img }) => !img.preview)
    .slice(0, filesToUpload.length);

  filesToUpload.forEach((file, fileIndex) => {
    if (fileIndex >= emptySlots.length) return;

    const slotIndex = emptySlots[fileIndex].index;

    const reader = new FileReader();
    reader.onload = (e) => {
      images.value[slotIndex] = {
        ...images.value[slotIndex],
        preview: e.target.result,
        fileName: file.name,
        file: file,
        isMain: slotIndex === 0,
      };

      const firstImage = images.value.find((img) => img.preview);
      if (firstImage) {
        firstImage.isMain = true;
      }

      emit("update:images", getImageData());
      emit("images-changed");
    };
    reader.readAsDataURL(file);
  });

  event.target.value = "";
};

const setMainImage = (index) => {
  images.value.forEach((img, i) => {
    img.isMain = i === index;
  });
};

const removeImage = (index) => {
  const imageToRemove = images.value[index];

  const isNewImage = imageToRemove.file && !imageToRemove.id;

  if (isNewImage) {
    images.value[index] = {
      ...images.value[index],
      preview: null,
      fileName: null,
      file: null,
      isMain: false,
    };
  } else {
    if (imageToRemove.preview) {
      const existingDelete = deletedImages.value.find(
        (d) =>
          (d.id && d.id === imageToRemove.id) ||
          (d.fileName && d.fileName === imageToRemove.fileName)
      );

      if (!existingDelete) {
        const deleteInfo = {
          id: imageToRemove.id || null,
          fileName: imageToRemove.fileName,
          originalFileName: imageToRemove.originalFileName,
          order: imageToRemove.order,
          preview: imageToRemove.preview,
        };
        deletedImages.value.push(deleteInfo);
      }
    }

    images.value[index] = {
      ...images.value[index],
      isDeleted: true,
      isMain: false,
    };
  }

  const firstImage = images.value.find((img) => img.preview && !img.isDeleted);
  if (firstImage) {
    firstImage.isMain = true;
  }

  emit("update:images", getImageData());
  emit("images-changed");
};

const undoDeleteImage = (deletedImage) => {
  const originalIndex = images.value.findIndex(img => 
    img.id === deletedImage.id || 
    (img.fileName === deletedImage.fileName && img.isDeleted)
  );
  
  if (originalIndex !== -1) {
    images.value[originalIndex] = {
      ...images.value[originalIndex],
      isDeleted: false,
    };

    const deleteIndex = deletedImages.value.findIndex(
      (d) =>
        (d.id && d.id === deletedImage.id) ||
        (d.fileName && d.fileName === deletedImage.fileName)
    );
    if (deleteIndex !== -1) {
      deletedImages.value.splice(deleteIndex, 1);
    }

    const firstImage = images.value.find((img) => img.preview && !img.isDeleted);
    if (firstImage) {
      firstImage.isMain = true;
    }

    emit("update:images", getImageData());
    emit("images-changed");
  }
};

const moveImage = (index, direction) => {
  if (direction === "up" && index > 0) {
    const temp = { ...images.value[index] };
    images.value[index] = { ...images.value[index - 1] };
    images.value[index - 1] = temp;

    images.value[index].order = index + 1;
    images.value[index - 1].order = index;

    if (temp.id) {
      const existingMove = movedImages.value.find((m) => m.id === temp.id);
      if (existingMove) {
        existingMove.newOrder = index;
      } else {
        movedImages.value.push({
          id: temp.id,
          oldOrder: index + 1, 
          newOrder: index,
        });
      }
    }

    if (images.value[index].id) {
      const existingMove = movedImages.value.find(
        (m) => m.id === images.value[index].id
      );
      if (existingMove) {
        existingMove.newOrder = index + 1;
      } else {
        movedImages.value.push({
          id: images.value[index].id,
          oldOrder: index, 
          newOrder: index + 1,
        });
      }
    }
  } else if (direction === "down" && index < images.value.length - 1) {
    const temp = { ...images.value[index] };
    images.value[index] = { ...images.value[index + 1] };
    images.value[index + 1] = temp;

    images.value[index].order = index + 1;
    images.value[index + 1].order = index + 2;

    if (temp.id) {
      const existingMove = movedImages.value.find((m) => m.id === temp.id);
      if (existingMove) {
        existingMove.newOrder = index + 2;
      } else {
        movedImages.value.push({
          id: temp.id,
          oldOrder: index + 1,
          newOrder: index + 2,
        });
      }
    }

    if (images.value[index].id) {
      const existingMove = movedImages.value.find(
        (m) => m.id === images.value[index].id
      );
      if (existingMove) {
        existingMove.newOrder = index + 1;
      } else {
        movedImages.value.push({
          id: images.value[index].id,
          oldOrder: index + 2, 
          newOrder: index + 1,
        });
      }
    }
  }

  emit("update:images", getImageData());
  emit("images-changed");
};

const getImageData = () => {
  return images.value
    .filter((img) => img.preview && img.file)
    .map((img) => ({
      imageFile: img.file,
      imageViewOrder: img.order,
    }));
};

const getImageDataWithStatus = () => {
  const result = [];

  deletedImages.value.forEach((img) => {
    const deleteInfo = {
      id: img.id || null,
      fileName: img.fileName,
      imageViewOrder: img.order,
      status: "DELETE",
      imageFile: null,
    };
    result.push(deleteInfo);
  });

  images.value.forEach((img) => {
    if (
      img.preview &&
      img.id &&
      !deletedImages.value.find(
        (d) =>
          (d.id && d.id === img.id) ||
          (d.fileName && d.fileName === img.fileName)
      )
    ) {
      const movedImage = movedImages.value.find((m) => m.id === img.id);
      if (movedImage) {
        if (movedImage.newOrder === movedImage.oldOrder) {
          const moveIndex = movedImages.value.findIndex(m => m.id === img.id);
          if (moveIndex !== -1) {
            movedImages.value.splice(moveIndex, 1);
          }

          const onlineInfo = {
            id: img.id,
            fileName: img.fileName,
            imageViewOrder: img.order,
            status: "ONLINE",
            imageFile: null,
          };
          result.push(onlineInfo);
        } else {
          const moveInfo = {
            id: img.id,
            fileName: img.fileName,
            imageViewOrder: movedImage.newOrder,
            status: "MOVE",
            imageFile: null,
          };
          result.push(moveInfo);
        }
      } else {
        const onlineInfo = {
          id: img.id,
          fileName: img.fileName,
          imageViewOrder: img.order,
          status: "ONLINE",
          imageFile: null,
        };
        result.push(onlineInfo);
      }
    }
  });

  images.value.forEach((img) => {
    if (img.preview && img.file && !img.id) {
      const newInfo = {
        id: null,
        fileName: null,
        imageViewOrder: img.order,
        status: "NEW",
        imageFile: img.file,
      };
      result.push(newInfo);
    }
  });

  return result;
};

defineExpose({
  getImageData,
  getImageDataWithStatus,
  clearImages: () => {
    images.value.forEach((img) => {
      img.preview = null;
      img.fileName = null;
      img.file = null;
      img.isMain = false;
    });
    deletedImages.value = [];
    movedImages.value = [];
    emit("update:images", []);
  },
});
</script>

<template>
  <div class="image-uploader">
    <div class="mb-4">
      <label class="font-medium text-base-content flex items-center mb-2">
        รูปภาพ (สูงสุด 4 รูป)
      </label>
      <div class="text-sm text-gray-500 mb-3">
        รูปภาพจะถูกแสดงตามลำดับที่กำหนด (1-4)
      </div>
    </div>

    <div class="mb-6">
      <div
        class="w-full aspect-square bg-base-200 flex items-center justify-center text-2xl text-gray-400 mb-4 shadow-inner rounded-lg overflow-hidden"
      >
        <div v-if="!mainImage" class="text-center">
          <div class="text-4xl mb-2">[CAMERA]</div>
          <div class="text-sm">ไม่มีรูปภาพ</div>
        </div>
        <img
          v-else
          :src="mainImage.preview || getImageUrl(mainImage.fileName)"
          :alt="mainImage.fileName || mainImage.file?.name"
          class="w-full h-full object-cover"
        />
      </div>
    </div>

    <div class="grid grid-cols-4 gap-3 mb-6">
      <div
        v-for="(image, index) in displayImages"
        :key="index"
        class="relative group"
      >
        <div
          class="w-full aspect-square bg-base-200 flex items-center justify-center text-xs text-gray-400 rounded-lg shadow overflow-hidden cursor-pointer border-2 relative"
          :class="[
            image.isMain ? 'border-primary' : 'border-transparent',
            image.isDeleted ? 'border-error opacity-50' : ''
          ]"
          @click="setMainImage(index)"
        >
          <img
            v-if="image.preview"
            :src="image.preview"
            :alt="image.fileName || image.file?.name"
            class="w-full h-full object-cover"
          />
          <div v-else class="text-center">
            <div class="text-2xl mb-1">[CAMERA]</div>
            <div class="text-xs">ว่าง</div>
          </div>
        </div>

        <div
          class="absolute top-1 left-1 bg-primary text-primary-content text-xs px-2 py-1 rounded-full"
        >
          {{ image.order }}
        </div>

        <div
          v-if="image.preview"
          :class="[
            'absolute left-1 right-1 bg-black bg-opacity-70 text-xs px-2 py-1 rounded',
            hoveredIndex !== index ? 'truncate' : '',
            image.isDeleted ? 'text-red-400' : 'text-white'
          ]"
          @mouseenter="hoveredIndex = index"
          @mouseleave="hoveredIndex = null"
        >
          {{ image.originalFileName || image.file?.name || "รูปภาพ" }}
        </div>

        <button
          v-if="image.preview && !image.isDeleted"
          type="button"
          @click="removeImage(index)"
          class="btn btn-error btn-xs absolute top-1 right-1 opacity-0 group-hover:opacity-100 transition-opacity"
        >
          <PhTrash :size="14" />
        </button>

        <button
          v-if="image.preview && image.isDeleted"
          type="button"
          @click="undoDeleteImage({id: image.id, fileName: image.fileName})"
          class="btn btn-success btn-xs absolute top-1 right-1 opacity-0 group-hover:opacity-100 transition-opacity"
        >
          <PhArrowLeft :size="14" />
        </button>

        <div
          v-if="image.preview && !image.isDeleted"
          class="absolute bottom-1 left-1 right-1 flex gap-1"
        >
          <button
            type="button"
            v-if="index > 0"
            @click="moveImage(index, 'up')"
            class="bg-base-300 text-base-content text-xs px-1 py-0.5 rounded opacity-0 group-hover:opacity-100 transition-opacity"
          >
            <PhArrowLeft :size="14" />
          </button>
          <button
            type="button"
            v-if="index < displayImages.length - 1"
            @click="moveImage(index, 'down')"
            class="bg-base-300 text-base-content text-xs px-1 py-0.5 rounded opacity-0 group-hover:opacity-100 transition-opacity"
          >
            <PhArrowRight :size="14" />
          </button>
        </div>
      </div>
    </div>

    <div class="mb-6 mt-10">
      <div class="flex items-center gap-3">
        <input
          ref="fileInput"
          type="file"
          accept="image/*"
          multiple
          class="hidden"
          @change="handleFileSelect"
        />
        <button
          type="button"
          @click="$refs.fileInput.click()"
          class="btn btn-outline btn-primary btn-sm"
          :disabled="!canAddMoreImages"
        >
          <span class="mr-2">[FOLDER]</span>
          เลือกรูปภาพ (หลายรูปได้)
        </button>
        <span v-if="!canAddMoreImages" class="text-sm text-warning">
          ถึงขีดจำกัดรูปภาพแล้ว (4 รูป)
        </span>
        <span v-else class="text-sm text-info">
          สามารถเพิ่มรูปภาพได้อีก {{ availableImageCount }} รูป
        </span>
      </div>
    </div>


  </div>
</template>

<style scoped>
.image-uploader {
  @apply w-full;
}

.group:hover .group-hover\:opacity-100 {
  opacity: 1;
}
</style>
