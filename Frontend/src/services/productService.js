import { productsAPI } from './api';

export const getProducts = async () => {
  try {
    return await productsAPI.getAll();
  } catch (error) {
    console.error('Error fetching products:', error);
    throw error;
  }
};

export const getProductById = async (id) => {
  try {
    return await productsAPI.getById(id);
  } catch (error) {
    console.error('Error fetching product:', error);
    throw error;
  }
};

export const createProduct = async (product) => {
  try {
    return await productsAPI.create(product);
  } catch (error) {
    console.error('Error creating product:', error);
    throw error;
  }
};

export const updateProduct = async (id, product) => {
  try {
    return await productsAPI.update(id, product);
  } catch (error) {
    console.error('Error updating product:', error);
    throw error;
  }
};

export const deleteProduct = async (id) => {
  try {
    await productsAPI.delete(id);
  } catch (error) {
    console.error('Error deleting product:', error);
    throw error;
  }
};

export const getAvailableProducts = async () => {
  try {
    return await productsAPI.getAvailable();
  } catch (error) {
    console.error('Error fetching available products:', error);
    throw error;
  }
};

export const getLowStockProducts = async () => {
  try {
    return await productsAPI.getLowStock();
  } catch (error) {
    console.error('Error fetching low stock products:', error);
    throw error;
  }
};

export const searchProducts = async (keyword) => {
  try {
    return await productsAPI.search(keyword);
  } catch (error) {
    console.error('Error searching products:', error);
    throw error;
  }
};
