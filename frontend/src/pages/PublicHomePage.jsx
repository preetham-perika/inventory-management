import { useEffect, useState } from 'react';
import { ArrowRight, Building2, Layers, PackageCheck } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { publicService } from '../services/publicService';

const VERTICAL_THEME = {
  SIM_INVENTORY: 'vertical-sim',
  SCHOOL_STOCK: 'vertical-school',
  BANKING_INVENTORY: 'vertical-bank',
  CONSTRUCTION_INVENTORY: 'vertical-construction',
  GENERAL_RETAIL: 'vertical-retail',
};

export function PublicHomePage() {
  const { isAuthenticated, isAdmin } = useAuth();
  const [overview, setOverview] = useState(null);
  const [errorMessage, setErrorMessage] = useState('');

  useEffect(() => {
    let active = true;
    publicService
      .getOverview()
      .then((data) => {
        if (active) setOverview(data);
      })
      .catch((error) => {
        if (active) setErrorMessage(error.message || 'Unable to load public showcase');
      });
    return () => {
      active = false;
    };
  }, []);

  let primaryDestination = '/register';
  let primaryLabel = 'Create Free Workspace';
  if (isAuthenticated) {
    primaryDestination = isAdmin ? '/admin' : '/dashboard';
    primaryLabel = isAdmin ? 'Open Admin Monitor' : 'Open My Inventory';
  }

  return (
    <div className="page-stack">
      <section className="card hero-card">
        <div className="hero-content">
          <span className="hero-eyebrow">Multi-Vertical Inventory Platform</span>
          <h1>One inventory engine for SIM, School, Banking &amp; Construction stock</h1>
          <p className="hero-copy">
            Register your organization, choose the inventory vertical you manage, track real-time
            stock levels with automated low-stock alerts, and audit every movement. Administrators
            can monitor all customer stock updates from a dedicated console.
          </p>
          <div className="hero-actions">
            <Link to={primaryDestination} className="btn btn-primary">
              {primaryLabel}
              <ArrowRight size={16} aria-hidden="true" />
            </Link>
            {!isAuthenticated && (
              <Link to="/login" className="btn">
                Sign In to Existing Account
              </Link>
            )}
          </div>
        </div>

        <div className="hero-stats">
          <div className="stat-box">
            <Building2 size={18} aria-hidden="true" />
            <div>
              <div className="kpi-label">Organizations</div>
              <div className="stat-num">{overview?.totalOrganizations ?? '—'}</div>
            </div>
          </div>
          <div className="stat-box">
            <Layers size={18} aria-hidden="true" />
            <div>
              <div className="kpi-label">Catalog Items</div>
              <div className="stat-num">{overview?.totalProducts ?? '—'}</div>
            </div>
          </div>
          <div className="stat-box">
            <PackageCheck size={18} aria-hidden="true" />
            <div>
              <div className="kpi-label">Units Tracked</div>
              <div className="stat-num">{overview?.totalUnits ?? '—'}</div>
            </div>
          </div>
        </div>
      </section>

      {errorMessage && <div className="alert-error">{errorMessage}</div>}

      <section aria-label="Supported inventory verticals">
        <div className="section-heading">
          <h2>Choose Your Inventory Service Vertical</h2>
          <p>Each workspace adapts product codes and category presets to your industry.</p>
        </div>

        <div className="vertical-grid">
          {(overview?.verticals || []).map((vertical) => (
            <article
              key={vertical.code}
              className={`card vertical-card ${VERTICAL_THEME[vertical.code] || 'vertical-retail'}`}
            >
              <div className="vertical-header">
                <h3>{vertical.displayName}</h3>
                <span className="badge badge-ok">{vertical.productCount} items</span>
              </div>
              <p className="movement-meta">{vertical.description}</p>
              <div className="chip-row">
                {vertical.suggestedCategories.map((category) => (
                  <span key={category} className="tag-chip">
                    {category}
                  </span>
                ))}
              </div>
              {!isAuthenticated && (
                <Link to={`/register?vertical=${vertical.code}`} className="btn btn-sm">
                  Start with {vertical.displayName}
                </Link>
              )}
            </article>
          ))}
        </div>
      </section>
    </div>
  );
}
