import { Outlet } from 'react-router-dom';
import { AdminSidebar } from '@/components/layout/AdminSidebar';

export function AdminLayout() {
  return (
    <div className="flex min-h-screen bg-luxe-cream dark:bg-luxe-black">
      <AdminSidebar />
      <main className="flex-1 p-6 lg:p-10">
        <Outlet />
      </main>
    </div>
  );
}
