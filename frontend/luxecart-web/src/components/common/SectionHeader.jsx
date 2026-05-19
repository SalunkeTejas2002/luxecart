import { Link } from 'react-router-dom';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';

export function SectionHeader({ eyebrow, title, description, actionLabel, actionTo }) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      whileInView={{ opacity: 1, y: 0 }}
      viewport={{ once: true }}
      className="mb-10 flex flex-col items-start justify-between gap-4 md:flex-row md:items-end"
    >
      <div className="max-w-2xl">
        {eyebrow && (
          <p className="text-sm font-semibold uppercase tracking-[0.2em] text-luxe-gold">{eyebrow}</p>
        )}
        <h2 className="font-display mt-2 text-3xl font-bold md:text-4xl">{title}</h2>
        {description && <p className="mt-2 max-w-md text-luxe-muted">{description}</p>}
      </div>
      {actionLabel && actionTo && (
        <Button variant="outline" asChild>
          <Link to={actionTo}>{actionLabel}</Link>
        </Button>
      )}
    </motion.div>
  );
}
