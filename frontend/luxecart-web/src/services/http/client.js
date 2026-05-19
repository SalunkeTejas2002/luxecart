import axios from 'axios';
import { env } from '@/config/env';

export const httpClient = axios.create({
  baseURL: env.apiGatewayUrl,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});
