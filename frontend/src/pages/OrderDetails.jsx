
import { useState, useEffect } from "react";
import { useParams, Link } from "react-router-dom";
import API from "../services/api";
import "./OrderDetails.css";

function OrderDetails() {
  const { id } = useParams();

  const [order, setOrder] = useState(null);
  const [loading, setLoading] = useState(true);
  const [paymentLoading, setPaymentLoading] = useState(false);
  const [cancelLoading, setCancelLoading] = useState(false);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");

  useEffect(() => {
    let ignore = false;

    const fetchOrder = async () => {
      try {
        const response = await API.get(`/orders/${id}`);

        if (!ignore) {
          setOrder(response.data);
        }
      } catch (error) {
        console.error("Error fetching order:", error);

        if (!ignore) {
          setError("Unable to load order details.");
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    };

    fetchOrder();

    return () => {
      ignore = true;
    };
  }, [id]);

  const handlePayment = async () => {
    try {
      setPaymentLoading(true);
      setMessage("");

      const response = await API.put(
        `/orders/${id}/payment?success=true`
      );

      setOrder(response.data);
      setMessage("Payment successful!");
    } catch (error) {
      console.error("Payment error:", error);

      setMessage(
        error.response?.data?.message ||
        "Payment failed. Please try again."
      );
    } finally {
      setPaymentLoading(false);
    }
  };

  const handleCancelOrder = async () => {
    const confirmCancel = window.confirm(
      "Are you sure you want to cancel this order?"
    );

    if (!confirmCancel) return;

    try {
      setCancelLoading(true);
      setMessage("");

      const response = await API.put(`/orders/${id}/cancel`);

      setOrder(response.data);
      setMessage("Order cancelled successfully!");
    } catch (error) {
      console.error("Cancellation error:", error);

      setMessage(
        error.response?.data?.message ||
        "Unable to cancel order."
      );
    } finally {
      setCancelLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="order-details-message">
        Loading order details...
      </div>
    );
  }

  if (error) {
    return (
      <div className="order-details-message">
        {error}
      </div>
    );
  }

  if (!order) {
    return (
      <div className="order-details-message">
        Order not found.
      </div>
    );
  }

  return (
    <div className="order-details-page">
      <div className="order-details-container">

        <div className="order-details-heading">
          <div>
            <h1>Order Details</h1>
            <p>Order #{order.orderId}</p>
          </div>

          <span
            className={`order-details-status status-${String(
              order.status
            ).toLowerCase()}`}
          >
            {order.status}
          </span>
        </div>

        <div className="order-info-card">
          <h2>Order Information</h2>

          <div className="order-info-grid">
            <div>
              <span>Order ID</span>
              <strong>#{order.orderId}</strong>
            </div>

            <div>
              <span>Order Date</span>
              <strong>
                {new Date(order.orderDate).toLocaleString("en-IN")}
              </strong>
            </div>

            <div>
              <span>Payment Method</span>
              <strong>{order.paymentMethod}</strong>
            </div>

            <div>
              <span>Payment Status</span>
              <strong>{order.paymentStatus}</strong>
            </div>
          </div>
        </div>

        <div className="ordered-products-card">
          <h2>Ordered Products</h2>

          {order.items.map((item, index) => (
            <div className="ordered-product" key={index}>
              <div className="ordered-product-image">
                📱
              </div>

              <div className="ordered-product-info">
                <h3>{item.productName}</h3>
                <p>Price: ₹{Number(item.price).toLocaleString("en-IN")}</p>
                <p>Quantity: {item.quantity}</p>
              </div>

              <div className="ordered-product-subtotal">
                <span>Subtotal</span>
                <strong>
                  ₹{Number(item.subtotal).toLocaleString("en-IN")}
                </strong>
              </div>
            </div>
          ))}

          <div className="order-total">
            <span>Total Amount</span>
            <strong>
              ₹{Number(order.totalPrice).toLocaleString("en-IN")}
            </strong>
          </div>
        </div>

        <div className="order-actions-card">
          <h2>Order Actions</h2>

          <div className="order-action-buttons">
            {order.paymentMethod === "ONLINE" &&
              order.paymentStatus === "PENDING" &&
              order.status === "PLACED" && (
                <button
                  className="pay-now-btn"
                  onClick={handlePayment}
                  disabled={paymentLoading || cancelLoading}
                >
                  {paymentLoading ? "Processing..." : "Pay Now"}
                </button>
              )}

            {order.status === "PLACED" &&
              order.paymentStatus !== "SUCCESS" && (
                <button
                  className="cancel-order-btn"
                  onClick={handleCancelOrder}
                  disabled={cancelLoading || paymentLoading}
                >
                  {cancelLoading ? "Cancelling..." : "Cancel Order"}
                </button>
              )}
          </div>

          {message && (
            <p
              className={
                message.toLowerCase().includes("successful")
                  ? "order-success-message"
                  : "order-error-message"
              }
            >
              {message}
            </p>
          )}

          <Link to="/orders" className="back-orders-btn">
            Back to My Orders
          </Link>
        </div>

      </div>
    </div>
  );
}

export default OrderDetails;
