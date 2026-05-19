import { forwardRef } from 'react';
import { cn } from '@/lib/utils';

export const Input = forwardRef(
  ({ className, label, labelClassName, error, id, ...props }, ref) => {
    const inputId = id ?? label?.toLowerCase().replace(/\s/g, '-');
    return (
      <div className="w-full space-y-1.5">
        {label && (
          <label
            htmlFor={inputId}
            className={cn('text-sm font-medium text-[rgb(var(--foreground))]/80', labelClassName)}
          >
            {label}
          </label>
        )}
        <input
          id={inputId}
          ref={ref}
          className={cn(
            'flex h-11 w-full rounded-xl border border-white/10 bg-white/50 px-4 text-sm shadow-sm backdrop-blur-sm transition-colors placeholder:text-luxe-muted focus:border-luxe-gold focus:outline-none focus:ring-2 focus:ring-luxe-gold/30 dark:bg-luxe-charcoal/80',
            error && 'border-red-500 focus:border-red-500 focus:ring-red-500/30',
            className
          )}
          {...props}
        />
        {error && <p className="text-xs text-red-500">{error}</p>}
      </div>
    );
  }
);
Input.displayName = 'Input';
