import { Component } from 'react';
import { Button } from '@/components/ui/button';

export class ErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, error: null };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true, error };
  }

  componentDidCatch(error, info) {
    console.error('LuxeCart render error:', error, info);
  }

  handleRetry = () => {
    this.setState({ hasError: false, error: null });
    window.location.href = '/';
  };

  render() {
    if (this.state.hasError) {
      return (
        <div className="flex min-h-screen flex-col items-center justify-center bg-luxe-cream px-4 text-center dark:bg-luxe-black">
          <h1 className="font-display text-2xl font-bold">Something went wrong</h1>
          <p className="mt-2 max-w-md text-sm text-luxe-muted">
            {this.state.error?.message ?? 'An unexpected error occurred.'}
          </p>
          <Button className="mt-6" onClick={this.handleRetry}>
            Reload homepage
          </Button>
        </div>
      );
    }

    return this.props.children;
  }
}
