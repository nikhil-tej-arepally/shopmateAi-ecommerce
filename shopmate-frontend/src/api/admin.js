
import { api } from "./client";

// Product management
export async function getAdminProducts(params = {}) {
  const { data } = await api.get("/api/admin/products", { params });
  return data;
}

export async function addProduct(product) {
  const { data } = await api.post("/api/admin/products", product);
  return data;
}

export async function updateProduct(id, product) {
  const { data } = await api.put(`/api/admin/products/${id}`, product);
  return data;
}

export async function deleteProduct(id) {
  const { data } = await api.delete(`/api/admin/products/${id}`);
  return data;
}

// Dashboard
export async function getAdminDashboard() {
  const { data } = await api.get("/api/admin/dashboard");
  return data;
}

// Customers
export async function getAdminCustomers(params = {}) {
  const { data } = await api.get("/api/admin/customers", { params });
  return data;
}

// Orders
export async function getAdminOrders(params = {}) {
  const { data } = await api.get("/api/admin/orders", { params });
  return data;
}

export async function updateAdminOrderStatus(id, status) {
  const { data } = await api.patch(`/api/admin/orders/${id}/status`, { status });
  return data;
}

// Sales
export async function getAdminSales(params = {}) {
  const { data } = await api.get("/api/admin/analytics/sales", {
    params
  });
  return data;
}
