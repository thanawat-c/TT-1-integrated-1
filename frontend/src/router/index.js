import { createRouter, createWebHistory } from "vue-router";
import LandingView from "@/views/LandingView.vue";
import SaleItemView from "@/views/SaleItemView.vue";
import SaleItemDetailView from "@/views/SaleItemDetailView.vue";
import SaleItemAdd from "@/views/SaleItemAddView.vue";
import SaleItemEdit from "@/views/SaleItemEditView.vue";
import SaleItemsListView from "@/views/SaleItemsListView.vue";
import BrandView from "@/views/BrandView.vue";
import BrandEditView from "@/views/BrandEditView.vue";
import BrandAddView from "@/views/BrandAddView.vue";
import RegisterView from "@/views/RegisterView.vue";
import LoginView from "@/views/LoginView.vue";
import EmailVerificationView from "@/views/EmailVerificationView.vue";
import ForgotPasswordView from "@/views/ForgotPasswordView.vue";
import ResetPasswordView from "@/views/ResetPasswordView.vue";
import ProFileEditView from "@/views/ProFileEditView.vue";
import CartView from "@/views/CartView.vue";
import YourOrderView from "@/views/YourOrderView.vue";
import SaleOrdersView from "@/views/SaleOrdersView.vue";
import OrderDetailView from "@/views/OrderDetailView.vue";

const routes = [
  {
    path: "/",
    name: "home",
    component: LandingView,
  },
  {
    path: "/register",
    name: "register",
    component: RegisterView,
  },
  {
    path: "/signin",
    name: "signin",
    component: LoginView,
  },
  {
    path: "/forgot-password",
    name: "forgot-password",
    component: ForgotPasswordView,
  },
  {
    path: "/reset-password",
    name: "reset-password",
    component: ResetPasswordView,
  },
  {
    path: "/verify-email",
    name: "verify-email",
    component: EmailVerificationView,
  },
  {
    path: "/sale-items",
    name: "sale-items",
    component: SaleItemView,
  },
  {
    path: "/sale-items/add",
    name: "sale-item-add",
    component: SaleItemAdd,
  },
  {
    path: "/sale-items/:id",
    name: "sale-item-detail",
    component: SaleItemDetailView,
  },
  {
    path: "/sale-items/:id/edit",
    name: "sale-item-edit",
    component: SaleItemEdit,
  },
  {
    path: "/sale-items/list",
    name: "sale-items-list",
    component: SaleItemsListView
  },
  {
    path: "/brands",
    name: "brands-list",
    component: BrandView
  },
  {
    path: "/brands/add",
    name: "brands-add",
    component: BrandAddView,
  },
  {
    path: "/brands/:id",
    name: "brands-edit",
    component: BrandEditView,
  },
  {
    path: "/profile",
    name: "profile",
    component: ProFileEditView,
  },
  {
    path: "/profile/edit",
    name: "profile-edit",
    component: ProFileEditView,
  },
  {
    path: "/cart",
    name: "cart",
    component: CartView,
  },
  {
    path: "/your-orders",
    name: "your-orders",
    component: YourOrderView,
  },
  {
    path: "/sale-orders",
    name: "sale-orders",
    component: SaleOrdersView,
  },
  {
    path: "/sale-orders/:id",
    name: "order-detail",
    component: OrderDetailView,
  },
];

const router = createRouter({
  history: createWebHistory("/tt1/"),
  routes,
});

export default router;
