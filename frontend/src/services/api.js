import axios from 'axios';

const GATEWAY_URL = 'http://localhost:8888';

const api = axios.create({
  baseURL: GATEWAY_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Customers API
export const getCustomers = () => api.get('/queries/customers/all');
export const getCustomerById = (id) => api.get(`/queries/customers/${id}`);
export const createCustomer = (data) => api.post('/commands/customers/create', data);

// Products & Categories API
export const getProducts = () => api.get('/queries/products/all');
export const getCategories = () => api.get('/queries/categories/all');
export const createProduct = (data) => api.post('/commands/products/create', data);
export const createCategory = (data) => api.post('/commands/categories/create', data);
export const updateProductStock = (id, quantity) => api.put(`/commands/products/update-stock/${id}`, { quantity });
export const changeProductState = (id, state) => api.put(`/commands/products/change-state/${id}`, { state });

// Orders API
export const getOrders = () => api.get('/queries/orders/all');
export const getOrderById = (id) => api.get(`/queries/orders/${id}`);
export const createOrder = (data) => api.post('/commands/orders/create', data);
export const updateOrderStatus = (id, status) => api.put(`/commands/orders/update-status/${id}`, { status });

// Analytics API
export const getLatestAnalytics = () => api.get('/analytics/latest');

export default api;
