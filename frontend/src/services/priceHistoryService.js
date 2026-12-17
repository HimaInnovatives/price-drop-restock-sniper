import api from "./api";

// Get price history by product ID
export const getPriceHistory = async (productId) => {
  const response = await api.get(
    `/api/products/${productId}/price-history`
  );

  return response.data;
};