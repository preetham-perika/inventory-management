import { APP_CONFIG } from '../config/config';

export function getStoredToken() {
  const token = localStorage.getItem(APP_CONFIG.tokenStorageKey);
  return token && token !== 'undefined' && token !== 'null' ? token : null;
}

function notifyServiceUnavailable(message) {
  if (typeof window !== 'undefined') {
    window.dispatchEvent(new CustomEvent(APP_CONFIG.serviceUnavailableEvent));
  }
  const error = new Error(message || 'Service is currently under maintenance');
  error.status = 503;
  error.isServiceUnavailable = true;
  error.fieldErrors = {};
  return error;
}

/**
 * Dynamic HTTP client built from config.js.
 * Automatically attaches JWT Bearer token, detects backend downtime,
 * and unwraps the backend ApiResponse<T> envelope.
 */
export async function apiRequest(endpointPath, options = {}) {
  const token = getStoredToken();
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  let response;
  try {
    response = await fetch(`${APP_CONFIG.apiBaseUrl}${endpointPath}`, {
      ...options,
      headers,
    });
  } catch {
    throw notifyServiceUnavailable('Unable to reach the inventory service right now.');
  }

  if (response.status === 204) {
    return null;
  }

  const payload = await response.json().catch(() => null);

  // Vite proxy returns 500/502/503/504 without JSON ApiResponse when backend is down
  const isGatewayOrProxyDown =
    response.status === 502 ||
    response.status === 503 ||
    response.status === 504 ||
    (response.status >= 500 && !payload);

  if (isGatewayOrProxyDown) {
    throw notifyServiceUnavailable('Service is temporarily under maintenance.');
  }

  if (!response.ok || payload?.success === false) {
    const error = new Error(payload?.message || `Request failed (${response.status})`);
    error.status = payload?.statusCode || response.status;
    error.fieldErrors = payload?.data && typeof payload.data === 'object' ? payload.data : {};
    throw error;
  }

  // Unwrap ApiResponse<T>.data while preserving raw payload fallback
  return payload && 'data' in payload ? payload.data : payload;
}
