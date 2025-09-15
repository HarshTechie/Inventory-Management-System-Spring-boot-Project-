// // import React from "react";

// // export default function Home() {
// //   return (
// //     <div className="text-center">
// //       <h1>Welcome to InventoryApp</h1>
// //       <p>Manage your products and orders easily.</p>
// //     </div>
// //   );
// // }
// import React from "react";
// import { Link } from "react-router-dom";

// export default function Home() {
// // TODO: Replace with real data from API
// const stats = [
// { key: 'products', label: 'Products', sub: '6 categories', count: 7, color: 'primary', to: '/products' },
// { key: 'orders', label: 'Orders', sub: '29 completed', count: 50, color: 'success', to: '/orders' },
// { key: 'purchases', label: 'Purchases', sub: '0 today', count: 60, color: 'info', to: '/orders' /* change if you add purchases / },
// { key: 'quotes', label: 'Quotations', sub: '0 today', count: 1, color: 'primary', to: '/orders' / change if you add quotations */ },
// ];

// return (
// <div className="py-3">
// {/* Overview header */}
// <div className="mb-3">
// <small className="text-uppercase text-muted">Overview</small>
// <h3 className="mb-3">Dashboard</h3>
// </div>
//   {/* Stat boxes */}
//   <div className="row g-3 mb-4">
//     {stats.map(s => (
//       <div key={s.key} className="col-12 col-sm-6 col-lg-3">
//         <Link to={s.to} className="text-decoration-none">
//           <div className="card shadow-sm h-100 border-0">
//             <div className="card-body d-flex align-items-center">
//               <div
//                 className={`rounded-3 bg-${s.color} bg-opacity-10 text-${s.color} d-flex align-items-center justify-content-center me-3`}
//                 style={{ width: 44, height: 44 }}
//               >
//                 <span className="fw-bold">{s.label}</span>
//               </div>
//               <div className="flex-grow-1">
//                 <div className="d-flex align-items-baseline gap-2">
//                   <span className="h5 mb-0">{s.count}</span>
//                   <span className="text-muted">{s.label}</span>
//                 </div>
//                 <small className="text-muted">{s.sub}</small>
//               </div>
//             </div>
//           </div>
//         </Link>
//       </div>
//     ))}
//   </div>

//   {/* Welcome text */}
//   <div className="text-center">
//     <h1>Welcome to InventoryApp</h1>
//     <p className="text-muted">Manage your products and orders easily.</p>
//   </div>
// </div>
// );}


import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getProducts, getLowStockProducts } from "../services/productService";
import { getOrders } from "../services/orderService";
import { useAuth } from "../contexts/AuthContext";

export default function Home() {
  const { user, isAuthenticated } = useAuth();
  const [counts, setCounts] = useState({
    products: null,
    orders: null,
    lowStock: null,
    pendingOrders: null,
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    if (isAuthenticated()) {
      loadDashboardData();
    }
  }, [isAuthenticated]);

  const loadDashboardData = async () => {
    try {
      setLoading(true);
      setError("");
      
      const [products, orders, lowStockProducts] = await Promise.all([
        getProducts(),
        getOrders(),
        getLowStockProducts()
      ]);
      
      const pendingOrders = orders.filter(order => order.status === 'PENDING');
      
      setCounts({
        products: products.length,
        orders: orders.length,
        lowStock: lowStockProducts.length,
        pendingOrders: pendingOrders.length,
      });
    } catch (e) {
      setError("Failed to load dashboard stats");
    } finally {
      setLoading(false);
    }
  };

  const boxes = [
    { key: "products", label: "Products", sub: "total items", to: "/products", color: "primary" },
    { key: "orders", label: "Orders", sub: "total orders", to: "/orders", color: "success" },
    { key: "lowStock", label: "Low Stock", sub: "need attention", to: "/products", color: "warning" },
    { key: "pendingOrders", label: "Pending", sub: "awaiting processing", to: "/orders", color: "info" },
  ];

  const valueOrDash = (k) => {
    const v = counts[k];
    return typeof v === "number" ? v : "—";
  };

  return (
    <div className="py-3">
      <div className="mb-3">
        <small className="text-uppercase text-muted">Overview</small>
        <h3 className="mb-3">Dashboard</h3>
        <div className="text-center">
          <h1>Welcome to InventoryApp</h1>
          <p className="text-muted">
            {isAuthenticated() 
              ? `Welcome back, ${user?.fullName}! Manage your products and orders easily.`
              : "Please login to access the full features."
            }
          </p>
        </div>
      </div>

      {error && <div className="alert alert-danger">{error}</div>}

      {isAuthenticated() && (
        <div className="row g-3 mb-4">
          {boxes.map(b => (
            <div key={b.key} className="col-12 col-sm-6 col-lg-3">
              <Link to={b.to} className="text-decoration-none">
                <div className="card shadow-sm h-100 border-0">
                  <div className="card-body d-flex align-items-center">
                    <div
                      className={`rounded-3 bg-${b.color} bg-opacity-10 text-${b.color} d-flex align-items-center justify-content-center me-3`}
                      style={{ width: 44, height: 44 }}
                    >
                      <span className="fw-bold">{b.label.charAt(0)}</span>
                    </div>
                    <div className="flex-grow-1">
                      <div className="d-flex align-items-baseline gap-2">
                        <span className="h5 mb-0">{valueOrDash(b.key)}</span>
                        <span className="text-muted">{b.label}</span>
                      </div>
                      <small className="text-muted">{b.sub}</small>
                    </div>
                  </div>
                </div>
              </Link>
            </div>
          ))}
        </div>
      )}

      {!isAuthenticated() && (
        <div className="text-center">
          <div className="row justify-content-center">
            <div className="col-md-6">
              <div className="card">
                <div className="card-body">
                  <h5 className="card-title">Get Started</h5>
                  <p className="card-text">Login or register to start managing your inventory.</p>
                  <div className="d-flex gap-2 justify-content-center">
                    <Link to="/login" className="btn btn-primary">Login</Link>
                    <Link to="/register" className="btn btn-outline-primary">Register</Link>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}