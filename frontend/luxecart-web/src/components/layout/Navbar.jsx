import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import {
  LayoutDashboard,
  LogOut,
  Menu,
  Moon,
  Search,
  ShoppingBag,
  Sun,
  User,
} from 'lucide-react';
import { useEffect, useState } from 'react';
import * as DropdownMenu from '@radix-ui/react-dropdown-menu';
import { useAppSelector } from '@/app/store/hooks';
import { selectIsAdmin } from '@/app/store/slices/authSlice';
import { useAuth } from '@/hooks/useAuth';
import { useTheme } from '@/theme/ThemeProvider';
import { ROUTES } from '@/config/routes';
import { env } from '@/config/env';
import { Button } from '@/components/ui/button';
import { cn } from '@/lib/utils';

export function Navbar() {
  const [scrolled, setScrolled] = useState(false);
  const { toggleTheme, resolvedTheme } = useTheme();
  const { isAuthenticated, user, logout } = useAuth();
  const isAdmin = useAppSelector(selectIsAdmin);
  const itemCount = useAppSelector((state) => state.cart.itemCount);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 20);
    onScroll();
    window.addEventListener('scroll', onScroll, { passive: true });
    return () => window.removeEventListener('scroll', onScroll);
  }, []);

  return (
    <motion.header
      initial={{ y: -100 }}
      animate={{ y: 0 }}
      className={cn(
        'fixed left-0 right-0 top-4 z-50 mx-auto max-w-6xl px-4 transition-all duration-300',
        scrolled ? 'top-2' : 'top-4'
      )}
    >
      <nav
        className={cn(
          'glass-nav flex items-center justify-between rounded-full px-5 py-3',
          scrolled && 'shadow-glass-lg'
        )}
      >
        <Link to={ROUTES.home} className="font-display text-xl font-bold tracking-tight">
          {env.appName}
        </Link>

        <div className="hidden items-center gap-8 md:flex">
          <Link to={ROUTES.products} className="text-sm font-medium opacity-80 transition hover:opacity-100">
            Shop
          </Link>
          {isAdmin && (
            <Link
              to={ROUTES.admin.dashboard}
              className="text-sm font-medium text-luxe-gold opacity-90 transition hover:opacity-100"
            >
              Admin
            </Link>
          )}
        </div>

        <div className="flex items-center gap-2">
          <Button variant="ghost" size="icon" aria-label="Search">
            <Search className="h-5 w-5" />
          </Button>
          <Button variant="ghost" size="icon" onClick={toggleTheme} aria-label="Toggle theme">
            {resolvedTheme === 'dark' ? <Sun className="h-5 w-5" /> : <Moon className="h-5 w-5" />}
          </Button>

          {isAuthenticated && (
            <Link to={ROUTES.cart}>
              <Button variant="ghost" size="icon" className="relative" aria-label="Cart">
                <ShoppingBag className="h-5 w-5" />
                {itemCount > 0 && (
                  <span className="absolute -right-0.5 -top-0.5 flex h-4 w-4 items-center justify-center rounded-full bg-luxe-gold text-[10px] font-bold text-luxe-black">
                    {itemCount}
                  </span>
                )}
              </Button>
            </Link>
          )}

          {isAuthenticated ? (
            <DropdownMenu.Root>
              <DropdownMenu.Trigger asChild>
                <Button variant="ghost" size="icon" aria-label="Account menu">
                  <User className="h-5 w-5" />
                </Button>
              </DropdownMenu.Trigger>
              <DropdownMenu.Portal>
                <DropdownMenu.Content
                  className="glass-panel z-50 min-w-[200px] rounded-2xl border border-white/10 p-2 shadow-glass-lg"
                  sideOffset={8}
                  align="end"
                >
                  <div className="border-b border-white/10 px-3 py-2">
                    <p className="truncate text-sm font-medium">{user?.email}</p>
                    <p className="text-xs text-luxe-muted">
                      {isAdmin ? 'Administrator' : 'Member'}
                    </p>
                  </div>
                  <DropdownMenu.Item asChild>
                    <Link
                      to={ROUTES.profile}
                      className="flex cursor-pointer items-center gap-2 rounded-xl px-3 py-2 text-sm outline-none hover:bg-white/10"
                    >
                      <User className="h-4 w-4" />
                      Profile
                    </Link>
                  </DropdownMenu.Item>
                  {isAdmin && (
                    <DropdownMenu.Item asChild>
                      <Link
                        to={ROUTES.admin.dashboard}
                        className="flex cursor-pointer items-center gap-2 rounded-xl px-3 py-2 text-sm text-luxe-gold outline-none hover:bg-white/10"
                      >
                        <LayoutDashboard className="h-4 w-4" />
                        Admin dashboard
                      </Link>
                    </DropdownMenu.Item>
                  )}
                  <DropdownMenu.Separator className="my-1 h-px bg-white/10" />
                  <DropdownMenu.Item
                    className="flex cursor-pointer items-center gap-2 rounded-xl px-3 py-2 text-sm text-red-500 outline-none hover:bg-red-500/10"
                    onSelect={() => logout()}
                  >
                    <LogOut className="h-4 w-4" />
                    Sign out
                  </DropdownMenu.Item>
                </DropdownMenu.Content>
              </DropdownMenu.Portal>
            </DropdownMenu.Root>
          ) : (
            <div className="flex items-center gap-2">
              <Link to={ROUTES.login}>
                <Button variant="ghost" size="sm">
                  Sign in
                </Button>
              </Link>
              <Link to={ROUTES.register} className="hidden sm:block">
                <Button size="sm">Join</Button>
              </Link>
            </div>
          )}

          <Button variant="ghost" size="icon" className="md:hidden" aria-label="Menu">
            <Menu className="h-5 w-5" />
          </Button>
        </div>
      </nav>
    </motion.header>
  );
}

