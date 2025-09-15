import { ordersAPI } from './api';

export const getOrders = async () => {
  try {
    return await ordersAPI.getAll();
  } catch (error) {
    console.error('Error fetching orders:', error);
    throw error;
  }
};

export const getOrderById = async (id) => {
  try {
    return await ordersAPI.getById(id);
  } catch (error) {
    console.error('Error fetching order:', error);
    throw error;
  }
};

export const createOrder = async (orderData) => {
  try {
    return await ordersAPI.create(orderData);
  } catch (error) {
    console.error('Error creating order:', error);
    throw error;
  }
};

export const getOrdersByUser = async (userId) => {
  try {
    return await ordersAPI.getByUser(userId);
  } catch (error) {
    console.error('Error fetching user orders:', error);
    throw error;
  }
};

export const getRecentOrders = async () => {
  try {
    return await ordersAPI.getRecent();
  } catch (error) {
    console.error('Error fetching recent orders:', error);
    throw error;
  }
};

export const updateOrderStatus = async (id, status) => {
  try {
    return await ordersAPI.updateStatus(id, status);
  } catch (error) {
    console.error('Error updating order status:', error);
    throw error;
  }
};

export const cancelOrder = async (id) => {
  try {
    await ordersAPI.cancel(id);
  } catch (error) {
    console.error('Error cancelling order:', error);
    throw error;
  }
};
