
import axios from "axios";

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8080",
  headers: { "Content-Type": "application/json" }
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem("shopmate_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

export const aiApi = axios.create({
  baseURL: import.meta.env.VITE_AI_BASE_URL || "http://localhost:8001",
  headers: { "Content-Type": "application/json" },
  timeout: 180000
});

aiApi.interceptors.request.use((config) => {
  const token = localStorage.getItem("shopmate_token");
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
