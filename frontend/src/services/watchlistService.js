import api from "./api";

// Get user's watchlist
export const getWatchlist = async () => {
  const response = await api.get("/api/watchlist");
  return response.data;
};

// Add product to watchlist
export const addToWatchlist = async (watchlistData) => {
  const response = await api.post("/api/watchlist", watchlistData);
  return response.data;
};

// Update watchlist settings
export const updateWatchlist = async (id, watchlistData) => {
  const response = await api.put(
    `/api/watchlist/${id}`,
    watchlistData
  );
  return response.data;
};

// Remove product from watchlist
export const deleteFromWatchlist = async (id) => {
  await api.delete(`/api/watchlist/${id}`);
};