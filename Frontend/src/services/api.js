const API_BASE_URL = 'http://localhost:8080/api';

export const sleep = (ms = 300) => new Promise(res => setTimeout(res, ms))

// Generic API call function
const apiCall = async (endpoint, options = {}) => {
  const url = `${API_BASE_URL}${endpoint}`;
  const config = {
    headers: {
      'Content-Type': 'application/json',
      ...options.headers,
    },
    ...options,
  };

  try {
    const response = await fetch(url, config);
    const data = await response.json();
    
    if (!response.ok) {
      throw new Error(data.message || `HTTP error! status: ${response.status}`);
    }
    
    return data;
  } catch (error) {
    console.error('API call failed:', error);
    throw error;
  }
};

// Auth API calls
export const authAPI = {
  login: async (username, password) => {
    return apiCall('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    });
  },

  register: async (userData) => {
    return apiCall('/auth/register', {
      method: 'POST',
      body: JSON.stringify(userData),
    });
  },

  getUserByUsername: async (username) => {
    return apiCall(`/auth/user/${username}`);
  },

  getAllUsers: async () => {
    return apiCall('/auth/users');
  },

  getUserById: async (id) => {
    return apiCall(`/auth/users/${id}`);
  },

  updateUser: async (id, userData) => {
    return apiCall(`/auth/users/${id}`, {
      method: 'PUT',
      body: JSON.stringify(userData),
    });
  },

  deleteUser: async (id) => {
    return apiCall(`/auth/users/${id}`, {
      method: 'DELETE',
    });
  },
};

// Products API calls
export const productsAPI = {
  getAll: async () => {
    return apiCall('/products');
  },

  getById: async (id) => {
    return apiCall(`/products/${id}`);
  },

  create: async (product) => {
    return apiCall('/products', {
      method: 'POST',
      body: JSON.stringify(product),
    });
  },

  update: async (id, product) => {
    return apiCall(`/products/${id}`, {
      method: 'PUT',
      body: JSON.stringify(product),
    });
  },

  delete: async (id) => {
    const response = await fetch(`${API_BASE_URL}/products/${id}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
      },
    });
    
    if (!response.ok) {
      let errorMessage;
      try {
        const errorData = await response.json();
        errorMessage = errorData.error || errorData.message || `HTTP error! status: ${response.status}`;
      } catch (e) {
        // If response is not JSON, get it as text
        errorMessage = await response.text() || `HTTP error! status: ${response.status}`;
      }
      throw new Error(errorMessage);
    }
    
    // Handle both JSON and text responses
    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
      const data = await response.json();
      return data.message || data;
    } else {
      return response.text();
    }
  },

  getAvailable: async () => {
    return apiCall('/products/available');
  },

  getLowStock: async () => {
    return apiCall('/products/low-stock');
  },

  getByCategory: async (category) => {
    return apiCall(`/products/category/${category}`);
  },

  search: async (keyword) => {
    return apiCall(`/products/search?keyword=${encodeURIComponent(keyword)}`);
  },
};

// Orders API calls
export const ordersAPI = {
  getAll: async () => {
    return apiCall('/orders');
  },

  getById: async (id) => {
    return apiCall(`/orders/${id}`);
  },

  create: async (orderData) => {
    return apiCall('/orders', {
      method: 'POST',
      body: JSON.stringify(orderData),
    });
  },

  getByUser: async (userId) => {
    return apiCall(`/orders/user/${userId}`);
  },

  getRecent: async () => {
    return apiCall('/orders/recent');
  },

  updateStatus: async (id, status) => {
    return apiCall(`/orders/${id}/status`, {
      method: 'PUT',
      body: JSON.stringify({ status }),
    });
  },

  cancel: async (id) => {
    const response = await fetch(`${API_BASE_URL}/orders/${id}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
      },
    });
    
    if (!response.ok) {
      let errorMessage;
      try {
        const errorData = await response.json();
        errorMessage = errorData.error || errorData.message || `HTTP error! status: ${response.status}`;
      } catch (e) {
        errorMessage = await response.text() || `HTTP error! status: ${response.status}`;
      }
      throw new Error(errorMessage);
    }
    
    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
      const data = await response.json();
      return data.message || data;
    } else {
      return response.text();
    }
  },
};
