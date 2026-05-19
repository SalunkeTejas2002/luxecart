import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { ArrowRight } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { ROUTES } from '@/config/routes';

export function HeroSection() {
  return (
    <section className="page-container relative overflow-hidden pb-16 pt-8 md:pt-12">
      <div className="pointer-events-none absolute -left-32 top-0 h-96 w-96 rounded-full bg-luxe-gold/20 blur-3xl" />
      <div className="pointer-events-none absolute -right-32 bottom-0 h-80 w-80 rounded-full bg-luxe-gold/10 blur-3xl" />

      <div className="relative grid items-center gap-12 lg:grid-cols-2">
        <motion.div
          initial={{ opacity: 0, x: -30 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ duration: 0.7, ease: 'easeOut' }}
        >
          <p className="mb-4 text-sm font-semibold uppercase tracking-[0.2em] text-luxe-gold">
            New Season 2026
          </p>
          <h1 className="font-display text-4xl font-bold leading-[1.1] tracking-tight md:text-6xl lg:text-7xl">
            Luxury,
            <br />
            <span className="bg-gradient-to-r from-luxe-gold to-luxe-gold-light bg-clip-text text-transparent">
              Redefined
            </span>
          </h1>
          <p className="mt-6 max-w-lg text-lg text-luxe-muted">
            Discover curated timepieces, designer accessories, and exclusive collections — crafted for
            those who expect more.
          </p>
          <div className="mt-10 flex flex-wrap gap-4">
            <Button size="lg" className="group" asChild>
              <Link to={ROUTES.products}>
                Explore Collection
                <ArrowRight className="h-4 w-4 transition group-hover:translate-x-1" />
              </Link>
            </Button>
            <Button variant="outline" size="lg" asChild>
              <Link to={ROUTES.register}>Become a member</Link>
            </Button>
          </div>
        </motion.div>

        <motion.div
          initial={{ opacity: 0, scale: 0.95 }}
          animate={{ opacity: 1, scale: 1 }}
          transition={{ duration: 0.8, delay: 0.15 }}
          className="relative"
        >
          <div className="glass-panel aspect-[4/5] overflow-hidden rounded-3xl p-1 shadow-glass-lg">
            <div className="flex h-full min-h-[320px] flex-col justify-end rounded-[1.35rem] bg-gradient-to-br from-luxe-charcoal via-luxe-slate to-luxe-black p-8">
              <p className="text-xs uppercase tracking-widest text-luxe-gold-light">Featured</p>
              <p className="font-display mt-2 text-2xl font-bold text-white md:text-3xl">
                Royal Oak Collection
              </p>
              <p className="mt-2 text-sm text-white/60">From $12,400</p>
            </div>
          </div>
        </motion.div>
      </div>
    </section>
  );
}
