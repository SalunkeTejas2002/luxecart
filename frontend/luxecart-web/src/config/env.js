export const env = {
  apiGatewayUrl: import.meta.env.VITE_API_GATEWAY_URL ?? 'http://localhost:8080',
  appName: import.meta.env.VITE_APP_NAME ?? 'LuxeCart',
  enableMock: import.meta.env.VITE_ENABLE_MOCK === 'true',
};
