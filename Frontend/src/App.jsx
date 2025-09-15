import React from "react";
import { Routes, Route } from "react-router-dom";
import { AuthProvider } from "./contexts/AuthContext";
import Navbar from "./components/common/Navbar";
import Home from "./pages/Home";
import Login from'./Auth/Login';
import Register from "./Auth/Register";
import ProductList from "./components/products/ProductList";
import AddProduct from "./components/products/AddProduct";
import OrderList from "./components/orders/OrderList";
import PlaceOrder from "./components/orders/PlaceOrder";
import NotFound from "./pages/NotFound";

export default function App() {
  return (
    <AuthProvider>
      <Navbar />
      <div className="container mt-4">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/register" element={<Register />} />
          <Route path="/products" element={<ProductList />} />
          <Route path="/products/add" element={<AddProduct />} />
          <Route path="/orders" element={<OrderList />} />
          <Route path="/orders/place" element={<PlaceOrder />} />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </div>
    </AuthProvider>
  );
}
