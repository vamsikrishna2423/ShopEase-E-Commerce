
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import API from "../services/api";
import "./Checkout.css";

function Checkout() {
  const [paymentMethod, setPaymentMethod] = useState("COD");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handlePlaceOrder = async () => {
    try {
      setLoading(true);
      setMessage("");

      const response = await API.post(
        `/orders?paymentMethod=${paymentMethod}`
      );

      console.log("Order placed:", response.data);

      navigate("/orders");
    } catch (error) {
      console.error("Order error:", error);

      setMessage(
        error.response?.data?.message ||
        "Unable to place order."
      );
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="checkout-page">
      <div className="checkout-card">
        <div className="checkout-heading">
          <h1>Checkout</h1>
          <p>Choose your preferred payment method.</p>
        </div>

        <div className="payment-section">
          <h2>Select Payment Method</h2>

          <label
            className={`payment-option ${
              paymentMethod === "COD" ? "selected" : ""
            }`}
          >
            <input
              type="radio"
              name="paymentMethod"
              value="COD"
              checked={paymentMethod === "COD"}
              onChange={(e) => setPaymentMethod(e.target.value)}
            />

            <div className="payment-icon">💵</div>

            <div className="payment-info">
              <h3>Cash on Delivery</h3>
              <p>Pay when your order arrives.</p>
            </div>
          </label>

          <label
            className={`payment-option ${
              paymentMethod === "ONLINE" ? "selected" : ""
            }`}
          >
            <input
              type="radio"
              name="paymentMethod"
              value="ONLINE"
              checked={paymentMethod === "ONLINE"}
              onChange={(e) => setPaymentMethod(e.target.value)}
            />

            <div className="payment-icon">💳</div>

            <div className="payment-info">
              <h3>Online Payment</h3>
              <p>Complete payment through the demo payment flow.</p>
            </div>
          </label>
        </div>

        <button
          className="place-order-btn"
          onClick={handlePlaceOrder}
          disabled={loading}
        >
          {loading ? "Placing Order..." : "Place Order"}
        </button>

        {message && (
          <p className="checkout-error">{message}</p>
        )}
      </div>
    </div>
  );
}

export default Checkout;
