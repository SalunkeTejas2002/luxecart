import { Link, useLocation } from 'react-router-dom';
import { LayoutDashboard, Package, ShoppingCart } from 'lucide-react';
import { cn } from '@/lib/utils';
import { ROUTES } from '@/config/routes';

const links = [
  { to: ROUTES.admin.dashboard, label: 'Dashboard', icon: LayoutDashboard },
  { to: ROUTES.admin.products, label: 'Products', icon: Package },
  { to: ROUTES.admin.orders, label: 'Orders', icon: ShoppingCart },
];

export function AdminSidebar() {
  const location = useLocation();

  return (
    <aside className="hidden w-64 shrink-0 border-r border-white/10 glass-panel m-4 rounded-2xl p-6 lg:block">
      <p className="font-display mb-8 text-xl font-bold">Admin</p>
      <nav className="space-y-2">
        {links.map(({ to, label, icon: Icon }) => (
          <Link
            key={to}
            to={to}
            className={cn(
              'flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium transition',
              location.pathname === to
                ? 'bg-luxe-gold/20 text-luxe-gold'
                : 'opacity-70 hover:bg-white/5 hover:opacity-100'
            )}
          >
            <Icon className="h-4 w-4" />
            {label}
          </Link>
        ))}
      </nav>
    </aside>
  );
}
