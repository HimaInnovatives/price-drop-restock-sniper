import {
  BrowserRouter,
  Routes,
  Route,
  Link,
  Navigate,
} from "react-router-dom";

import Watchlist from "./pages/Watchlist";
import AddProduct from "./pages/AddProduct";
import ProductDetails from "./pages/ProductDetails";
import AlertSettings from "./pages/AlertSettings";
import AlertHistory from "./pages/AlertHistory";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import Dashboard from "./pages/Dashboard";

// Protect pages that require login
function ProtectedRoute({ children }) {
  const token = sessionStorage.getItem("token");

  if (!token) {
    return <Navigate to="/login" replace />;
  }

  return children;
}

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
        {/* Public routes */}
        <Route path="/login" element={<Login />} />
        <Route path="/signup" element={<Signup />} />

        {/* Protected routes */}
        <Route
          path="/dashboard"
          element={
            <ProtectedRoute>
              <Dashboard />
            </ProtectedRoute>
          }
        />

        <Route
          path="/"
          element={
            <ProtectedRoute>
              <Watchlist />
            </ProtectedRoute>
          }
        />

        <Route
          path="/add-product"
          element={
            <ProtectedRoute>
              <AddProduct />
            </ProtectedRoute>
          }
        />

        <Route
          path="/product-details/:id"
          element={
            <ProtectedRoute>
              <ProductDetails />
            </ProtectedRoute>
          }
        />

        <Route
          path="/alert-settings"
          element={
            <ProtectedRoute>
              <AlertSettings />
            </ProtectedRoute>
          }
        />

        <Route
          path="/alert-history"
          element={
            <ProtectedRoute>
              <AlertHistory />
            </ProtectedRoute>
          }
        />
      </Routes>
    </BrowserRouter>
  );
}

export default App;