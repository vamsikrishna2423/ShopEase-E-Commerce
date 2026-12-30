
import { useState, useEffect } from "react";
import { useParams } from "react-router-dom";
import API from "../services/api";
import "./ProductDetails.css";

function ProductDetails() {
  const { id } = useParams();

  const [product, setProduct] = useState(null);
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);
  const [fetchError, setFetchError] = useState("");

  useEffect(() => {
    let ignore = false;

    API.get(`/products/${id}`)
      .then((response) => {
        if (!ignore) {
          setProduct(response.data);
          setFetchError("");
        }
      })
      .catch((error) => {
        console.error("Error fetching product:", error);

        if (!ignore) {
          setFetchError("Unable to load product details.");
        }
      });

    return () => {
      ignore = true;
    };
  }, [id]);

  const handleAddToCart = async () => {
    if (!localStorage.getItem("token")) {
      setMessage("Please login first.");
      return;
    }

    try {
      setLoading(true);
      setMessage("");

      await API.post(`/cart/items?productId=${id}&quantity=1`);

      setMessage("Product added to cart successfully!");
    } catch (error) {
      console.error("Add to cart error:", error);

      setMessage(
        error.response?.data?.message ||
        "Failed to add product to cart."
      );
    } finally {
      setLoading(false);
    }
  };

  if (fetchError) {
    return <div className="product-details-message">{fetchError}</div>;
  }

  if (!product) {
    return (
      <div className="product-details-message">
        Loading product...
      </div>
    );
  }

  return (
    <div className="product-details-page">
      <div className="product-details-card">
        <div className="product-details-image">
          📱
        </div>

        <div className="product-details-info">
          <p className="product-category">ShopEase Product</p>

          <h1>{product.name}</h1>

          <h2 className="details-price">
            ₹{Number(product.price).toLocaleString("en-IN")}
          </h2>

          <p className="details-description">
            {product.description || "Explore this amazing product at ShopEase."}
          </p>

          <span
            className={
              product.quantity > 0
                ? "details-stock in-stock"
                : "details-stock out-of-stock"
            }
          >
            {product.quantity > 0 ? "In Stock" : "Out of Stock"}
          </span>

          <button
            className="add-to-cart-btn"
            onClick={handleAddToCart}
            disabled={product.quantity <= 0 || loading}
          >
            {loading ? "Adding..." : "Add to Cart"}
          </button>

          {message && (
            <p className="cart-message">
              {message}
            </p>
          )}
        </div>
      </div>
    </div>
  );
}

export default ProductDetails;
