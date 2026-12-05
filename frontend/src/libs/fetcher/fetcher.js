import SaleItem from "./resources/sale-item";
import Brand from "./resources/brand";
import Request from "./request";
import UserResource from "./resources/user";  
import { API_CONFIG } from "@/constants";
import auth from "./resources/auth";
import order from "./resources/order";

const baseUrl = API_CONFIG.BASE_URL;
const request = new Request(baseUrl);

export const fetcher = {
  saleItems: new SaleItem(request),
  brands: new Brand(request),
  users: new UserResource(request),
  auth: new auth(request),
  order: new order(request)
};
