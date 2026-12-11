import { afterEach, describe, expect, it, vi } from 'vitest';
import { APP_CONFIG } from '../config/config';
import { apiRequest } from './httpClient';

describe('httpClient service-unavailable detection', () => {
  afterEach(() => {
    vi.unstubAllGlobals();
  });

  it('dispatches serviceUnavailableEvent when fetch rejects', async () => {
    vi.stubGlobal('fetch', vi.fn().mockRejectedValue(new TypeError('Failed to fetch')));
    const listener = vi.fn();
    window.addEventListener(APP_CONFIG.serviceUnavailableEvent, listener);

    await expect(apiRequest('/public/overview')).rejects.toMatchObject({
      isServiceUnavailable: true,
      status: 503,
    });
    expect(listener).toHaveBeenCalledTimes(1);

    window.removeEventListener(APP_CONFIG.serviceUnavailableEvent, listener);
  });

  it('dispatches serviceUnavailableEvent on 503 gateway responses', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        status: 503,
        ok: false,
        json: async () => null,
      })
    );
    const listener = vi.fn();
    window.addEventListener(APP_CONFIG.serviceUnavailableEvent, listener);

    await expect(apiRequest('/public/overview')).rejects.toMatchObject({
      isServiceUnavailable: true,
      status: 503,
    });
    expect(listener).toHaveBeenCalledTimes(1);

    window.removeEventListener(APP_CONFIG.serviceUnavailableEvent, listener);
  });
});
