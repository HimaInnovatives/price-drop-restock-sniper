import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getAllProducts } from "../services/productService";

function Watchlist() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchProducts = async () => {
      // Read temporarily tracked products from localStorage
      let localProducts = [];

      try {
        localProducts = JSON.parse(
          localStorage.getItem("trackedProducts") || "[]"
        );
      } catch {
        localProducts = [];
      }

      try {
        const data = await getAllProducts();

        const backendProducts = Array.isArray(data) ? data : [];

        setProducts([...localProducts, ...backendProducts]);
      } catch (err) {
        setProducts(localProducts);

        if (localProducts.length === 0) {
          setError(
            "Unable to load products. Please check the backend connection."
          );
        }
      } finally {
        setLoading(false);
      }
    };

    fetchProducts();
  }, []);

  if (loading) {
    return <p>Loading products...</p>;
  }

  return (
    <div>
      <h1>My Watchlist</h1>

      <p>View all your tracked products here.</p>

      {error && <p style={{ color: "red" }}>{error}</p>}

      {products.length === 0 ? (
        <p>No products found in your watchlist.</p>
      ) : (
        products.map((product) => (
          <div key={product.id}>
            <h3>{product.name}</h3>

            <p>Retailer: {product.retailer || "Not available"}</p>

            <p>
              Current Price: ₹
              {Number(product.currentPrice).toLocaleString("en-IN")}
            </p>

            <p>
              Minimum Price: ₹{product.minPrice || "Not set"}
            </p>

            <p>
              Maximum Price: ₹{product.maxPrice || "Not set"}
            </p>

            <p>
              Stock Status:{" "}
              {product.inStock ? "In Stock" : "Out of Stock"}
            </p>

            <p>
              Price-drop notifications:{" "}
              {product.priceDropEnabled ? "Yes" : "No"}
            </p>

            <p>
              Restock notifications:{" "}
              {product.restockEnabled ? "Yes" : "No"}
            </p>

            <p>
              Monitoring Scope:{" "}
              {product.monitoringScope === "all"
                ? "All supported retailers"
                : "Original retailer only"}
            </p>

            {product.id && !String(product.id).startsWith("local-") && (
              <Link to={`/product-details/${product.id}`}>
                View Details
              </Link>
            )}

            <hr />
          </div>
        ))
      )}
    </div>
  );
}

export default Watchlist;