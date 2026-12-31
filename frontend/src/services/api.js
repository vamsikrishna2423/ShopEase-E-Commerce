
import axios from "axios";

const API = axios.create({
  baseURL:
    import.meta.env.VITE_API_BASE_URL ||
    "http://localhost:8080/api",
});

API.interceptors.request.use((config) => {
  const method = config.method?.toLowerCase();

  const publicEndpoints = [
    "/products",
    "/categories",
  ];

  const isPublicRequest =
    method === "get" &&
    publicEndpoints.some(
      (endpoint) =>
        config.url === endpoint ||
        config.url.startsWith(endpoint + "?") ||
        config.url.startsWith(endpoint + "/")
    );

  if (!isPublicRequest) {
    const token = localStorage.getItem("token");

    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }

  return config;
});

export default API;
