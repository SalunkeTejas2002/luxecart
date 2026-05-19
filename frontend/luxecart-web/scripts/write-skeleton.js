const fs = require('fs');
const content = `import { cn } from '@/lib/utils';

interface SkeletonProps {
  className?: string;
}

export function Skeleton({ className }: SkeletonProps) {
  return <div className={cn('skeleton-shimmer rounded-xl', className)} aria-hidden />;
}
`;
fs.writeFileSync('src/components/ui/skeleton.tsx', content);
