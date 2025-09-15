import React, { useState, useEffect } from "react";
import { getOrders, getOrdersByUser, cancelOrder } from "../../services/orderService";
import { useAuth } from "../../contexts/AuthContext";

export default function OrderList() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const { user, isAdmin } = useAuth();

  useEffect(() => {
    loadOrders();
  }, [user]);

  const loadOrders = async () => {
    try {
      setLoading(true);
      console.log("User:", user);
      console.log("Is admin:", isAdmin());
      let data;
      if (isAdmin()) {
        data = await getOrders();
      } else {
        if (!user || !user.id) {
          setError("User not logged in");
          return;
        }
        data = await getOrdersByUser(user.id);
      }
      console.log("Orders data:", data);
      setOrders(data);
    } catch (err) {
      console.error("Error loading orders:", err);
      setError("Failed to load orders: " + err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleCancel = async (id) => {
    if (window.confirm("Are you sure you want to cancel this order?")) {
      try {
        await cancelOrder(id);
        setOrders(orders.map(order => 
          order.id === id ? { ...order, status: 'CANCELLED' } : order
        ));
      } catch (err) {
        setError("Failed to cancel order: " + err.message);
      }
    }
  };

  const handleDeleteOrder = async (id) => {
    if (window.confirm("Are you sure you want to permanently delete this order? This action cannot be undone.")) {
      try {
        await cancelOrder(id); // Using cancelOrder for now, which deletes the order
        setOrders(orders.filter(order => order.id !== id));
        alert("Order deleted successfully!");
      } catch (err) {
        setError("Failed to delete order: " + err.message);
      }
    }
  };

  const getStatusBadgeClass = (status) => {
    switch (status) {
      case 'PENDING': return 'bg-warning';
      case 'COMPLETED': return 'bg-success';
      case 'CANCELLED': return 'bg-danger';
      default: return 'bg-secondary';
    }
  };

  if (loading) return <div className="text-center">Loading orders...</div>;
  if (error) return <div className="alert alert-danger">{error}</div>;

  return (
    <div>
      <h2>Order List</h2>
      
      {orders.length === 0 ? (
        <div className="alert alert-info">No orders found.</div>
      ) : (
        <div className="table-responsive">
          <table className="table table-striped">
            <thead>
              <tr>
                <th>Order ID</th>
                <th>Product</th>
                <th>Quantity</th>
                <th>Total Price</th>
                <th>Status</th>
                <th>Date</th>
                {isAdmin() && <th>Customer</th>}
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((order) => (
                <tr key={order.id}>
                  <td>{order.id}</td>
                  <td>{order.productName || 'N/A'}</td>
                  <td>{order.quantity}</td>
                  <td>${order.totalPrice}</td>
                  <td>
                    <span className={`badge ${getStatusBadgeClass(order.status)}`}>
                      {order.status}
                    </span>
                  </td>
                  <td>{new Date(order.orderDate).toLocaleDateString()}</td>
                  {isAdmin() && (
                    <td>{order.username || 'N/A'}</td>
                  )}
                  <td>
                    {order.status === 'PENDING' && (
                      <button 
                        onClick={() => handleCancel(order.id)}
                        className="btn btn-sm btn-outline-warning me-2"
                      >
                        Cancel
                      </button>
                    )}
                    {isAdmin() && (
                      <button 
                        onClick={() => handleDeleteOrder(order.id)}
                        className="btn btn-sm btn-outline-danger"
                        title="Delete Order"
                      >
                        Delete
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
