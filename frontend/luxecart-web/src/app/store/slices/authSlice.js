import { createAsyncThunk, createSlice } from '@reduxjs/toolkit';
import { authApi } from '@/services/api/authApi';
import { tokenStorage } from '@/services/auth/tokenStorage';

const initialState = {
  user: tokenStorage.getUser(),
  accessToken: tokenStorage.getAccessToken(),
  refreshToken: tokenStorage.getRefreshToken(),
  expiresAt: tokenStorage.getExpiresAt(),
  isAuthenticated: !!tokenStorage.getAccessToken(),
  isHydrated: false,
  status: 'idle',
};

export const login = createAsyncThunk('auth/login', async (payload, { rejectWithValue }) => {
  try {
    const { data } = await authApi.login(payload);
    return data.data;
  } catch (error) {
    return rejectWithValue(error);
  }
});

export const register = createAsyncThunk('auth/register', async (payload, { rejectWithValue }) => {
  try {
    const { data } = await authApi.register(payload);
    return data.data;
  } catch (error) {
    return rejectWithValue(error);
  }
});

export const fetchMe = createAsyncThunk('auth/me', async (_, { rejectWithValue }) => {
  try {
    const { data } = await authApi.me();
    return data.data;
  } catch (error) {
    return rejectWithValue(error);
  }
});

export const initializeSession = createAsyncThunk(
  'auth/initializeSession',
  async (_, { dispatch, rejectWithValue }) => {
    dispatch(hydrateAuth());

    const accessToken = tokenStorage.getAccessToken();
    const refreshToken = tokenStorage.getRefreshToken();

    if (accessToken) {
      try {
        await dispatch(fetchMe()).unwrap();
        return { mode: 'me' };
      } catch {
        /* try refresh below */
      }
    }

    if (refreshToken) {
      try {
        const { data } = await authApi.refresh(refreshToken);
        const tokens = data.data;
        tokenStorage.save(tokens);
        await dispatch(fetchMe()).unwrap();
        return { mode: 'refresh', tokens };
      } catch (error) {
        tokenStorage.clear();
        return rejectWithValue(error);
      }
    }

    return { mode: 'anonymous' };
  }
);

export const logoutThunk = createAsyncThunk('auth/logout', async () => {
  const refresh = tokenStorage.getRefreshToken();
  if (refresh) {
    try {
      await authApi.logout(refresh);
    } catch {
      /* ignore */
    }
  }
});

const applyTokens = (state, tokens) => {
  tokenStorage.save(tokens);
  state.user = tokens.user;
  state.accessToken = tokens.accessToken;
  state.refreshToken = tokens.refreshToken;
  state.expiresAt = new Date(tokens.accessTokenExpiresAt).getTime();
  state.isAuthenticated = true;
};

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    hydrateAuth(state) {
      state.user = tokenStorage.getUser();
      state.accessToken = tokenStorage.getAccessToken();
      state.refreshToken = tokenStorage.getRefreshToken();
      state.expiresAt = tokenStorage.getExpiresAt();
      state.isAuthenticated = !!state.accessToken;
    },
    setTokens(state, action) {
      applyTokens(state, action.payload);
    },
    logout(state) {
      tokenStorage.clear();
      state.user = null;
      state.accessToken = null;
      state.refreshToken = null;
      state.expiresAt = null;
      state.isAuthenticated = false;
      state.status = 'idle';
    },
  },
  extraReducers: (builder) => {
    builder
      .addCase(initializeSession.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(initializeSession.fulfilled, (state, action) => {
        state.isHydrated = true;
        state.status = 'idle';
        if (action.payload?.tokens) {
          applyTokens(state, action.payload.tokens);
        }
      })
      .addCase(initializeSession.rejected, (state) => {
        state.isHydrated = true;
        state.status = 'idle';
        state.user = null;
        state.accessToken = null;
        state.refreshToken = null;
        state.expiresAt = null;
        state.isAuthenticated = false;
        tokenStorage.clear();
      })
      .addCase(login.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(login.fulfilled, (state, action) => {
        applyTokens(state, action.payload);
        state.status = 'idle';
      })
      .addCase(login.rejected, (state) => {
        state.status = 'idle';
      })
      .addCase(register.pending, (state) => {
        state.status = 'loading';
      })
      .addCase(register.fulfilled, (state, action) => {
        applyTokens(state, action.payload);
        state.status = 'idle';
      })
      .addCase(register.rejected, (state) => {
        state.status = 'idle';
      })
      .addCase(fetchMe.fulfilled, (state, action) => {
        state.user = action.payload;
        localStorage.setItem('luxecart_user', JSON.stringify(action.payload));
      })
      .addCase(fetchMe.rejected, (state) => {
        /* caller handles */
      })
      .addCase(logoutThunk.fulfilled, (state) => {
        tokenStorage.clear();
        state.user = null;
        state.accessToken = null;
        state.refreshToken = null;
        state.expiresAt = null;
        state.isAuthenticated = false;
        state.status = 'idle';
      })
      .addCase(logoutThunk.pending, (state) => {
        state.status = 'loading';
      });
  },
});

export const { hydrateAuth, setTokens, logout } = authSlice.actions;

export const selectAuthUser = (state) => state.auth.user;
export const selectIsAuthenticated = (state) => state.auth.isAuthenticated;
export const selectIsHydrated = (state) => state.auth.isHydrated;
export const selectAuthLoading = (state) => state.auth.status === 'loading';
export const selectIsAdmin = (state) => state.auth.user?.roles?.includes('ROLE_ADMIN') ?? false;

export default authSlice.reducer;
