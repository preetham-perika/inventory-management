import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function Footer() {
  const { isAuthenticated, isAdmin } = useAuth();

  return (
    <footer className="site-footer">
      <div className="footer-inner">
        <div className="footer-brand">
          <strong>Inventory Platform</strong>
          <span>SIM &middot; School &middot; Banking &middot; Construction &middot; Retail</span>
        </div>

        <nav className="footer-links" aria-label="Footer navigation">
          <Link to="/">Overview</Link>
          {!isAuthenticated && <Link to="/login">Sign In</Link>}
          {!isAuthenticated && <Link to="/register">Register</Link>}
          {isAuthenticated && !isAdmin && <Link to="/dashboard">My Inventory</Link>}
          {isAuthenticated && isAdmin && <Link to="/admin">Admin Monitor</Link>}
        </nav>

        <div className="footer-copy">
          &copy;2027 Sri Hruday Preetham Perika  &middot; All rights reserved
        </div>
      </div>
    </footer>
  );
}
