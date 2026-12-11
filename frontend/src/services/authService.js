import { APP_CONFIG } from '../config/config';
import { apiRequest } from './httpClient';

const BASE = APP_CONFIG.endpoints.auth;

export const authService = {
  register(payload) {
    return apiRequest(`${BASE}/register`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  login(payload) {
    return apiRequest(`${BASE}/login`, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
  },

  getCurrentUser() {
    return apiRequest(`${BASE}/me`);
  },
};
