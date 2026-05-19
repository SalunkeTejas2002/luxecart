import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { ArrowRight, Sparkles, TrendingUp } from 'lucide-react';
import { HeroSection } from '@/components/common/HeroSection';
import { SectionHeader } from '@/components/common/SectionHeader';
import { ProductGrid } from '@/components/product/ProductGrid';
import { Button } from '@/components/ui/button';
import { FEATURED_PRODUCTS, TRENDING_PRODUCTS } from '@/data/mockProducts';
import { ROUTES } from '@/config/routes';

const stats = [
  { label: 'Curated brands', value: '120+' },
  { label: 'Happy clients', value: '48k' },
  { label: 'Avg. rating', value: '4.9★' },
];

export function HomePage() {
  return (
    <div className="relative overflow-hidden">
      <div
        aria-hidden
        className="pointer-events-none absolute inset-0 -z-10 bg-gradient-to-b from-luxe-gold/5 via-transparent to-luxe-cream/50 dark:from-luxe-gold/10 dark:via-luxe-black dark:to-luxe-charcoal"
      />
      <div
        aria-hidden
        className="pointer-events-none absolute -left-40 top-20 h-[28rem] w-[28rem] rounded-full bg-luxe-gold/20 blur-3xl"
      />
      <div
        aria-hidden
        className="pointer-events-none absolute -right-32 top-1/3 h-80 w-80 rounded-full bg-amber-200/30 blur-3xl dark:bg-luxe-gold/10"
      />

      <HeroSection />

      <section className="page-container -mt-4 pb-8">
        <motion.div
          initial={{ opacity: 0, y: 16 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          className="glass-panel grid grid-cols-1 gap-6 rounded-3xl p-6 sm:grid-cols-3 sm:p-8"
        >
          {stats.map((stat, index) => (
            <motion.div
              key={stat.label}
              initial={{ opacity: 0, y: 12 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true }}
              transition={{ delay: index * 0.08 }}
              className="text-center sm:text-left"
            >
              <p className="font-display text-2xl font-bold text-luxe-gold md:text-3xl">{stat.value}</p>
              <p className="mt-1 text-sm text-luxe-muted">{stat.label}</p>
            </motion.div>
          ))}
        </motion.div>
      </section>

      <section className="page-container py-12 md:py-20">
        <SectionHeader
          eyebrow="Curated for you"
          title="Featured Products"
          description="Handpicked luxury pieces from our latest collection."
          actionLabel="View all"
          actionTo={ROUTES.products}
        />
        <ProductGrid products={FEATURED_PRODUCTS.slice(0, 4)} />
      </section>

      <section className="page-container py-12 md:py-20">
        <div className="mb-10 flex items-center gap-3">
          <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-luxe-gold/15 text-luxe-gold">
            <TrendingUp className="h-6 w-6" />
          </div>
          <div>
            <p className="text-sm font-semibold uppercase tracking-[0.2em] text-luxe-gold">Hot right now</p>
            <h2 className="font-display text-3xl font-bold md:text-4xl">Trending Products</h2>
          </div>
        </div>
        <ProductGrid products={TRENDING_PRODUCTS} />
      </section>

      <section className="page-container py-8 md:py-12">
        <motion.div
          initial={{ opacity: 0, scale: 0.98 }}
          whileInView={{ opacity: 1, scale: 1 }}
          viewport={{ once: true }}
          className="relative overflow-hidden rounded-3xl bg-gradient-to-br from-luxe-charcoal via-luxe-slate to-luxe-black p-10 md:p-16"
        >
          <div
            aria-hidden
            className="pointer-events-none absolute -right-20 -top-20 h-64 w-64 rounded-full bg-luxe-gold/30 blur-3xl"
          />
          <div className="relative z-10 max-w-xl">
            <div className="mb-4 inline-flex items-center gap-2 rounded-full border border-luxe-gold/30 bg-luxe-gold/10 px-4 py-1.5 text-xs font-semibold uppercase tracking-wider text-luxe-gold-light">
              <Sparkles className="h-3.5 w-3.5" />
              Members exclusive
            </div>
            <h2 className="font-display text-3xl font-bold text-white md:text-4xl">
              Elevate every moment with LuxeCart
            </h2>
            <p className="mt-4 text-white/70">
              Early access to drops, private styling sessions, and complimentary worldwide shipping.
            </p>
            <div className="mt-8 flex flex-wrap gap-4">
              <Button size="lg" asChild>
                <Link to={ROUTES.register}>
                  Join LuxeCart
                  <ArrowRight className="h-4 w-4" />
                </Link>
              </Button>
              <Button
                variant="outline"
                size="lg"
                className="border-white/30 text-white hover:bg-white/10"
                asChild
              >
                <Link to={ROUTES.products}>Browse catalog</Link>
              </Button>
            </div>
          </div>
        </motion.div>
      </section>

      <section className="page-container pb-24 pt-4">
        <motion.div
          initial={{ opacity: 0, y: 20 }}
          whileInView={{ opacity: 1, y: 0 }}
          viewport={{ once: true }}
          className="glass-panel rounded-3xl bg-gradient-to-r from-luxe-gold/10 via-transparent to-luxe-gold/5 p-10 text-center md:p-16"
        >
          <h2 className="font-display text-2xl font-bold md:text-3xl">Ready to shop luxury?</h2>
          <p className="mx-auto mt-3 max-w-lg text-luxe-muted">
            Create your account for personalized recommendations and a seamless checkout experience.
          </p>
          <div className="mt-8 flex flex-wrap justify-center gap-4">
            <Button size="lg" asChild>
              <Link to={ROUTES.register}>Create account</Link>
            </Button>
            <Button variant="outline" size="lg" asChild>
              <Link to={ROUTES.products}>Shop now</Link>
            </Button>
          </div>
        </motion.div>
      </section>
    </div>
  );
}

