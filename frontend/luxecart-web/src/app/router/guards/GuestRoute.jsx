import { Navigate, Outlet } from 'react-router-dom';
import { useAppSelector } from '@/app/store/hooks';
import { selectIsAuthenticated, selectIsHydrated } from '@/app/store/slices/authSlice';
import { ROUTES } from '@/config/routes';

export function GuestRoute() {
  const isAuthenticated = useAppSelector(selectIsAuthenticated);
  const isHydrated = useAppSelector(selectIsHydrated);

  if (!isHydrated) {
    return (
      <div className="flex min-h-screen items-center justify-center bg-luxe-black">
        <div
          className="h-10 w-10 animate-spin rounded-full border-2 border-luxe-gold border-t-transparent"
          aria-label="Loading"
        />
      </div>
    );
  }

  if (isAuthenticated) {
    return <Navigate to={ROUTES.home} replace />;
  }

  return <Outlet />;
}
