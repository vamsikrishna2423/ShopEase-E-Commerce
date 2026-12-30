
import { useState, useEffect } from "react";
import API from "../../services/api";
import "./ManageCategories.css";

function ManageCategories() {
  const [categories, setCategories] = useState([]);
  const [categoryName, setCategoryName] = useState("");
  const [description, setDescription] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState("");

  useEffect(() => {
    let ignore = false;

    const loadCategories = async () => {
      try {
        const response = await API.get("/categories");

        if (!ignore) {
          setCategories(response.data);
        }
      } catch (error) {
        console.error("Error fetching categories:", error);

        if (!ignore) {
          setMessage("Unable to load categories.");
        }
      } finally {
        if (!ignore) {
          setLoading(false);
        }
      }
    };

    loadCategories();

    return () => {
      ignore = true;
    };
  }, []);

  const fetchCategories = async () => {
    try {
      const response = await API.get("/categories");
      setCategories(response.data);
    } catch (error) {
      console.error("Error refreshing categories:", error);
      setMessage("Unable to refresh categories.");
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setMessage("");

      const categoryData = {
        name: categoryName,
        description: description,
      };

      if (editingId !== null) {
        await API.put(`/categories/${editingId}`, categoryData);
        setMessage("Category updated successfully!");
      } else {
        await API.post("/categories", categoryData);
        setMessage("Category added successfully!");
      }

      setCategoryName("");
      setDescription("");
      setEditingId(null);

      await fetchCategories();

    } catch (error) {
      console.error("Category save error:", error);

      setMessage(
        error.response?.data?.message ||
        "Unable to save category."
      );
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (category) => {
    setEditingId(category.id);
    setCategoryName(category.name || "");
    setDescription(category.description || "");
    setMessage("");
  };

  const handleDelete = async (categoryId) => {
    if (!window.confirm("Are you sure you want to delete this category?")) {
      return;
    }

    try {
      setMessage("");

      await API.delete(`/categories/${categoryId}`);

      setMessage("Category deleted successfully!");

      if (editingId === categoryId) {
        setEditingId(null);
        setCategoryName("");
        setDescription("");
      }

      await fetchCategories();

    } catch (error) {
      console.error("Category delete error:", error);

      setMessage(
        error.response?.data?.message ||
        "Unable to delete category."
      );
    }
  };

  const handleCancel = () => {
    setEditingId(null);
    setCategoryName("");
    setDescription("");
    setMessage("");
  };

  return (
    <div className="manage-categories-page">

      <h1>Manage Categories</h1>
      <p>Add, update and delete product categories.</p>

      <div className="category-form-section">

        <h2>
          {editingId !== null ? "Edit Category" : "Add New Category"}
        </h2>

        <form onSubmit={handleSubmit}>

          <div>
            <label>Category Name</label>
            <input
              type="text"
              value={categoryName}
              onChange={(e) => setCategoryName(e.target.value)}
              placeholder="Enter category name"
              required
            />
          </div>

          <div>
            <label>Description</label>
            <textarea
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              placeholder="Enter category description"
              required
            />
          </div>

          <button type="submit" disabled={saving}>
            {saving
              ? "Saving..."
              : editingId !== null
                ? "Update Category"
                : "Add Category"}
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

      <div className="category-list-section">

        <h2>All Categories</h2>

        {loading ? (
          <p>Loading categories...</p>
        ) : categories.length === 0 ? (
          <p>No categories available.</p>
        ) : (
          <div>
            {categories.map((category) => (
              <div key={category.id} className="admin-category-item">

                <h3>{category.name}</h3>

                <p>{category.description}</p>

                <button onClick={() => handleEdit(category)}>
                  Edit
                </button>

                <button onClick={() => handleDelete(category.id)}>
                  Delete
                </button>

              </div>
            ))}
          </div>
        )}

      </div>

      {message && <p>{message}</p>}

    </div>
  );
}

export default ManageCategories;
