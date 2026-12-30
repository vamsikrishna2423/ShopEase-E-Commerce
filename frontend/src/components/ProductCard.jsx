
import { Link } from "react-router-dom";
import "./ProductCard.css";

function ProductCard({ id, name, price, quantity }) {
  return (
    <div className="product-card">
      <div className="product-image">
        📱
      </div>

      <div className="product-info">
        <h3>{name}</h3>

        <p className="product-price">
          ₹{Number(price).toLocaleString("en-IN")}
        </p>

        <span
          className={
            quantity > 0
              ? "stock-status in-stock"
              : "stock-status out-of-stock"
          }
        >
          {quantity > 0 ? "In Stock" : "Out of Stock"}
        </span>

        <Link to={`/products/${id}`} className="view-details-btn">
          View Details
        </Link>
      </div>
    </div>
  );
}

export default ProductCard;
