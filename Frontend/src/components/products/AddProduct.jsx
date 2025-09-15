import React, { useState } from "react";
import { useNavigate } from "react-router-dom";
import { createProduct } from "../../services/productService";
import { useAuth } from "../../contexts/AuthContext";

export default function AddProduct() {
  const navigate = useNavigate();
  const { isAdmin } = useAuth();
  const [form, setForm] = useState({
    name: "",
    description: "",
    price: "",
    quantity: "",
    category: ""
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  // Redirect if not admin
  React.useEffect(() => {
    if (!isAdmin()) {
      navigate("/");
    }
  }, [isAdmin, navigate]);

  const onChange = (e) => {
    setForm(prev => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    
    if (!form.name.trim() || !form.description.trim() || !form.price || !form.quantity || !form.category.trim()) {
      setError("All fields are required");
      return;
    }

    try {
      setLoading(true);
      const productData = {
        name: form.name,
        description: form.description,
        price: parseFloat(form.price),
        quantity: parseInt(form.quantity),
        category: form.category
      };
      
      await createProduct(productData);
      navigate("/products");
    } catch (err) {
      setError("Failed to create product: " + err.message);
    } finally {
      setLoading(false);
    }
  };

  if (!isAdmin()) {
    return <div className="alert alert-danger">Access denied. Admin privileges required.</div>;
  }

  return (
    <div>
      <h2>Add Product</h2>
      
      {error && <div className="alert alert-danger">{error}</div>}
      
      <form onSubmit={onSubmit}>
        <div className="row">
          <div className="col-md-6">
            <div className="mb-3">
              <label className="form-label">Product Name</label>
              <input 
                type="text" 
                className="form-control" 
                name="name"
                value={form.name}
                onChange={onChange}
                required
              />
            </div>
          </div>
          <div className="col-md-6">
            <div className="mb-3">
              <label className="form-label">Category</label>
              <input 
                type="text" 
                className="form-control" 
                name="category"
                value={form.category}
                onChange={onChange}
                required
              />
            </div>
          </div>
        </div>
        
        <div className="mb-3">
          <label className="form-label">Description</label>
          <textarea 
            className="form-control" 
            name="description"
            value={form.description}
            onChange={onChange}
            rows="3"
            required
          />
        </div>
        
        <div className="row">
          <div className="col-md-6">
            <div className="mb-3">
              <label className="form-label">Price</label>
              <input 
                type="number" 
                className="form-control" 
                name="price"
                value={form.price}
                onChange={onChange}
                step="0.01"
                min="0"
                required
              />
            </div>
          </div>
          <div className="col-md-6">
            <div className="mb-3">
              <label className="form-label">Quantity</label>
              <input 
                type="number" 
                className="form-control" 
                name="quantity"
                value={form.quantity}
                onChange={onChange}
                min="0"
                required
              />
            </div>
          </div>
        </div>
        
        <div className="d-flex gap-2">
          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? "Adding..." : "Add Product"}
          </button>
          <button type="button" className="btn btn-secondary" onClick={() => navigate("/products")}>
            Cancel
          </button>
        </div>
      </form>
    </div>
  );
}
