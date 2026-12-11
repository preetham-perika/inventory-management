import { APP_CONFIG } from '../config/config';
import { apiRequest } from './httpClient';

const BASE = APP_CONFIG.endpoints.admin;

export const adminService = {
  getGlobalSummary() {
    return apiRequest(`${BASE}/summary`);
  },

  listAllUsers() {
    return apiRequest(`${BASE}/users`);
  },

  listAllProducts({ ownerId = '', inventoryType = '', search = '', lowStockOnly = false } = {}) {
    const queryParams = new URLSearchParams();
    if (ownerId) queryParams.set('ownerId', String(ownerId));
    if (inventoryType && inventoryType !== 'ALL') queryParams.set('inventoryType', inventoryType);
    if (search.trim()) queryParams.set('search', search.trim());
    if (lowStockOnly) queryParams.set('lowStockOnly', 'true');
    const queryString = queryParams.toString();
    return apiRequest(queryString ? `${BASE}/products?${queryString}` : `${BASE}/products`);
  },

  listAllMovements({ ownerId = '', inventoryType = '', limit = 20 } = {}) {
    const queryParams = new URLSearchParams();
    if (ownerId) queryParams.set('ownerId', String(ownerId));
    if (inventoryType && inventoryType !== 'ALL') queryParams.set('inventoryType', inventoryType);
    queryParams.set('limit', String(limit));
    return apiRequest(`${BASE}/movements?${queryParams.toString()}`);
  },
};
