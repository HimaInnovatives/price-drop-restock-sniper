import api from "./api";

// Get all products
export const getAllProducts = async () => {
  const response = await api.get("/api/products");
  return response.data;
};

// Get product by ID
export const getProductById = async (id) => {
  const response = await api.get(`/api/products/${id}`);
  return response.data;
};

// Add a new product
export const addProduct = async (productData) => {
  const response = await api.post("/api/products", productData);
  return response.data;
};