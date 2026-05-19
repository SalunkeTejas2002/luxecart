import { Link } from 'react-router-dom';
import { Button } from '@/components/ui/button';
import { ROUTES } from '@/config/routes';

export function NotFoundPage() {
  return (
    <div className="flex min-h-screen flex-col items-center justify-center bg-luxe-cream px-4 text-center dark:bg-luxe-black">
      <h1 className="font-display text-8xl font-bold text-luxe-gold">404</h1>
      <p className="mt-4 text-xl">Page not found</p>
      <Link to={ROUTES.home} className="mt-8">
        <Button>Back to home</Button>
      </Link>
    </div>
  );
}
