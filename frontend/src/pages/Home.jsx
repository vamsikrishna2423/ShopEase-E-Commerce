
import { useState, useEffect } from "react";
import ProductCard from "../components/ProductCard";
import { Link } from "react-router-dom";
import API from "../services/api";
import "./Home.css";

function Home() {
  const [products, setProducts] = useState([]);

  useEffect(() => {
    API.get("/products")
      .then((response) => {
        setProducts(response.data);
      })
      .catch((error) => {
        console.error("Error fetching products:", error);
      });
  }, []);

  return (
    <div>
      <section className="hero">
        <div className="hero-content">
          <h1>Discover Amazing Products</h1>

          <p>
            Shop your favorite products at great prices.
            Explore electronics, fashion and more with ShopEase.
          </p>

          <Link to="/products" className="shop-btn">
            Shop Now
          </Link>
        </div>

        <div className="hero-image">
          🛍️
        </div>
      </section>

      <section className="featured-products">
        <h2>Featured Products</h2>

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
      </section>
    </div>
  );
}

export default Home;
