import { useState } from "react";

function AddProduct() {
  const [productUrl, setProductUrl] = useState("");
  const [error, setError] = useState("");

  const handleFetchProduct = (e) => {
    e.preventDefault();
    setError("");

    try {
      const url = new URL(productUrl.trim());

      if (!["http:", "https:"].includes(url.protocol)) {
        throw new Error();
      }
    } catch {
      setError("Please enter a valid product URL.");
      return;
    }

    setError(
      "Product URL resolution is pending backend API integration. You cannot track this product yet."
    );
  };

  return (
    <div>
      <h1>Add Product</h1>

      <p>Paste an e-commerce product URL to start tracking.</p>

      <p style={{ color: "orange" }}>
        Note: Product URL resolution and product preview are pending
        backend API integration.
      </p>

      <form onSubmit={handleFetchProduct}>
        <input
          type="url"
          placeholder="Paste product URL here"
          value={productUrl}
          onChange={(e) => setProductUrl(e.target.value)}
          required
          style={{ width: "350px", padding: "8px" }}
        />

        <button type="submit">Fetch Product</button>
      </form>

      {error && <p style={{ color: "red" }}>{error}</p>}
    </div>
  );
}

export default AddProduct;