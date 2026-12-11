import { useCallback, useEffect, useState } from 'react';
import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { Footer } from './components/Footer';
import { Navbar } from './components/Navbar';
import { APP_CONFIG } from './config/config';
import { AuthProvider } from './context/AuthContext';
import { AdminPage } from './pages/AdminPage';
import { DashboardPage } from './pages/DashboardPage';
import { LoginPage } from './pages/LoginPage';
import { MaintenancePage } from './pages/MaintenancePage';
import { PublicHomePage } from './pages/PublicHomePage';
import { RegisterPage } from './pages/RegisterPage';
import { ProtectedRoute } from './routes/ProtectedRoute';
import { publicService } from './services/publicService';

export function AppRoutes() {
  const [isMaintenanceMode, setIsMaintenanceMode] = useState(false);

  useEffect(() => {
    const enterMaintenance = () => setIsMaintenanceMode(true);
    window.addEventListener(APP_CONFIG.serviceUnavailableEvent, enterMaintenance);
    return () => {
      window.removeEventListener(APP_CONFIG.serviceUnavailableEvent, enterMaintenance);
    };
  }, []);

  const handleRetryService = useCallback(async () => {
    try {
      await publicService.getOverview();
      setIsMaintenanceMode(false);
      return true;
    } catch {
      return false;
    }
  }, []);

  return (
    <div className="app-layout">
      <Navbar />
      <div className="app-shell">
        {isMaintenanceMode ? (
          <MaintenancePage onRetry={handleRetryService} />
        ) : (
          <Routes>
            <Route path="/" element={<PublicHomePage />} />
            <Route path="/login" element={<LoginPage />} />
            <Route path="/register" element={<RegisterPage />} />
            <Route
              path="/dashboard"
              element={
                <ProtectedRoute requiredRole="CUSTOMER">
                  <DashboardPage />
                </ProtectedRoute>
              }
            />
            <Route
              path="/admin"
              element={
                <ProtectedRoute requiredRole="ADMIN">
                  <AdminPage />
                </ProtectedRoute>
              }
            />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        )}
      </div>
      <Footer />
    </div>
  );
}

export function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <AppRoutes />
      </AuthProvider>
    </BrowserRouter>
  );
}
