import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getWatchlist } from "../services/watchlistService";

function Watchlist() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchWatchlist = async () => {
      try {
        const data = await getWatchlist();

        setProducts(Array.isArray(data) ? data : []);
      } catch (err) {
        console.error("Watchlist API error:", err);

        setError(
          "Unable to load your watchlist. Please check your login and backend connection."
        );
      } finally {
        setLoading(false);
      }
    };

    fetchWatchlist();
  }, []);

  if (loading) {
    return <p>Loading watchlist...</p>;
  }

  return (
    <div>
      <h1>My Watchlist</h1>

      <p>View all your tracked products here.</p>

      {error && <p style={{ color: "red" }}>{error}</p>}

      {products.length === 0 && !error ? (
        <p>No products found in your watchlist.</p>
      ) : (
        products.map((product) => (
          <div key={product.id}>
            <h3>{product.productName}</h3>

            <p>Store Product ID: {product.storeProductId || "Not available"}</p>

            <p>
              Current Price: ₹
              {Number(product.currentPrice).toLocaleString("en-IN")}
            </p>

            <p>
              Minimum Price: ₹
              {product.minPrice ?? "Not set"}
            </p>

            <p>
              Maximum Price: ₹
              {product.maxPrice ?? "Not set"}
            </p>

            <p>
              Stock Status: {product.inStock ? "In Stock" : "Out of Stock"}
            </p>

            <p>
              Price-drop notifications: {product.notifyDrop ? "Yes" : "No"}
            </p>

            <p>
              Restock notifications: {product.notifyRestock ? "Yes" : "No"}
            </p>

            <p>
              Entry Status: {product.active ? "Active" : "Inactive"}
            </p>

            <Link to={`/product-details/${product.productId}`}>
              View Product Details
            </Link>

            <hr />
          </div>
        ))
      )}
    </div>
  );
}

export default Watchlist;