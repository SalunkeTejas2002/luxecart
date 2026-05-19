import axios from 'axios';
import { env } from '@/config/env';
import { tokenStorage } from '@/services/auth/tokenStorage';
import { httpClient } from './client';

let isRefreshing = false;
let refreshQueue = [];

const processQueue = (token) => {
  refreshQueue.forEach((cb) => cb(token));
  refreshQueue = [];
};

export function setupHttpInterceptors(store, { logout, setTokens }) {
  httpClient.interceptors.request.use((config) => {
    const token = tokenStorage.getAccessToken();
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  });

  httpClient.interceptors.response.use(
    (response) => response,
    async (error) => {
      const original = error.config;

      if (error.response?.status !== 401 || !original || original._retry) {
        return Promise.reject(error);
      }

      if (original.url?.includes('/api/v1/auth/refresh')) {
        store.dispatch(logout());
        return Promise.reject(error);
      }

      const refreshToken = tokenStorage.getRefreshToken();
      if (!refreshToken) {
        store.dispatch(logout());
        return Promise.reject(error);
      }

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          refreshQueue.push((token) => {
            if (!token) {
              reject(error);
              return;
            }
            if (original.headers) {
              original.headers.Authorization = `Bearer ${token}`;
            }
            resolve(httpClient(original));
          });
        });
      }

      original._retry = true;
      isRefreshing = true;

      try {
        const { data } = await axios.post(`${env.apiGatewayUrl}/api/v1/auth/refresh`, {
          refreshToken,
        });

        const tokens = data.data;
        store.dispatch(setTokens(tokens));
        processQueue(tokens.accessToken);

        if (original.headers) {
          original.headers.Authorization = `Bearer ${tokens.accessToken}`;
        }
        return httpClient(original);
      } catch (refreshError) {
        processQueue(null);
        store.dispatch(logout());
        return Promise.reject(refreshError);
      } finally {
        isRefreshing = false;
      }
    }
  );
}
