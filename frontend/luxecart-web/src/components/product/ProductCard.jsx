import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { cn } from '@/lib/utils';

export function ProductCard({ product, index = 0 }) {
  const displayPrice = product.discountPrice ?? product.price;
  const hasDiscount = product.discountPrice != null && product.discountPrice < product.price;

  return (
    <motion.article
      initial={{ opacity: 0, y: 24 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true, margin: '-40px' }}
      transition={{ duration: 0.5, delay: index * 0.08 }}
      whileHover={{ y: -6 }}
      className="group"
    >
      <Link to={`/products/${product.slug}`} className="block">
        <div className="glass-panel overflow-hidden rounded-2xl transition-shadow duration-300 group-hover:shadow-glass-lg">
          <div className="relative aspect-[4/5] overflow-hidden bg-gradient-to-br from-luxe-slate to-luxe-charcoal">
            {product.thumbnail ? (
              <img
                src={product.thumbnail}
                alt={product.title}
                className="h-full w-full object-cover transition duration-500 group-hover:scale-105"
              />
            ) : (
              <div className="flex h-full items-center justify-center p-6 text-center">
                <span className="font-display text-lg font-semibold text-white/40">{product.brand}</span>
              </div>
            )}
            {hasDiscount && (
              <span className="absolute left-3 top-3 rounded-full bg-luxe-gold px-3 py-1 text-xs font-bold text-luxe-black">
                Sale
              </span>
            )}
          </div>
          <div className="p-4">
            <p className="text-xs uppercase tracking-wider text-luxe-muted">{product.brand}</p>
            <h3 className="mt-1 font-medium leading-snug">{product.title}</h3>
            <div className="mt-3 flex items-baseline gap-2">
              <span className="text-lg font-semibold">${displayPrice.toLocaleString()}</span>
              {hasDiscount && (
                <span className="text-sm text-luxe-muted line-through">
                  ${product.price.toLocaleString()}
                </span>
              )}
            </div>
            <p className={cn('mt-2 text-xs text-luxe-muted')}>
              ★ {product.rating} · {product.totalReviews} reviews
            </p>
          </div>
        </div>
      </Link>
    </motion.article>
  );
}
