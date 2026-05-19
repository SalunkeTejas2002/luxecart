const ACCESS_KEY = 'luxecart_access_token';
const REFRESH_KEY = 'luxecart_refresh_token';
const EXPIRES_KEY = 'luxecart_token_expires';
const USER_KEY = 'luxecart_user';

export const tokenStorage = {
  save(tokens) {
    sessionStorage.setItem(ACCESS_KEY, tokens.accessToken);
    localStorage.setItem(REFRESH_KEY, tokens.refreshToken);
    localStorage.setItem(EXPIRES_KEY, String(new Date(tokens.accessTokenExpiresAt).getTime()));
    localStorage.setItem(USER_KEY, JSON.stringify(tokens.user));
  },

  getAccessToken() {
    return sessionStorage.getItem(ACCESS_KEY);
  },

  getRefreshToken() {
    return localStorage.getItem(REFRESH_KEY);
  },

  getExpiresAt() {
    const raw = localStorage.getItem(EXPIRES_KEY);
    return raw ? Number(raw) : null;
  },

  getUser() {
    const raw = localStorage.getItem(USER_KEY);
    if (!raw) return null;
    try {
      return JSON.parse(raw);
    } catch {
      return null;
    }
  },

  clear() {
    sessionStorage.removeItem(ACCESS_KEY);
    localStorage.removeItem(REFRESH_KEY);
    localStorage.removeItem(EXPIRES_KEY);
    localStorage.removeItem(USER_KEY);
  },
};
