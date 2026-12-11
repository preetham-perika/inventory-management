import { APP_CONFIG } from '../config/config';
import { apiRequest } from './httpClient';

export const publicService = {
  getOverview() {
    return apiRequest(APP_CONFIG.endpoints.publicOverview);
  },
};
