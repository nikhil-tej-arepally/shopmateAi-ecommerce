
import { api } from "./client";

export async function createOrder(shippingAddress) {
  const { data } = await api.post("/api/orders", {
    confirmed: true,
    shippingAddress: shippingAddress
  });

  return data;
}

export async function getMyOrders() {
  const { data } = await api.get("/api/orders/my");
  return data;
}

export async function trackOrder(id) {
  const { data } = await api.get(`/api/orders/${id}/track`);
  return data;
}
