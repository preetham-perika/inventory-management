import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export function LoginPage() {
  const { login, logoutReason, clearLogoutReason } = useAuth();
  const navigate = useNavigate();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [errorMessage, setErrorMessage] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    setIsSubmitting(true);
    setErrorMessage('');
    clearLogoutReason();

    try {
      const authPayload = await login({ email: email.trim(), password });
      const destination = authPayload.user.role === 'ADMIN' ? '/admin' : '/dashboard';
      navigate(destination, { replace: true });
    } catch (error) {
      setErrorMessage(error.message || 'Sign in failed');
    } finally {
      setIsSubmitting(false);
    }
  }

  function fillDemoAccount(demoEmail, demoPassword) {
    setEmail(demoEmail);
    setPassword(demoPassword);
  }

  return (
    <div className="auth-wrapper">
      <section className="card auth-card">
        <h1>Sign In</h1>
        <p className="movement-meta">
          Access your inventory workspace or sign in as Administrator to monitor all organizations.
        </p>

        {logoutReason && <div className="alert-info">{logoutReason}</div>}
        {errorMessage && <div className="alert-error">{errorMessage}</div>}

        <form onSubmit={handleSubmit} className="form-grid">
          <div className="field">
            <label htmlFor="login-email">Email Address</label>
            <input
              id="login-email"
              className="input"
              type="email"
              required
              placeholder="you@company.com"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
            />
          </div>

          <div className="field">
            <label htmlFor="login-password">Password</label>
            <input
              id="login-password"
              className="input"
              type="password"
              required
              placeholder="Enter password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
            />
          </div>

          <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
            {isSubmitting ? 'Signing in...' : 'Sign In'}
          </button>
        </form>

        <div className="demo-box">
          <div className="kpi-label">Quick Demo Accounts</div>
          <div className="demo-actions">
            <button
              type="button"
              className="btn btn-sm"
              onClick={() => fillDemoAccount('admin@inventory.local', 'Admin@123')}
            >
              Admin Console
            </button>
            <button
              type="button"
              className="btn btn-sm"
              onClick={() => fillDemoAccount('sim@telecomhub.local', 'Customer@123')}
            >
              SIM Customer
            </button>
            <button
              type="button"
              className="btn btn-sm"
              onClick={() => fillDemoAccount('school@oakridge.local', 'Customer@123')}
            >
              School Customer
            </button>
            <button
              type="button"
              className="btn btn-sm"
              onClick={() => fillDemoAccount('bank@metrobank.local', 'Customer@123')}
            >
              Banking Customer
            </button>
          </div>
        </div>

        <p className="auth-footer">
          New organization? <Link to="/register">Register and select an inventory service</Link>
        </p>
      </section>
    </div>
  );
}
