import { BrowserRouter, Routes, Route, Link } from "react-router-dom";

import Watchlist from "./pages/Watchlist";
import AddProduct from "./pages/AddProduct";
import ProductDetails from "./pages/ProductDetails";
import AlertSettings from "./pages/AlertSettings";
import AlertHistory from "./pages/AlertHistory";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import Dashboard from "./pages/Dashboard";

function App() {
  return (
    <BrowserRouter>
      <h2>Price Drop & Restock Sniper</h2>

      <nav>
        <Link to="/login">Login</Link> {" | "}
        <Link to="/signup">Signup</Link> {" | "}
        <Link to="/dashboard">Dashboard</Link> {" | "}
        <Link to="/">Watchlist</Link> {" | "}
        <Link to="/add-product">Add Product</Link> {" | "}
        <Link to="/alert-settings">Alert Settings</Link> {" | "}
        <Link to="/alert-history">Alert History</Link>
      </nav>

      <hr />

      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/" element={<Watchlist />} />
        <Route path="/add-product" element={<AddProduct />} />
        <Route path="/product-details/:id" element={<ProductDetails />} />
        <Route path="/alert-settings" element={<AlertSettings />} />
        <Route path="/alert-history" element={<AlertHistory />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;