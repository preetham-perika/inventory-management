import { useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { APP_CONFIG } from '../config/config';
import { useAuth } from '../context/AuthContext';

export function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();

  const initialVertical =
    APP_CONFIG.inventoryVerticals.find((item) => item.code === searchParams.get('vertical'))?.code ||
    'SIM_INVENTORY';

  const [formState, setFormState] = useState({
    fullName: '',
    organizationName: '',
    email: '',
    password: '',
    inventoryType: initialVertical,
  });
  const [fieldErrors, setFieldErrors] = useState({});
  const [serverError, setServerError] = useState('');
  const [emailStatusNote, setEmailStatusNote] = useState('');
  const [isSubmitting, setIsSubmitting] = useState(false);

  const handleFieldChange = (fieldName) => (event) => {
    setFormState((previous) => ({ ...previous, [fieldName]: event.target.value }));
  };

  async function handleSubmit(event) {
    event.preventDefault();
    setIsSubmitting(true);
    setFieldErrors({});
    setServerError('');

    try {
      const authPayload = await register({
        fullName: formState.fullName.trim(),
        organizationName: formState.organizationName.trim(),
        email: formState.email.trim(),
        password: formState.password,
        inventoryType: formState.inventoryType,
      });

      const statusMsg =
        authPayload.emailNotificationStatus === 'SENT'
          ? 'Login confirmation email sent to your inbox!'
          : 'Workspace created! (Configure SMTP credentials on the backend to deliver live emails.)';
      setEmailStatusNote(statusMsg);

      setTimeout(() => {
        navigate('/dashboard', { replace: true });
      }, 900);
    } catch (error) {
      setFieldErrors(error.fieldErrors || {});
      setServerError(error.message || 'Registration failed');
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <div className="auth-wrapper">
      <section className="card auth-card">
        <h1>Create Inventory Account</h1>
        <p className="movement-meta">
          Choose the inventory vertical you want to track. Your account summary is emailed upon registration.
        </p>

        {serverError && <div className="alert-error">{serverError}</div>}
        {emailStatusNote && <div className="alert-success">{emailStatusNote}</div>}

        <form onSubmit={handleSubmit} className="form-grid">
          <div className="field">
            <label htmlFor="reg-name">Full Name</label>
            <input
              id="reg-name"
              className="input"
              required
              placeholder="e.g. Priya Sharma"
              value={formState.fullName}
              onChange={handleFieldChange('fullName')}
            />
            {fieldErrors.fullName && <div className="field-error">{fieldErrors.fullName}</div>}
          </div>

          <div className="field">
            <label htmlFor="reg-org">Organization / Business Name</label>
            <input
              id="reg-org"
              className="input"
              required
              placeholder="e.g. Horizon Telecom / St. Mary School"
              value={formState.organizationName}
              onChange={handleFieldChange('organizationName')}
            />
            {fieldErrors.organizationName && (
              <div className="field-error">{fieldErrors.organizationName}</div>
            )}
          </div>

          <div className="field">
            <label htmlFor="reg-vertical">Inventory Service to Provide / Track</label>
            <select
              id="reg-vertical"
              className="input"
              value={formState.inventoryType}
              onChange={handleFieldChange('inventoryType')}
            >
              {APP_CONFIG.inventoryVerticals.map((vertical) => (
                <option key={vertical.code} value={vertical.code}>
                  {vertical.label}
                </option>
              ))}
            </select>
            {fieldErrors.inventoryType && (
              <div className="field-error">{fieldErrors.inventoryType}</div>
            )}
          </div>

          <div className="field">
            <label htmlFor="reg-email">Work Email Address</label>
            <input
              id="reg-email"
              className="input"
              type="email"
              required
              placeholder="you@organization.com"
              value={formState.email}
              onChange={handleFieldChange('email')}
            />
            {fieldErrors.email && <div className="field-error">{fieldErrors.email}</div>}
          </div>

          <div className="field">
            <label htmlFor="reg-password">Password (min 6 characters)</label>
            <input
              id="reg-password"
              className="input"
              type="password"
              minLength={6}
              required
              placeholder="Choose a strong password"
              value={formState.password}
              onChange={handleFieldChange('password')}
            />
            {fieldErrors.password && <div className="field-error">{fieldErrors.password}</div>}
          </div>

          <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
            {isSubmitting ? 'Creating workspace...' : 'Register & Open Workspace'}
          </button>
        </form>

        <p className="auth-footer">
          Already registered? <Link to="/login">Sign in here</Link>
        </p>
      </section>
    </div>
  );
}
