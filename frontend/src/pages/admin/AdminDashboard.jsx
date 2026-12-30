
import { Link } from "react-router-dom";
import "./AdminDashboard.css";

function AdminDashboard() {
  return (
    <div className="admin-dashboard">
      <div className="admin-dashboard-heading">
        <div>
          <h1>Admin Dashboard</h1>
          <p>Welcome to the ShopEase administration panel.</p>
        </div>
      </div>

      <div className="admin-welcome-card">
        <div>
          <h2>Welcome, Admin!</h2>
          <p>
            Manage your store products, categories and customer orders
            from one place.
          </p>
        </div>
        <div className="admin-welcome-icon">📊</div>
      </div>

      <h2 className="admin-section-title">Management</h2>

      <div className="admin-management-grid">
        <Link to="/admin/products" className="admin-management-card">
          <div className="admin-card-icon">📦</div>
          <h3>Manage Products</h3>
          <p>Add, update and delete products.</p>
          <span>Manage Products →</span>
        </Link>

        <Link to="/admin/categories" className="admin-management-card">
          <div className="admin-card-icon">🏷️</div>
          <h3>Manage Categories</h3>
          <p>Create and manage product categories.</p>
          <span>Manage Categories →</span>
        </Link>

        <Link to="/admin/orders" className="admin-management-card">
          <div className="admin-card-icon">🛒</div>
          <h3>Manage Orders</h3>
          <p>View orders and update their status.</p>
          <span>Manage Orders →</span>
        </Link>
      </div>
    </div>
  );
}

export default AdminDashboard;
