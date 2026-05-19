import { httpClient } from '@/services/http/client';

export const authApi = {
  login: (payload) => httpClient.post('/api/v1/auth/login', payload),

  register: (payload) => httpClient.post('/api/v1/auth/register', payload),

  refresh: (refreshToken) => httpClient.post('/api/v1/auth/refresh', { refreshToken }),

  logout: (refreshToken) =>
    httpClient.post('/api/v1/auth/logout', {
      refreshToken,
    }),

  me: () => httpClient.get('/api/v1/auth/me'),
};
