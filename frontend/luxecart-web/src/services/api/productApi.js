import { httpClient } from '@/services/http/client';

export const productApi = {
  getProducts: (params) => httpClient.get('/api/v1/products', { params }),

  getProductById: (id) => httpClient.get(`/api/v1/products/${id}`),

  search: (q, params) =>
    httpClient.get('/api/v1/products/search', {
      params: { q, ...params },
    }),

  getFeatured: (params) => httpClient.get('/api/v1/products/featured', { params }),

  getCategories: () => httpClient.get('/api/v1/categories'),
};
