
import { api } from "./client";

export async function getProducts(params = {}) {
  const { data } = await api.get("/api/products/search", {
    params
  });
  return data;
}

export async function getProduct(id) {
  const { data } = await api.get(`/api/products/${id}`);
  return data;
}

export async function getCategories() {
  const { data } = await api.get("/api/categories");
  return data;
}
