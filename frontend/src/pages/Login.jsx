
import { useState } from "react";
import { useNavigate, Link } from "react-router-dom";
import API from "../services/api";
import "./Login.css";

function Login() {
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);

  const navigate = useNavigate();

  const handleLogin = async (e) => {
    e.preventDefault();

    try {
      setLoading(true);
      setMessage("");

      const response = await API.post("/users/login", {
        email,
        password,
      });

      const token = response.data;

      if (
        typeof token !== "string" ||
        token.trim() === "" ||
        token.includes("Invalid email or password")
      ) {
        setMessage("Invalid email or password.");
        return;
      }

      const cleanToken = token.trim();

      // Decode JWT payload
      const payload = JSON.parse(
        atob(
          cleanToken.split(".")[1]
            .replace(/-/g, "+")
            .replace(/_/g, "/")
        )
      );

      // Save JWT token
      localStorage.setItem("token", cleanToken);

      window.dispatchEvent(new Event("storage"));

      // Redirect based on user role
      const role = payload.role;

      if (
        role === "ADMIN" ||
        role === "ROLE_ADMIN" ||
        (Array.isArray(role) &&
          role.some((item) =>
            ["ADMIN", "ROLE_ADMIN"].includes(item)
          ))
      ) {
        navigate("/admin");
      } else {
        navigate("/");
      }

    } catch (error) {
      console.error("Login error:", error);
      setMessage("Login failed. Please check your credentials.");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="login-page">
      <div className="login-card">

        <div className="login-icon">
          🛍️
        </div>

        <div className="login-heading">
          <h1>Welcome Back!</h1>
          <p>Login to continue shopping with ShopEase.</p>
        </div>

        <form onSubmit={handleLogin}>

          <div className="login-input-group">
            <label>Email Address</label>
            <input
              type="email"
              placeholder="Enter your email"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <div className="login-input-group">
            <label>Password</label>
            <input
              type="password"
              placeholder="Enter your password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <button
            type="submit"
            className="login-submit-btn"
            disabled={loading}
          >
            {loading ? "Logging in..." : "Login"}
          </button>

        </form>

        {message && (
          <p className="login-message">
            {message}
          </p>
        )}

        <div className="login-register-link">
          <p>
            Don't have an account?{" "}
            <Link to="/register">Create Account</Link>
          </p>
        </div>

      </div>
    </div>
  );
}

export default Login;
