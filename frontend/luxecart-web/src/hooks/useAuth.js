import { useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'sonner';
import { useAppDispatch, useAppSelector } from '@/app/store/hooks';
import {
  login,
  register,
  logoutThunk,
  selectIsAdmin,
  selectIsAuthenticated,
  selectAuthUser,
  selectAuthLoading,
} from '@/app/store/slices/authSlice';
import { getApiErrorMessage } from '@/lib/apiError';
import { ROUTES } from '@/config/routes';

export function useAuth() {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const user = useAppSelector(selectAuthUser);
  const isAuthenticated = useAppSelector(selectIsAuthenticated);
  const isAdmin = useAppSelector(selectIsAdmin);
  const isLoading = useAppSelector(selectAuthLoading);

  const handleLogin = useCallback(
    async (credentials, redirectTo) => {
      try {
        await dispatch(login(credentials)).unwrap();
        toast.success('Welcome back');
        navigate(redirectTo || ROUTES.home, { replace: true });
      } catch (error) {
        const message = getApiErrorMessage(error, 'Login failed');
        toast.error(message);
        throw error;
      }
    },
    [dispatch, navigate]
  );

  const handleRegister = useCallback(
    async (payload, redirectTo) => {
      try {
        await dispatch(register(payload)).unwrap();
        toast.success('Account created successfully');
        navigate(redirectTo || ROUTES.home, { replace: true });
      } catch (error) {
        const message = getApiErrorMessage(error, 'Registration failed');
        toast.error(message);
        throw error;
      }
    },
    [dispatch, navigate]
  );

  const handleLogout = useCallback(async () => {
    try {
      await dispatch(logoutThunk()).unwrap();
      toast.success('Signed out');
    } catch {
      toast.success('Signed out');
    }
    navigate(ROUTES.home, { replace: true });
  }, [dispatch, navigate]);

  return {
    user,
    isAuthenticated,
    isAdmin,
    isLoading,
    login: handleLogin,
    register: handleRegister,
    logout: handleLogout,
  };
}
