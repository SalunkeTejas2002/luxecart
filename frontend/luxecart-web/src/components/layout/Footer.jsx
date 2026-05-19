import { Link } from 'react-router-dom';
import { env } from '@/config/env';
import { ROUTES } from '@/config/routes';

export function Footer() {
  return (
    <footer className="mt-20 border-t border-white/10 bg-luxe-charcoal/5 py-12 dark:bg-white/5">
      <div className="page-container flex flex-col items-center justify-between gap-6 md:flex-row">
        <p className="font-display text-lg font-semibold">{env.appName}</p>
        <p className="text-sm text-luxe-muted">© {new Date().getFullYear()} LuxeCart. All rights reserved.</p>
        <div className="flex gap-6 text-sm">
          <Link to={ROUTES.products} className="hover:text-luxe-gold">
            Shop
          </Link>
          <Link to={ROUTES.login} className="hover:text-luxe-gold">
            Account
          </Link>
        </div>
      </div>
    </footer>
  );
}
