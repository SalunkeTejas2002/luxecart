import { createBrowserRouter, RouterProvider } from 'react-router-dom';
import { CustomerLayout } from '@/layouts/CustomerLayout';
import { AuthLayout } from '@/layouts/AuthLayout';
import { AdminLayout } from '@/layouts/AdminLayout';
import { ProtectedRoute } from '@/app/router/guards/ProtectedRoute';
import { AdminRoute } from '@/app/router/guards/AdminRoute';
import { GuestRoute } from '@/app/router/guards/GuestRoute';
import { HomePage } from '@/pages/public/HomePage';
import { LoginPage } from '@/pages/auth/LoginPage';
import { RegisterPage } from '@/pages/auth/RegisterPage';
import { ProductListingPage } from '@/pages/public/ProductListingPage';
import { ProductDetailPage } from '@/pages/public/ProductDetailPage';
import { CartPage } from '@/pages/customer/CartPage';
import { CheckoutPage } from '@/pages/customer/CheckoutPage';
import { WishlistPage } from '@/pages/customer/WishlistPage';
import { OrdersPage } from '@/pages/customer/OrdersPage';
import { ProfilePage } from '@/pages/customer/ProfilePage';
import { AdminDashboardPage } from '@/pages/admin/AdminDashboardPage';
import { ManageProductsPage } from '@/pages/admin/ManageProductsPage';
import { ManageOrdersPage } from '@/pages/admin/ManageOrdersPage';
import { NotFoundPage } from '@/pages/errors/NotFoundPage';

const router = createBrowserRouter([
  {
    path: '/',
    element: <CustomerLayout />,
    children: [
      { index: true, element: <HomePage /> },
      { path: 'products', element: <ProductListingPage /> },
      { path: 'products/:slugOrId', element: <ProductDetailPage /> },
      {
        element: <ProtectedRoute />,
        children: [
          { path: 'cart', element: <CartPage /> },
          { path: 'checkout', element: <CheckoutPage /> },
          { path: 'wishlist', element: <WishlistPage /> },
          { path: 'orders', element: <OrdersPage /> },
          { path: 'profile', element: <ProfilePage /> },
        ],
      },
    ],
  },
  {
    path: '/login',
    element: <GuestRoute />,
    children: [
      {
        element: <AuthLayout />,
        children: [{ index: true, element: <LoginPage /> }],
      },
    ],
  },
  {
    path: '/register',
    element: <GuestRoute />,
    children: [
      {
        element: <AuthLayout />,
        children: [{ index: true, element: <RegisterPage /> }],
      },
    ],
  },
  {
    path: '/admin',
    element: <AdminRoute />,
    children: [
      {
        element: <AdminLayout />,
        children: [
          { index: true, element: <AdminDashboardPage /> },
          { path: 'dashboard', element: <AdminDashboardPage /> },
          { path: 'products', element: <ManageProductsPage /> },
          { path: 'orders', element: <ManageOrdersPage /> },
        ],
      },
    ],
  },
  { path: '*', element: <NotFoundPage /> },
]);

export function AppRouter() {
  return <RouterProvider router={router} />;
}
