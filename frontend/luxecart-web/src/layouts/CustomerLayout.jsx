import { Outlet } from 'react-router-dom';
import { Navbar } from '@/components/layout/Navbar';
import { Footer } from '@/components/layout/Footer';

export function CustomerLayout() {
  return (
    <div className="flex min-h-screen flex-col bg-gradient-to-b from-luxe-cream via-white to-luxe-cream/80 dark:from-luxe-black dark:via-luxe-charcoal dark:to-luxe-black">
      <Navbar />
      <main className="flex-1 pt-24">
        <Outlet />
      </main>
      <Footer />
    </div>
  );
}
