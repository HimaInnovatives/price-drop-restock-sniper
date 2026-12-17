import { Link } from "react-router-dom";

function Dashboard() {
  return (
    <div>
      <h1>Customer Dashboard</h1>

      <p>Welcome to Price Drop & Restock Sniper!</p>
      <p>Track product prices and manage your notifications.</p>

      <h3>Quick Access</h3>

      <ul>
        <li><Link to="/">My Watchlist</Link></li>
        <li><Link to="/add-product">Add Product</Link></li>
        <li><Link to="/alert-settings">Alert Settings</Link></li>
        <li><Link to="/alert-history">Notification History</Link></li>
      </ul>
    </div>
  );
}

export default Dashboard;