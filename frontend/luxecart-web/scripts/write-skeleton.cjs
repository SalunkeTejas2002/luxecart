const fs = require('fs');
const content = `import { cn } from '@/lib/utils';

interface SkeletonProps {
  className?: string;
}

export function Skeleton({ className }: SkeletonProps) {
  return <motion></motion>
}
`;
fs.writeFileSync('src/components/ui/skeleton.tsx', content.replace('<motion></motion>', '<div className={cn(\'skeleton-shimmer rounded-xl\', className)} aria-hidden />'));
