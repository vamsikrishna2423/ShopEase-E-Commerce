
import { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import API from "../services/api";
import "./Orders.css";

function Orders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;

    const fetchOrders = async () => {
      try {
        const response = await API.get("/orders");

        if (!ignore) {
          setOrders(response.data);
        }
      } catch (error) {
        console.error("Error fetching orders:", error);

        if (!ignore) {
          setError("Unable to load orders.");
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    };

    fetchOrders();

    return () => {
      ignore = true;
    };
  }, []);

  if (loading) {
    return (
      <div className="orders-message">
        <h2>Loading orders...</h2>
      </div>
    );
  }

  if (error) {
    return (
      <div className="orders-message">
        <h2>{error}</h2>
      </div>
    );
  }

  return (
    <div className="orders-page">
      <div className="orders-heading">
        <h1>My Orders</h1>
        <p>View and manage your ShopEase purchases.</p>
      </div>

      {orders.length === 0 ? (
        <div className="empty-orders">
          <div className="empty-orders-icon">📦</div>
          <h2>No Orders Yet</h2>
          <p>You haven't placed any orders yet.</p>

          <Link to="/products" className="shop-products-btn">
            Start Shopping
          </Link>
        </div>
      ) : (
        <div className="orders-list">
          {orders.map((order) => (
            <div className="order-card" key={order.orderId}>
              <div className="order-card-header">
                <div>
                  <p className="order-label">Order ID</p>
                  <h3>#{order.orderId}</h3>
                </div>

                <span
                  className={`order-status status-${String(
                    order.status
                  ).toLowerCase()}`}
                >
                  {order.status}
                </span>
              </div>

              <div className="order-card-details">
                <div className="order-detail">
                  <span>Total Amount</span>
                  <strong>
                    ₹{Number(order.totalPrice).toLocaleString("en-IN")}
                  </strong>
                </div>

                <div className="order-detail">
                  <span>Payment Method</span>
                  <strong>{order.paymentMethod}</strong>
                </div>

                <div className="order-detail">
                  <span>Payment Status</span>
                  <strong>{order.paymentStatus}</strong>
                </div>

                <div className="order-detail">
                  <span>Order Date</span>
                  <strong>
                    {new Date(order.orderDate).toLocaleString("en-IN")}
                  </strong>
                </div>
              </div>

              <div className="order-card-footer">
                <Link
                  to={`/orders/${order.orderId}`}
                  className="view-order-btn"
                >
                  View Details
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default Orders;
