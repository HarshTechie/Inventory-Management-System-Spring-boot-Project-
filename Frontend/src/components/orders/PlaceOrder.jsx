import React, { useState, useEffect } from "react";
import { useNavigate, useSearchParams } from "react-router-dom";
import { getAvailableProducts, getProductById } from "../../services/productService";
import { createOrder } from "../../services/orderService";
import { useAuth } from "../../contexts/AuthContext";

export default function PlaceOrder() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { user, isAuthenticated } = useAuth();
  const [products, setProducts] = useState([]);
  const [selectedProduct, setSelectedProduct] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (!isAuthenticated()) {
      navigate("/login");
      return;
    }
    
    loadProducts();
    
    // If productId is in URL params, load that product
    const productId = searchParams.get('productId');
    if (productId) {
      loadProduct(productId);
    }
  }, [isAuthenticated, navigate, searchParams]);

  const loadProducts = async () => {
    try {
      const data = await getAvailableProducts();
      setProducts(data);
    } catch (err) {
      setError("Failed to load products: " + err.message);
    }
  };

  const loadProduct = async (id) => {
    try {
      const product = await getProductById(id);
      setSelectedProduct(product);
    } catch (err) {
      setError("Failed to load product: " + err.message);
    }
  };

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");
    
    if (!selectedProduct) {
      setError("Please select a product");
      return;
    }
    
    if (quantity <= 0) {
      setError("Quantity must be greater than 0");
      return;
    }
    
    if (quantity > selectedProduct.quantity) {
      setError(`Only ${selectedProduct.quantity} items available`);
      return;
    }

    try {
      setLoading(true);
      const orderData = {
        userId: user.id,
        productId: selectedProduct.id,
        quantity: quantity
      };
      
      const order = await createOrder(orderData);
      alert(`Order placed successfully! Order ID: ${order.id}`);
      navigate("/orders");
    } catch (err) {
      setError("Failed to place order: " + err.message);
    } finally {
      setLoading(false);
    }
  };

  if (!isAuthenticated()) {
    return <div className="alert alert-danger">Please login to place orders.</div>;
  }

  return (
    <div>
      <h2>Place Order</h2>
      
      {error && <div className="alert alert-danger">{error}</div>}
      
      <form onSubmit={onSubmit}>
        <div className="mb-3">
          <label className="form-label">Select Product</label>
          <select 
            className="form-select" 
            value={selectedProduct?.id || ""} 
            onChange={(e) => {
              const product = products.find(p => p.id === parseInt(e.target.value));
              setSelectedProduct(product);
            }}
            required
          >
            <option value="">Choose a product...</option>
            {products.map(product => (
              <option key={product.id} value={product.id}>
                {product.name} - ${product.price} (Available: {product.quantity})
              </option>
            ))}
          </select>
        </div>

        {selectedProduct && (
          <div className="card mb-3">
            <div className="card-body">
              <h5 className="card-title">{selectedProduct.name}</h5>
              <p className="card-text">{selectedProduct.description}</p>
              <div className="row">
                <div className="col-md-6">
                  <strong>Price:</strong> ${selectedProduct.price}
                </div>
                <div className="col-md-6">
                  <strong>Available:</strong> {selectedProduct.quantity} units
                </div>
              </div>
            </div>
          </div>
        )}

        <div className="mb-3">
          <label className="form-label">Quantity</label>
          <input 
            type="number" 
            className="form-control" 
            value={quantity}
            onChange={(e) => setQuantity(parseInt(e.target.value) || 0)}
            min="1"
            max={selectedProduct?.quantity || 1}
            required
          />
        </div>

        {selectedProduct && (
          <div className="alert alert-info">
            <strong>Total: ${(selectedProduct.price * quantity).toFixed(2)}</strong>
          </div>
        )}
        
        <div className="d-flex gap-2">
          <button type="submit" className="btn btn-success" disabled={loading || !selectedProduct}>
            {loading ? "Placing Order..." : "Place Order"}
          </button>
          <button type="button" className="btn btn-secondary" onClick={() => navigate("/products")}>
            Back to Products
          </button>
        </div>
      </form>
    </div>
  );
}
