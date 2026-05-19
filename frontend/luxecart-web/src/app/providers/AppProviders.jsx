import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { useEffect } from 'react';
import { Provider } from 'react-redux';
import { Toaster } from 'sonner';
import { initializeSession, logout, setTokens } from '@/app/store/slices/authSlice';
import { store } from '@/app/store';
import { ThemeProvider } from '@/theme/ThemeProvider';
import { GlobalLoader } from '@/components/common/GlobalLoader';
import { setupHttpInterceptors } from '@/services/http/setupInterceptors';

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      retry: 1,
      refetchOnWindowFocus: false,
      staleTime: 60_000,
    },
  },
});

let interceptorsReady = false;

function Bootstrap({ children }) {
  useEffect(() => {
    if (!interceptorsReady) {
      setupHttpInterceptors(store, { logout, setTokens });
      interceptorsReady = true;
    }
    store.dispatch(initializeSession());
  }, []);

  return children;
}

export function AppProviders({ children }) {
  return (
    <Provider store={store}>
      <QueryClientProvider client={queryClient}>
        <ThemeProvider>
          <Bootstrap>
            {children}
            <GlobalLoader />
            <Toaster
              position="top-right"
              richColors
              closeButton
              toastOptions={{
                className: 'glass-panel',
              }}
            />
          </Bootstrap>
        </ThemeProvider>
      </QueryClientProvider>
    </Provider>
  );
}
