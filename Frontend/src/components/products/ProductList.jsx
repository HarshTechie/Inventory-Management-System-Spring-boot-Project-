import React, { useState, useEffect } from "react";
import { Link } from "react-router-dom";
import { getProducts, deleteProduct } from "../../services/productService";
import { useAuth } from "../../contexts/AuthContext";

export default function ProductList() {
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const { isAdmin } = useAuth();

  useEffect(() => {
    loadProducts();
  }, []);

  const loadProducts = async () => {
    try {
      setLoading(true);
      const data = await getProducts();
      setProducts(data);
    } catch (err) {
      setError("Failed to load products: " + err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleDelete = async (id) => {
    if (window.confirm("Are you sure you want to delete this product?")) {
      try {
        await deleteProduct(id);
        setProducts(products.filter(product => product.id !== id));
        setError(""); // Clear any previous errors
        alert("Product deleted successfully!");
      } catch (err) {
        const errorMessage = err.message;
        if (errorMessage.includes("Cannot delete product") && errorMessage.includes("existing orders")) {
          setError("Cannot delete this product because it has existing orders. Please delete the orders first from the Orders page.");
        } else {
          setError("Failed to delete product: " + errorMessage);
        }
        console.error("Delete error:", err);
      }
    }
  };

  if (loading) return <div className="text-center">Loading products...</div>;
  if (error) return <div className="alert alert-danger">{error}</div>;

  return (
    <div>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2>Product List</h2>
        {isAdmin() && (
          <Link to="/products/add" className="btn btn-primary">
            Add New Product
          </Link>
        )}
      </div>

      {products.length === 0 ? (
        <div className="alert alert-info">No products found.</div>
      ) : (
        <div className="row">
          {products.map((product) => (
            <div key={product.id} className="col-md-6 col-lg-4 mb-4">
              <div className="card h-100">
                <div className="card-body">
                  <h5 className="card-title">{product.name}</h5>
                  <p className="card-text">{product.description}</p>
                  <div className="mb-2">
                    <span className="badge bg-secondary">{product.category}</span>
                    <span className={`badge ms-2 ${product.quantity <= 5 ? 'bg-warning' : 'bg-success'}`}>
                      {product.quantity} in stock
                    </span>
                  </div>
                  <h6 className="text-primary">${product.price}</h6>
                </div>
                <div className="card-footer">
                  <div className="d-flex gap-2">
                    <Link to={`/orders/place?productId=${product.id}`} className="btn btn-success btn-sm">
                      Order
                    </Link>
                    {isAdmin() && (
                      <>
                        <Link to={`/products/edit/${product.id}`} className="btn btn-outline-primary btn-sm">
                          Edit
                        </Link>
                        <button 
                          onClick={() => handleDelete(product.id)}
                          className="btn btn-outline-danger btn-sm"
                        >
                          Delete
                        </button>
                      </>
                    )}
                  </div>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
