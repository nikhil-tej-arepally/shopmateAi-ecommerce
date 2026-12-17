import { api } from "./client";

export async function fetchCart() {
  const { data } = await api.get("/api/cart");
  return data;
}
export async function addCartItem(productId, quantity = 1) {
  const { data } = await api.post("/api/cart/items", { productId: Number(productId), quantity });
  return data;
}
export async function updateCartItem(id, quantity) {
  const { data } = await api.put(`/api/cart/items/${id}`, { quantity });
  return data;
}
export async function deleteCartItem(id) {
  const { data } = await api.delete(`/api/cart/items/${id}`);
  return data;
}