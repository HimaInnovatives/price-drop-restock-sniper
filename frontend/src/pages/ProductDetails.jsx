import { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import { getProductById } from "../services/productService";
import { getPriceHistory } from "../services/priceHistoryService";

function ProductDetails() {
  const { id } = useParams();

  const [product, setProduct] = useState(null);
  const [priceHistory, setPriceHistory] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    const fetchDetails = async () => {
      try {
        setLoading(true);
        setError("");

        const productData = await getProductById(id);
        setProduct(productData);

        const historyData = await getPriceHistory(id);
        setPriceHistory(historyData);
      } catch (err) {
        setError("Unable to load product details or price history.");
      } finally {
        setLoading(false);
      }
    };

    fetchDetails();
  }, [id]);

  if (loading) return <p>Loading product details...</p>;

  if (error) return <p>{error}</p>;

  if (!product) return <p>Product not found.</p>;

  return (
    <div>
      <h1>Product Details</h1>

      <h2>{product.name}</h2>

      <p>Product ID: {product.id}</p>
      <p>Store Product ID: {product.storeProductId || "N/A"}</p>

      <p>
        Current Price: ₹
        {Number(product.currentPrice).toLocaleString("en-IN")}
      </p>

      <p>
        Stock Status: {product.inStock ? "In Stock" : "Out of Stock"}
      </p>

      <h2>Price History</h2>

      {priceHistory.length === 0 ? (
        <p>No price history available.</p>
      ) : (
        priceHistory.map((history) => (
          <div key={history.id}>
            <p>
              Price: ₹
              {Number(history.price).toLocaleString("en-IN")}
            </p>

            <p>
              Stock: {history.inStock ? "In Stock" : "Out of Stock"}
            </p>

            <p>
              Checked At: {history.checkedAt}
            </p>

            <hr />
          </div>
        ))
      )}
    </div>
  );
}

export default ProductDetails;