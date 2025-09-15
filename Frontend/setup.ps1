$ErrorActionPreference='Stop'

# Create directories
New-Item -ItemType Directory -Force -Path 'src/components/common','src/components/products','src/components/orders','src/pages','src/services' | Out-Null

# main.jsx
@'
import React from "react";
import ReactDOM from "react-dom/client";
import { BrowserRouter } from "react-router-dom";
import App from "./App";
import "bootstrap/dist/css/bootstrap.min.css";

ReactDOM.createRoot(document.getElementById("root")).render(
  <BrowserRouter>
    <App />
  </BrowserRouter>
);
'@ | Set-Content 'src/main.jsx'

# App.jsx
@'
import React from "react";
import { Routes, Route } from "react-router-dom";
import Navbar from "./components/common/Navbar";
import Home from "./pages/Home";
import ProductList from "./components/products/ProductList";
import AddProduct from "./components/products/AddProduct";
import OrderList from "./components/orders/OrderList";
import PlaceOrder from "./components/orders/PlaceOrder";
import NotFound from "./pages/NotFound";

export default function App() {
  return (
    <>
      <Navbar />
      <div className="container mt-4">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/products" element={<ProductList />} />
          <Route path="/products/add" element={<AddProduct />} />
          <Route path="/orders" element={<OrderList />} />
          <Route path="/orders/place" element={<PlaceOrder />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </div>
    </>
  );
}
'@ | Set-Content 'src/App.jsx'

# Navbar.jsx
@'
import React from "react";
import { Link } from "react-router-dom";

export default function Navbar() {
  return (
    <nav className="navbar navbar-expand-lg navbar-dark bg-dark">
      <div className="container">
        <Link className="navbar-brand" to="/">InventoryApp</Link>
        <div className="collapse navbar-collapse">
          <ul className="navbar-nav ms-auto">
            <li className="nav-item">
              <Link className="nav-link" to="/products">Products</Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/products/add">Add Product</Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/orders">Orders</Link>
            </li>
            <li className="nav-item">
              <Link className="nav-link" to="/orders/place">Place Order</Link>
            </li>
          </ul>
        </div>
      </div>
    </nav>
  );
}
'@ | Set-Content 'src/components/common/Navbar.jsx'

# Home.jsx
@'
import React from "react";

export default function Home() {
  return (
    <div className="text-center">
      <h1>Welcome to InventoryApp</h1>
      <p>Manage your products and orders easily.</p>
    </div>
  );
}
'@ | Set-Content 'src/pages/Home.jsx'

# NotFound.jsx
@'
import React from "react";

export default function NotFound() {
  return (
    <div className="text-center">
      <h1>404 - Page Not Found</h1>
    </div>
  );
}
'@ | Set-Content 'src/pages/NotFound.jsx'

# ProductList.jsx
@'
import React from "react";

export default function ProductList() {
  return (
    <div>
      <h2>Product List</h2>
      <p>Display products here.</p>
    </div>
  );
}
'@ | Set-Content 'src/components/products/ProductList.jsx'

# AddProduct.jsx
@'
import React from "react";

export default function AddProduct() {
  return (
    <div>
      <h2>Add Product</h2>
      <form>
        <div className="mb-3">
          <label className="form-label">Product Name</label>
          <input type="text" className="form-control" />
        </div>
        <button type="submit" className="btn btn-primary">Add</button>
      </form>
    </div>
  );
}
'@ | Set-Content 'src/components/products/AddProduct.jsx'

# OrderList.jsx
@'
import React from "react";

export default function OrderList() {
  return (
    <div>
      <h2>Order List</h2>
      <p>Display orders here.</p>
    </div>
  );
}
'@ | Set-Content 'src/components/orders/OrderList.jsx'

# PlaceOrder.jsx
@'
import React from "react";

export default function PlaceOrder() {
  return (
    <div>
      <h2>Place Order</h2>
      <form>
        <div className="mb-3">
          <label className="form-label">Order Name</label>
          <input type="text" className="form-control" />
        </div>
        <button type="submit" className="btn btn-success">Place Order</button>
      </form>
    </div>
  );
}
'@ | Set-Content 'src/components/orders/PlaceOrder.jsx'

# productService.js
@'
export const getProducts = async () => {
  return [{ id: 1, name: "Sample Product" }];
};
'@ | Set-Content 'src/services/productService.js'

# orderService.js
@'
export const getOrders = async () => {
  return [{ id: 1, name: "Sample Order" }];
};
'@ | Set-Content 'src/services/orderService.js'
