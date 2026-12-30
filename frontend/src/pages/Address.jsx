
import { useState, useEffect } from "react";
import API from "../services/api";
import "./Address.css";

function Address() {
  const [addresses, setAddresses] = useState([]);
  const [message, setMessage] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [saving, setSaving] = useState(false);

  const emptyForm = {
    fullName: "",
    phone: "",
    street: "",
    city: "",
    state: "",
    postalCode: "",
    country: "",
    defaultAddress: false,
  };

  const [form, setForm] = useState(emptyForm);

  useEffect(() => {
    let ignore = false;

    const loadAddresses = async () => {
      try {
        const response = await API.get("/addresses");

        if (!ignore) {
          setAddresses(response.data);
        }
      } catch (error) {
        console.error("Error fetching addresses:", error);

        if (!ignore) {
          setMessage("Unable to load addresses. Please login first.");
        }
      }
    };

    loadAddresses();

    return () => {
      ignore = true;
    };
  }, []);

  const handleChange = (e) => {
    const { name, value, type, checked } = e.target;

    setForm((previousForm) => ({
      ...previousForm,
      [name]: type === "checkbox" ? checked : value,
    }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();

    try {
      setSaving(true);
      setMessage("");

      if (editingId) {
        await API.put(`/addresses/${editingId}`, form);
        setMessage("Address updated successfully!");
      } else {
        await API.post("/addresses", form);
        setMessage("Address added successfully!");
      }

      setForm(emptyForm);
      setEditingId(null);

      const response = await API.get("/addresses");
      setAddresses(response.data);

    } catch (error) {
      console.error("Address save error:", error);

      setMessage(
        error.response?.data?.message || "Unable to save address."
      );
    } finally {
      setSaving(false);
    }
  };

  const handleEdit = (address) => {
    setEditingId(address.id);

    setForm({
      fullName: address.fullName,
      phone: address.phone,
      street: address.street,
      city: address.city,
      state: address.state,
      postalCode: address.postalCode,
      country: address.country,
      defaultAddress: address.defaultAddress,
    });

    setMessage("");
  };

  const handleDelete = async (addressId) => {
    if (!window.confirm("Are you sure you want to delete this address?")) {
      return;
    }

    try {
      await API.delete(`/addresses/${addressId}`);

      setMessage("Address deleted successfully!");

      if (editingId === addressId) {
        setEditingId(null);
        setForm(emptyForm);
      }

      const response = await API.get("/addresses");
      setAddresses(response.data);

    } catch (error) {
      console.error("Delete address error:", error);
      setMessage("Unable to delete address.");
    }
  };

  const cancelEdit = () => {
    setEditingId(null);
    setForm(emptyForm);
    setMessage("");
  };

  return (
    <div className="address-page">

      <div className="address-heading">
        <h1>My Addresses</h1>
        <p>Manage your saved delivery addresses.</p>
      </div>

      <div className="address-layout">

        <div className="address-form-card">
          <h2>
            {editingId ? "Edit Address" : "Add New Address"}
          </h2>

          <p className="address-form-subtitle">
            Enter your delivery information below.
          </p>

          <form onSubmit={handleSubmit}>

            <div className="address-form-grid">

              <div className="address-input-group">
                <label>Full Name</label>
                <input
                  name="fullName"
                  placeholder="Enter full name"
                  value={form.fullName}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="address-input-group">
                <label>Phone Number</label>
                <input
                  name="phone"
                  type="tel"
                  placeholder="10-digit phone number"
                  value={form.phone}
                  onChange={handleChange}
                  pattern="[0-9]{10}"
                  maxLength={10}
                  required
                />
              </div>

              <div className="address-input-group full-width">
                <label>Street Address</label>
                <input
                  name="street"
                  placeholder="House number, street name"
                  value={form.street}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="address-input-group">
                <label>City</label>
                <input
                  name="city"
                  placeholder="Enter city"
                  value={form.city}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="address-input-group">
                <label>State</label>
                <input
                  name="state"
                  placeholder="Enter state"
                  value={form.state}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="address-input-group">
                <label>Postal Code</label>
                <input
                  name="postalCode"
                  placeholder="Enter postal code"
                  value={form.postalCode}
                  onChange={handleChange}
                  required
                />
              </div>

              <div className="address-input-group">
                <label>Country</label>
                <input
                  name="country"
                  placeholder="Enter country"
                  value={form.country}
                  onChange={handleChange}
                  required
                />
              </div>

            </div>

            <label className="default-address-checkbox">
              <input
                type="checkbox"
                name="defaultAddress"
                checked={form.defaultAddress}
                onChange={handleChange}
              />
              Set as default address
            </label>

            <div className="address-form-buttons">
              <button
                type="submit"
                className="save-address-btn"
                disabled={saving}
              >
                {saving
                  ? "Saving..."
                  : editingId
                    ? "Update Address"
                    : "Save Address"}
              </button>

              {editingId && (
                <button
                  type="button"
                  className="cancel-edit-btn"
                  onClick={cancelEdit}
                  disabled={saving}
                >
                  Cancel
                </button>
              )}
            </div>

          </form>
        </div>

        <div className="saved-addresses-section">
          <h2>Saved Addresses</h2>

          {addresses.length === 0 ? (
            <div className="empty-addresses">
              <div className="empty-address-icon">📍</div>
              <h3>No Saved Addresses</h3>
              <p>Add an address to manage your delivery details.</p>
            </div>
          ) : (
            <div className="saved-addresses-list">

              {addresses.map((address) => (
                <div className="saved-address-card" key={address.id}>

                  <div className="saved-address-header">
                    <h3>{address.fullName}</h3>

                    {address.defaultAddress && (
                      <span className="default-address-badge">
                        Default
                      </span>
                    )}
                  </div>

                  <p className="address-phone">
                    <strong>Phone:</strong> {address.phone}
                  </p>

                  <p>{address.street}</p>

                  <p>
                    {address.city}, {address.state} - {address.postalCode}
                  </p>

                  <p>{address.country}</p>

                  <div className="saved-address-actions">
                    <button
                      className="edit-address-btn"
                      onClick={() => handleEdit(address)}
                    >
                      Edit
                    </button>

                    <button
                      className="delete-address-btn"
                      onClick={() => handleDelete(address.id)}
                    >
                      Delete
                    </button>
                  </div>

                </div>
              ))}

            </div>
          )}
        </div>

      </div>

      {message && (
        <p className="address-message">
          {message}
        </p>
      )}

    </div>
  );
}

export default Address;
