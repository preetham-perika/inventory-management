import { APP_CONFIG } from '../config/config';
import { apiRequest } from './httpClient';

const BASE = APP_CONFIG.endpoints.products;

export const inventoryService = {
  listProducts({ search = '', category = 'ALL', lowStockOnly = false } = {}) {
    const queryParams = new URLSearchParams();
    if (search.trim()) queryParams.set('search', search.trim());
    if (category && category !== 'ALL') queryParams.set('category', category);
    if (lowStockOnly) queryParams.set('lowStockOnly', 'true');
    const queryString = queryParams.toString();
    return apiRequest(queryString ? `${BASE}?${queryString}` : BASE);
  },

  getSummary() {
    return apiRequest(`${BASE}/summary`);
  },

  getCategories() {
    return apiRequest(`${BASE}/categories`);
  },

  getMovements(limit = 12) {
    return apiRequest(`${BASE}/movements?limit=${limit}`);
  },

  createProduct(productData) {
    return apiRequest(BASE, { method: 'POST', body: JSON.stringify(productData) });
  },

  updateProduct(productCode, productData) {
    return apiRequest(`${BASE}/${encodeURIComponent(productCode)}`, {
      method: 'PUT',
      body: JSON.stringify(productData),
    });
  },

  restockProduct(productCode, amount, note) {
    return apiRequest(`${BASE}/${encodeURIComponent(productCode)}/restock`, {
      method: 'POST',
      body: JSON.stringify({ amount, note }),
    });
  },

  sellProduct(productCode, amount, note) {
    return apiRequest(`${BASE}/${encodeURIComponent(productCode)}/sell`, {
      method: 'POST',
      body: JSON.stringify({ amount, note }),
    });
  },

  deleteProduct(productCode) {
    return apiRequest(`${BASE}/${encodeURIComponent(productCode)}`, { method: 'DELETE' });
  },
};
