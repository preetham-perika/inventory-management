import { LogOut, Package, ShieldCheck } from 'lucide-react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function Navbar() {
  const { isAuthenticated, isAdmin, user, logout } = useAuth();
  const location = useLocation();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <header className="site-header">
      <div className="topbar">
      <Link to="/" className="brand brand-link">
        <div className="brand-icon" aria-hidden="true">
          <Package size={20} />
        </div>
        <div>
          <span className="brand-title">Inventory Platform</span>
          <span className="brand-subtitle">Multi-vertical stock &amp; audit system</span>
        </div>
      </Link>

      <nav className="nav-links" aria-label="Primary navigation">
        {isAuthenticated && !isAdmin && (
          <Link
            to="/dashboard"
            className={`nav-link ${location.pathname === '/dashboard' ? 'nav-link-active' : ''}`}
          >
            My Inventory
          </Link>
        )}

        {isAuthenticated && isAdmin && (
          <Link
            to="/admin"
            className={`nav-link ${location.pathname === '/admin' ? 'nav-link-active' : ''}`}
          >
            <ShieldCheck size={15} aria-hidden="true" />
            Admin Monitor
          </Link>
        )}

        {!isAuthenticated ? (
          <>
            <Link to="/login" className="btn">
              Sign In
            </Link>
            <Link to="/register" className="btn btn-primary">
              Register
            </Link>
          </>
        ) : (
          <div className="user-pill">
            <span className="user-pill-meta">
              <strong>{user.fullName}</strong> &middot; {user.role}
            </span>
            <button type="button" className="btn btn-sm" onClick={handleLogout}>
              <LogOut size={14} aria-hidden="true" />
              Sign Out
            </button>
          </div>
        )}
      </nav>
      </div>
    </header>
  );
}
