import { Navigate, Outlet } from 'react-router-dom';
import { useAppSelector } from '@/app/store/hooks';
import { ROUTES } from '@/config/routes';

export function AdminRoute() {
  const { isAuthenticated, isHydrated, user } = useAppSelector((state) => state.auth);

  if (!isHydrated) {
    return (
      <div className="flex min-h-screen items-center justify-center">
        <div
          className="h-10 w-10 animate-spin rounded-full border-2 border-luxe-gold border-t-transparent"
          aria-label="Loading"
        />
      </div>
    );
  }

  if (!isAuthenticated) {
    return <Navigate to={ROUTES.login} replace />;
  }

  const isAdmin = user?.roles?.includes('ROLE_ADMIN');
  if (!isAdmin) {
    return <Navigate to={ROUTES.home} replace />;
  }

  return <Outlet />;
}

