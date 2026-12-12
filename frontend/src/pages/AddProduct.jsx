function AddProduct() {
  return (
    <div>
      <h1>Add Product</h1>

      <form>
        <input type="text" placeholder="Enter Product Name" />
        <br /><br />

        <input type="url" placeholder="Enter Product URL" />
        <br /><br />

        <input type="number" placeholder="Enter Target Price" />
        <br /><br />

        <button type="button">Add Product</button>
      </form>
    </div>
  );
}

export default AddProduct;