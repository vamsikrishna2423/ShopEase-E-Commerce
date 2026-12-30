
import { useState, useEffect } from "react";
import API from "../../services/api";
import "./ManageOrders.css";

function ManageOrders() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState("");
  const [updatingId, setUpdatingId] = useState(null);

  useEffect(() => {
    let ignore = false;

    const loadOrders = async () => {
      try {
        const response = await API.get("/orders/admin/all");

        if (!ignore) {
          setOrders(response.data);
        }
      } catch (error) {
        console.error("Error fetching orders:", error);

        if (!ignore) {
          setMessage(
            error.response?.data?.message ||
            "Unable to load orders."
          );
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    };

    loadOrders();

    return () => {
      ignore = true;
    };
  }, []);

  const fetchOrders = async () => {
    try {
      const response = await API.get("/orders/admin/all");
      setOrders(response.data);
    } catch (error) {
      console.error("Error refreshing orders:", error);
      setMessage("Unable to refresh orders.");
    }
  };

  const handleStatusChange = async (orderId, status) => {
    try {
      setUpdatingId(orderId);
      setMessage("");

      await API.put(
        `/orders/${orderId}/status?status=${status}`
      );

      setMessage(`Order #${orderId} status updated successfully!`);

      await fetchOrders();
    } catch (error) {
      console.error("Order status update error:", error);

      setMessage(
        error.response?.data?.message ||
        "Unable to update order status."
      );
    } finally {
      setUpdatingId(null);
    }
  };

  return (
    <div className="manage-orders-page">
      <h1>Manage Orders</h1>
      <p>View customer orders and update their status.</p>

      {message && <p>{message}</p>}

      {loading ? (
        <p>Loading orders...</p>
      ) : orders.length === 0 ? (
        <p>No orders available.</p>
      ) : (
        <div>
          {orders.map((order) => (
            <div key={order.orderId} className="admin-order-item">
              <h2>Order #{order.orderId}</h2>

              <p>
                Order Date:{" "}
                {order.orderDate
                  ? new Date(order.orderDate).toLocaleString()
                  : "Not available"}
              </p>

              <p>
                Total Amount: ₹
                {Number(order.totalPrice).toLocaleString("en-IN")}
              </p>

              <p>Payment Method: {order.paymentMethod}</p>
              <p>Payment Status: {order.paymentStatus}</p>
              <p>Order Status: {order.status}</p>

              <h3>Ordered Products</h3>

              {order.items?.length > 0 ? (
                <ul>
                  {order.items.map((item, index) => (
                    <li key={item.id ?? index}>
                      {item.productName} - Quantity: {item.quantity}
                    </li>
                  ))}
                </ul>
              ) : (
                <p>No product details available.</p>
              )}

              <label>Update Order Status</label>

              <select
                value={order.status}
                onChange={(e) =>
                  handleStatusChange(order.orderId, e.target.value)
                }
                disabled={
                  updatingId === order.orderId ||
                  order.status === "CANCELLED"
                }
              >
                <option value="PLACED">PLACED</option>
                <option value="SHIPPED">SHIPPED</option>
                <option value="DELIVERED">DELIVERED</option>
                <option value="CANCELLED">CANCELLED</option>
              </select>

              {updatingId === order.orderId && (
                <p>Updating status...</p>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

export default ManageOrders;
