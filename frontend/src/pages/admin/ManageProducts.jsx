
import { useState, useEffect } from "react";
import API from "../../services/api";
import "./ManageProducts.css";

function ManageProducts() {
  const emptyForm = {
    name: "",
    description: "",
    price: "",
    quantity: "",
    imageUrl: "",
  };

  const [products, setProducts] = useState([]);
  const [form, setForm] = useState(emptyForm);
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [deletingId, setDeletingId] = useState(null);
  const [message, setMessage] = useState("");
  const [messageType, setMessageType] = useState("");

  // Load products when the page opens
  useEffect(() => {
    let ignore = false;

    const loadProducts = async () => {
      try {
        const response = await API.get("/products");

        if (!ignore) {
          setProducts(response.data);
        }
      } catch (error) {
        console.error("Error fetching products:", error);

        if (!ignore) {
          setMessage("Unable to load products.");
          setMessageType("error");
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    };

    loadProducts();

    return () => {
      ignore = true;
    };
  }, []);

  // Refresh product list
  const fetchProducts = async () => {
    try {
      const response = await API.get("/products");
      setProducts(response.data);
    } catch (error) {
      console.error("Error refreshing products:", error);

      setMessage("Unable to refresh products.");
      setMessageType("error");
    }
  };

  // Handle form input changes
  const handleChange = (e) => {
    const { name, value } = e.target;

    setForm((previousForm) => ({
      ...previousForm,
      [name]: value,
    }));
  };

  // Add or update product
  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setMessage("");

      const productData = {
        name: form.name,
        description: form.description,
        price: Number(form.price),
        quantity: Number(form.quantity),
        imageUrl: form.imageUrl,
      };

      if (editingId !== null) {
        await API.put(`/products/${editingId}`, productData);

        setMessage("Product updated successfully!");
        setMessageType("success");
      } else {
        await API.post("/products", productData);

        setMessage("Product added successfully!");
        setMessageType("success");
      }

      setForm(emptyForm);
      setEditingId(null);

      await fetchProducts();

    } catch (error) {
      console.error("Product save error:", error);

      setMessage(
        error.response?.data?.message ||
        "Unable to save product."
      );

      setMessageType("error");

    } finally {
      setSaving(false);
    }
  };

  // Edit product
  const handleEdit = (product) => {
    setEditingId(product.id);

    setForm({
      name: product.name || "",
      description: product.description || "",
      price: String(product.price ?? ""),
      quantity: String(product.quantity ?? ""),
      imageUrl: product.imageUrl || "",
    });

    setMessage("");
    setMessageType("");
  };

  // Delete product
  const handleDelete = async (productId) => {
    if (!window.confirm("Are you sure you want to delete this product?")) {
      return;
    }

    try {
      setDeletingId(productId);
      setMessage("");

      await API.delete(`/products/${productId}`);

      setMessage("Product deleted successfully!");
      setMessageType("success");

      if (editingId === productId) {
        setEditingId(null);
        setForm(emptyForm);
      }

      await fetchProducts();

    } catch (error) {
      console.error("Product delete error:", error);

      const backendMessage = error.response?.data?.message;

      setMessage(
        backendMessage ||
        "Unable to delete product. It may be associated with existing orders."
      );

      setMessageType("error");

    } finally {
      setDeletingId(null);
    }
  };

  // Cancel editing
  const handleCancel = () => {
    setEditingId(null);
    setForm(emptyForm);
    setMessage("");
    setMessageType("");
  };

  return (
    <div className="manage-products-page">

      <h1>Manage Products</h1>

      <p>Add, update and delete ShopEase products.</p>

      {/* Success and error messages */}
      {message && (
        <div
          className={`admin-message ${messageType}`}
          role="alert"
        >
          {message}
        </div>
      )}

      {/* Product Form */}
      <div className="product-form-section">

        <h2>
          {editingId !== null ? "Edit Product" : "Add New Product"}
        </h2>

        <form onSubmit={handleSubmit}>

          <div>
            <label>Product Name</label>

            <input
              type="text"
              name="name"
              value={form.name}
              onChange={handleChange}
              placeholder="Enter product name"
              required
            />
          </div>

          <div>
            <label>Description</label>

            <textarea
              name="description"
              value={form.description}
              onChange={handleChange}
              placeholder="Enter product description"
              required
            />
          </div>

          <div>
            <label>Price (₹)</label>

            <input
              type="number"
              name="price"
              value={form.price}
              onChange={handleChange}
              placeholder="Enter price"
              min="0"
              step="0.01"
              required
            />
          </div>

          <div>
            <label>Quantity</label>

            <input
              type="number"
              name="quantity"
              value={form.quantity}
              onChange={handleChange}
              placeholder="Enter quantity"
              min="0"
              required
            />
          </div>

          <div>
            <label>Image URL</label>

            <input
              type="url"
              name="imageUrl"
              value={form.imageUrl}
              onChange={handleChange}
              placeholder="Paste product image URL"
            />
          </div>

          <button type="submit" disabled={saving}>
            {saving
              ? "Saving..."
              : editingId !== null
                ? "Update Product"
                : "Add Product"}
          </button>

          {editingId !== null && (
            <button
              type="button"
              onClick={handleCancel}
              disabled={saving}
            >
              Cancel
            </button>
          )}

        </form>
      </div>

      {/* Product List */}
      <div className="product-list-section">

        <h2>All Products</h2>

        {loading ? (
          <p>Loading products...</p>
        ) : products.length === 0 ? (
          <p>No products available.</p>
        ) : (
          <div>

            {products.map((product) => (
              <div
                key={product.id}
                className="admin-product-item"
              >

                <h3>{product.name}</h3>

                <p>{product.description}</p>

                <p>
                  Price: ₹
                  {Number(product.price).toLocaleString("en-IN")}
                </p>

                <p>Quantity: {product.quantity}</p>

                <button
                  type="button"
                  onClick={() => handleEdit(product)}
                  disabled={deletingId === product.id}
                >
                  Edit
                </button>

                <button
                  type="button"
                  onClick={() => handleDelete(product.id)}
                  disabled={deletingId === product.id}
                >
                  {deletingId === product.id
                    ? "Deleting..."
                    : "Delete"}
                </button>

              </div>
            ))}

          </div>
        )}

      </div>

    </div>
  );
}

export default ManageProducts;
