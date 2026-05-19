import { useAppSelector } from '@/app/store/hooks';
import { selectAuthLoading, selectIsHydrated } from '@/app/store/slices/authSlice';

export function GlobalLoader() {
  const uiLoading = useAppSelector((state) => state.ui.globalLoading);
  const authLoading = useAppSelector(selectAuthLoading);
  const isHydrated = useAppSelector(selectIsHydrated);
  const showAuthBootstrap = !isHydrated;

  if (!uiLoading && !authLoading && !showAuthBootstrap) return null;

  return (
    <div className="fixed inset-0 z-[100] flex items-center justify-center bg-black/30 backdrop-blur-sm">
      <div className="h-12 w-12 animate-spin rounded-full border-2 border-luxe-gold border-t-transparent" />
    </div>
  );
}
