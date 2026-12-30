
import { useState, useEffect } from "react";
import ProductCard from "../components/ProductCard";
import API from "../services/api";
import "./Products.css";

function Products() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let ignore = false;

    const fetchProducts = async () => {
      try {
        const response = await API.get("/products");

        if (!ignore) {
          setProducts(response.data);
          setError("");
        }
      } catch (error) {
        console.error("Error fetching products:", error);

        if (!ignore) {
          setError(
            `Failed to load products. Status: ${
              error.response?.status || "Network Error"
            }`
          );
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    };

    fetchProducts();

    return () => {
      ignore = true;
    };
  }, []);

  if (loading) {
    return (
      <div className="products-message">
        <h2>Loading products...</h2>
      </div>
    );
  }

  if (error) {
    return (
      <div className="products-message">
        <h2>{error}</h2>
      </div>
    );
  }

  return (
    <div className="products-page">
      <div className="products-heading">
        <h1>Explore Our Products</h1>
        <p>Discover amazing products at great prices.</p>
      </div>

      {products.length === 0 ? (
        <p className="no-products">No products available.</p>
      ) : (
        <div className="products-container">
          {products.map((product) => (
            <ProductCard
              key={product.id}
              id={product.id}
              name={product.name}
              price={product.price}
              quantity={product.quantity}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export default Products;
