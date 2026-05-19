import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { env } from '@/config/env';
import { ROUTES } from '@/config/routes';

export function AuthCard({ title, subtitle, children, footer }) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 16 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.45 }}
      className="glass-panel w-full rounded-3xl border border-white/10 bg-white/5 p-8 shadow-glass-lg backdrop-blur-xl"
    >
      <div className="mb-8 text-center">
        <Link to={ROUTES.home} className="font-display text-2xl font-bold text-white">
          {env.appName}
        </Link>
        <h1 className="mt-4 font-display text-xl font-semibold text-white">{title}</h1>
        {subtitle && <p className="mt-2 text-sm text-white/60">{subtitle}</p>}
      </div>
      {children}
      {footer}
    </motion.div>
  );
}
