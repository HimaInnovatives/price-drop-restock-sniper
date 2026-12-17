import { useState } from "react";

function AddProduct() {
  const [productUrl, setProductUrl] = useState("");
  const [loading, setLoading] = useState(false);
  const [product, setProduct] = useState(null);

  const [minPrice, setMinPrice] = useState("");
  const [maxPrice, setMaxPrice] = useState("");

  const [priceDropEnabled, setPriceDropEnabled] = useState(true);
  const [restockEnabled, setRestockEnabled] = useState(true);

  const [monitoringScope, setMonitoringScope] = useState("original");

  const [message, setMessage] = useState("");
  const [error, setError] = useState("");

  const handleFetchProduct = (e) => {
    e.preventDefault();

    setError("");
    setMessage("");
    setProduct(null);

    let url;

    try {
      url = new URL(productUrl.trim());

      if (!["http:", "https:"].includes(url.protocol)) {
        throw new Error();
      }
    } catch {
      setError("Please enter a valid product URL.");
      return;
    }

    setLoading(true);

    setTimeout(() => {
      setProduct({
        name: "Sample Headphones",
        retailer: url.hostname.replace("www.", ""),
        currentPrice: 1999,
        inStock: true,
        url: productUrl.trim(),
      });

      setLoading(false);
    }, 1200);
  };

  const handleTrackProduct = () => {
    setError("");
    setMessage("");

    if (!product) {
      setError("Please fetch a product first.");
      return;
    }

    if (!minPrice || !maxPrice) {
      setError("Please enter minimum and maximum prices.");
      return;
    }

    if (
      Number(minPrice) <= 0 ||
      Number(maxPrice) <= 0 ||
      Number(minPrice) > Number(maxPrice)
    ) {
      setError("Enter valid prices.");
      return;
    }

    if (!priceDropEnabled && !restockEnabled) {
      setError("Please enable at least one notification preference.");
      return;
    }

    const trackedProduct = {
      id: `local-${Date.now()}`,
      name: product.name,
      retailer: product.retailer,
      currentPrice: product.currentPrice,
      inStock: product.inStock,
      url: product.url,
      minPrice: Number(minPrice),
      maxPrice: Number(maxPrice),
      priceDropEnabled,
      restockEnabled,
      monitoringScope,
    };

    try {
      const existingProducts = JSON.parse(
        localStorage.getItem("trackedProducts") || "[]"
      );

      existingProducts.push(trackedProduct);

      localStorage.setItem(
        "trackedProducts",
        JSON.stringify(existingProducts)
      );

      setMessage("Product added to your Watchlist successfully!");
    } catch {
      setError("Unable to save product in browser storage.");
    }
  };

  return (
    <div>
      <h1>Add Product</h1>

      <p>Paste an e-commerce product URL to start tracking.</p>

      <form onSubmit={handleFetchProduct}>
        <input
          type="url"
          placeholder="Paste product URL here"
          value={productUrl}
          onChange={(e) => setProductUrl(e.target.value)}
          required
          style={{ width: "350px", padding: "8px" }}
        />

        <button type="submit" disabled={loading}>
          {loading ? "Fetching Product..." : "Fetch Product"}
        </button>
      </form>

      {loading && <p>Resolving product URL. Please wait...</p>}

      {product && (
        <div>
          <hr />

          <h2>Product Preview</h2>
          <h3>{product.name}</h3>

          <p>Retailer: {product.retailer}</p>
          <p>Current Price: ₹{product.currentPrice}</p>
          <p>Stock Status: {product.inStock ? "In Stock" : "Out of Stock"}</p>

          <p>
            Product URL:{" "}
            <a href={product.url} target="_blank" rel="noreferrer">
              View Product
            </a>
          </p>

          <hr />

          <h2>Price Range Settings</h2>

          <label>Minimum Price (₹)</label>
          <br />
          <input
            type="number"
            min="0.01"
            step="0.01"
            value={minPrice}
            onChange={(e) => setMinPrice(e.target.value)}
            placeholder="Enter minimum price"
          />

          <br /><br />

          <label>Maximum Price (₹)</label>
          <br />
          <input
            type="number"
            min="0.01"
            step="0.01"
            value={maxPrice}
            onChange={(e) => setMaxPrice(e.target.value)}
            placeholder="Enter maximum price"
          />

          <hr />

          <h2>Notification Preferences</h2>

          <label>
            <input
              type="checkbox"
              checked={priceDropEnabled}
              onChange={(e) => setPriceDropEnabled(e.target.checked)}
            />
            Price-drop notifications: Yes/No
          </label>

          <br />

          <label>
            <input
              type="checkbox"
              checked={restockEnabled}
              onChange={(e) => setRestockEnabled(e.target.checked)}
            />
            Restock notifications: Yes/No
          </label>

          <hr />

          <h2>Product Monitoring Scope</h2>

          <label>
            <input
              type="radio"
              name="scope"
              value="original"
              checked={monitoringScope === "original"}
              onChange={(e) => setMonitoringScope(e.target.value)}
            />
            Original retailer only
          </label>

          <br />

          <label>
            <input
              type="radio"
              name="scope"
              value="all"
              checked={monitoringScope === "all"}
              onChange={(e) => setMonitoringScope(e.target.value)}
            />
            All supported retailers
          </label>

          <br /><br />

          <button type="button" onClick={handleTrackProduct}>
            Track Product
          </button>
        </div>
      )}

      {message && <p style={{ color: "green" }}>{message}</p>}
      {error && <p style={{ color: "red" }}>{error}</p>}
    </div>
  );
}

export default AddProduct;