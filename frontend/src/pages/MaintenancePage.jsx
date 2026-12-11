import { useState } from 'react';
import { RefreshCw, ShieldCheck, Wrench } from 'lucide-react';

export function MaintenancePage({ onRetry }) {
  const [isChecking, setIsChecking] = useState(false);
  const [retryFeedback, setRetryFeedback] = useState('');

  async function handleRetryClick() {
    setIsChecking(true);
    setRetryFeedback('');
    const recovered = await onRetry();
    if (!recovered) {
      setRetryFeedback('Service is still under maintenance. Please try again in a moment.');
    }
    setIsChecking(false);
  }

  return (
    <section className="maintenance-wrapper" aria-labelledby="maintenance-title">
      <div className="card maintenance-card">
        <div className="maintenance-icon" aria-hidden="true">
          <Wrench size={30} />
        </div>

        <span className="badge badge-low">Service Status &middot; Maintenance</span>
        <h1 id="maintenance-title">Currently Under Maintenance</h1>
        <p className="maintenance-copy">
          Our backend inventory service is temporarily unavailable while updates or maintenance
          are underway. Your saved products, stock counts, and audit history remain completely safe.
        </p>

        <div className="maintenance-points">
          <div className="maintenance-point">
            <ShieldCheck size={18} aria-hidden="true" />
            <span>No inventory data has been lost</span>
          </div>
          <div className="maintenance-point">
            <RefreshCw size={18} aria-hidden="true" />
            <span>Click Retry Connection once the server restarts</span>
          </div>
        </div>

        {retryFeedback && <div className="alert-info">{retryFeedback}</div>}

        <div className="maintenance-actions">
          <button
            type="button"
            className="btn btn-primary"
            onClick={handleRetryClick}
            disabled={isChecking}
          >
            <RefreshCw size={16} aria-hidden="true" />
            {isChecking ? 'Checking service...' : 'Retry Connection'}
          </button>
        </div>
      </div>
    </section>
  );
}
