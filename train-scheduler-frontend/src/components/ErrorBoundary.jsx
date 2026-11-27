import React from 'react';

class ErrorBoundary extends React.Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false, error: null, errorInfo: null };
  }

  static getDerivedStateFromError(error) {
    return { hasError: true };
  }

  componentDidCatch(error, errorInfo) {
    console.error("ErrorBoundary caught an error:", error, errorInfo);
    this.setState({ error, errorInfo });
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="main-content flex items-center justify-center" style={{ minHeight: '80vh' }}>
          <div className="panel" style={{ maxWidth: '600px', width: '100%', textAlign: 'center', borderColor: 'rgba(239, 68, 68, 0.3)' }}>
            <h2 className="mb-4" style={{ color: 'var(--danger-color)' }}>Something went wrong.</h2>
            <p className="mb-4">An unexpected error occurred in the application. Please try reloading the page.</p>
            <button className="btn btn-primary" onClick={() => window.location.reload()}>
              Reload Application
            </button>
            <div className="mt-4 text-left" style={{ background: '#f5f5f5', padding: '1rem', borderRadius: '4px', overflowX: 'auto', color: '#333' }}>
              <code>
                {this.state.error && this.state.error.toString()}
                <br />
                {this.state.errorInfo && this.state.errorInfo.componentStack}
              </code>
            </div>
          </div>
        </div>
      );
    }

    return this.props.children;
  }
}

export default ErrorBoundary;
