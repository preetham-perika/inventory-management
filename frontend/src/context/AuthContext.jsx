import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { APP_CONFIG } from '../config/config';
import { authService } from '../services/authService';

const AuthContext = createContext(null);
const ACTIVITY_EVENTS = ['mousemove', 'mousedown', 'keydown', 'scroll', 'touchstart', 'click'];

function isSessionExpiredByInactivity() {
  const rawLastActivity = localStorage.getItem(APP_CONFIG.lastActivityStorageKey);
  if (!rawLastActivity) return false;
  const elapsedMs = Date.now() - Number(rawLastActivity);
  return Number.isFinite(elapsedMs) && elapsedMs >= APP_CONFIG.inactivityTimeoutMs;
}

function readStoredUser() {
  try {
    if (isSessionExpiredByInactivity()) {
      localStorage.removeItem(APP_CONFIG.tokenStorageKey);
      localStorage.removeItem(APP_CONFIG.userStorageKey);
      localStorage.removeItem(APP_CONFIG.lastActivityStorageKey);
      return null;
    }
    const raw = localStorage.getItem(APP_CONFIG.userStorageKey);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(readStoredUser);
  const [token, setToken] = useState(() => {
    const initialUser = readStoredUser();
    return initialUser ? localStorage.getItem(APP_CONFIG.tokenStorageKey) : null;
  });
  const [logoutReason, setLogoutReason] = useState('');
  const lastRecordedRef = useRef(0);

  const clearSession = useCallback((reason = '') => {
    localStorage.removeItem(APP_CONFIG.tokenStorageKey);
    localStorage.removeItem(APP_CONFIG.userStorageKey);
    localStorage.removeItem(APP_CONFIG.lastActivityStorageKey);
    setToken(null);
    setUser(null);
    setLogoutReason(reason);
  }, []);

  const persistSession = useCallback((authPayload) => {
    const now = Date.now();
    lastRecordedRef.current = now;
    localStorage.setItem(APP_CONFIG.tokenStorageKey, authPayload.token);
    localStorage.setItem(APP_CONFIG.userStorageKey, JSON.stringify(authPayload.user));
    localStorage.setItem(APP_CONFIG.lastActivityStorageKey, String(now));
    setToken(authPayload.token);
    setUser(authPayload.user);
    setLogoutReason('');
    return authPayload;
  }, []);

  const login = useCallback(
    async (credentials) => {
      const authPayload = await authService.login(credentials);
      return persistSession(authPayload);
    },
    [persistSession]
  );

  const register = useCallback(
    async (registrationData) => {
      const authPayload = await authService.register(registrationData);
      return persistSession(authPayload);
    },
    [persistSession]
  );

  const logout = useCallback(() => {
    clearSession('');
  }, [clearSession]);

  const isAuthenticated = Boolean(token && user);

  useEffect(() => {
    if (!isAuthenticated) {
      return undefined;
    }

    let timeoutId = null;

    const scheduleLogout = () => {
      if (timeoutId) {
        clearTimeout(timeoutId);
      }
      timeoutId = setTimeout(() => {
        clearSession('Signed out automatically after 2 minutes of inactivity.');
      }, APP_CONFIG.inactivityTimeoutMs);
    };

    const recordActivity = () => {
      const now = Date.now();
      // Throttle localStorage + timer resets to once per second during rapid mouse movement
      if (now - lastRecordedRef.current < 1000 && timeoutId !== null) {
        return;
      }
      lastRecordedRef.current = now;
      localStorage.setItem(APP_CONFIG.lastActivityStorageKey, String(now));
      scheduleLogout();
    };

    lastRecordedRef.current = Date.now();
    localStorage.setItem(APP_CONFIG.lastActivityStorageKey, String(lastRecordedRef.current));
    scheduleLogout();

    for (const eventName of ACTIVITY_EVENTS) {
      window.addEventListener(eventName, recordActivity, { passive: true });
    }

    return () => {
      if (timeoutId) {
        clearTimeout(timeoutId);
      }
      for (const eventName of ACTIVITY_EVENTS) {
        window.removeEventListener(eventName, recordActivity);
      }
    };
  }, [isAuthenticated, clearSession]);

  const contextValue = useMemo(
    () => ({
      user,
      token,
      isAuthenticated,
      isAdmin: user?.role === 'ADMIN',
      logoutReason,
      clearLogoutReason: () => setLogoutReason(''),
      login,
      register,
      logout,
    }),
    [user, token, isAuthenticated, logoutReason, login, register, logout]
  );

  return <AuthContext.Provider value={contextValue}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside an AuthProvider');
  }
  return context;
}
