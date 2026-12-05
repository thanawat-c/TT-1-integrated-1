import { API_CONFIG } from "@/constants";

export const getImageUrl = (fileName) => {
    if (!fileName) return "";
    return `${API_CONFIG.UPLOADS_URL}/${fileName}`;
  };
  