
import { useState, useEffect } from "react";
import API from "../services/api";
import { Link } from "react-router-dom";
import "./Cart.css";

function Cart() {
  const [cart, setCart] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;

    const loadCart = async () => {
      try {
        const response = await API.get("/cart");

        if (!ignore) {
          setCart(response.data);
        }
      } catch (error) {
        console.error("Error fetching cart:", error);

        if (!ignore) {
          setError("Unable to load cart. Please login first.");
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    };

    loadCart();

    return () => {
      ignore = true;
    };
  }, []);

  const updateQuantity = async (productId, quantity) => {
    try {
      const response = await API.put(
        `/cart/items/${productId}?quantity=${quantity}`
      );

      setCart(response.data);
      setError("");
    } catch (error) {
      console.error("Quantity update error:", error);

      setError(
        error.response?.data?.message || "Unable to update quantity."
      );
    }
  };

  const removeItem = async (productId) => {
    try {
      const response = await API.delete(`/cart/items/${productId}`);

      setCart(response.data);
      setError("");
    } catch (error) {
      console.error("Remove item error:", error);

      setError(
        error.response?.data?.message || "Unable to remove product."
      );
    }
  };

  if (loading) {
    return (
      <div className="cart-message">
        <h2>Loading your cart...</h2>
      </div>
    );
  }

  if (error && !cart) {
    return (
      <div className="cart-message">
        <h2>{error}</h2>
      </div>
    );
  }

  if (!cart) {
    return (
      <div className="cart-message">
        <h2>Unable to load cart.</h2>
      </div>
    );
  }

  return (
    <div className="cart-page">
      <h1>My Shopping Cart</h1>

      {error && <p className="cart-error">{error}</p>}

      {cart.items.length === 0 ? (
        <div className="empty-cart">
          <div className="empty-cart-icon">🛒</div>
          <h2>Your cart is empty!</h2>
          <p>Looks like you haven't added anything to your cart yet.</p>

          <Link to="/products" className="continue-shopping-btn">
            Continue Shopping
          </Link>
        </div>
      ) : (
        <div className="cart-layout">
          <div className="cart-items">
            {cart.items.map((item) => (
              <div className="cart-item" key={item.productId}>
                <div className="cart-item-image">
                  📱
                </div>

                <div className="cart-item-info">
                  <h3>{item.productName}</h3>

                  <p className="cart-item-price">
                    ₹{Number(item.price).toLocaleString("en-IN")}
                  </p>

                  <div className="quantity-controls">
                    <button
                      disabled={item.quantity <= 1}
                      onClick={() =>
                        updateQuantity(item.productId, item.quantity - 1)
                      }
                    >
                      -
                    </button>

                    <span>{item.quantity}</span>

                    <button
                      onClick={() =>
                        updateQuantity(item.productId, item.quantity + 1)
                      }
                    >
                      +
                    </button>
                  </div>

                  <button
                    className="remove-btn"
                    onClick={() => removeItem(item.productId)}
                  >
                    Remove
                  </button>
                </div>

                <div className="cart-item-subtotal">
                  <p>Subtotal</p>
                  <h3>
                    ₹{Number(item.subtotal).toLocaleString("en-IN")}
                  </h3>
                </div>
              </div>
            ))}
          </div>

          <div className="cart-summary">
            <h2>Order Summary</h2>

            <div className="summary-row">
              <span>Total Items</span>
              <span>
                {cart.items.reduce((total, item) => total + item.quantity, 0)}
              </span>
            </div>

            <div className="summary-row total-row">
              <span>Total Amount</span>
              <span>
                ₹{Number(cart.totalPrice).toLocaleString("en-IN")}
              </span>
            </div>

            <Link to="/checkout" className="checkout-btn">
              Proceed to Checkout
            </Link>

            <Link to="/products" className="continue-shopping-link">
              Continue Shopping
            </Link>
          </div>
        </div>
      )}
    </div>
  );
}

export default Cart;
