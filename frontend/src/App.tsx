import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { useAuth, canAccess } from './contexts/AuthContext';
import AppLayout from './components/layout/AppLayout';
import LoginPage from './pages/auth/LoginPage';
import DashboardPage from './pages/DashboardPage';
import PatientListPage from './pages/patients/PatientListPage';
import PatientDetailPage from './pages/patients/PatientDetailPage';
import MedecinListPage from './pages/medecins/MedecinListPage';
import ConsultationListPage from './pages/consultations/ConsultationListPage';
import ConsultationDetailPage from './pages/consultations/ConsultationDetailPage';
import OrdonnanceListPage from './pages/ordonnances/OrdonnanceListPage';
import OrdonnanceDetailPage from './pages/ordonnances/OrdonnanceDetailPage';
import DemandeListPage from './pages/laboratoire/DemandeListPage';
import DemandeDetailPage from './pages/laboratoire/DemandeDetailPage';
import PharmaciePage from './pages/pharmacie/PharmaciePage';

const FullscreenLoader: React.FC = () => (
  <div className="min-h-screen flex items-center justify-center bg-slate-50">
    <div className="text-slate-400 text-sm">Chargement…</div>
  </div>
);

const ProtectedRoute: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const { user, loading } = useAuth();
  if (loading) return <FullscreenLoader />;
  if (!user)   return <Navigate to="/login" replace />;
  return <>{children}</>;
};

const RoleRoute: React.FC<{ module: string; children: React.ReactNode }> = ({ module, children }) => {
  const { user } = useAuth();
  if (!canAccess(user, module)) return <Navigate to="/dashboard" replace />;
  return <>{children}</>;
};

const App: React.FC = () => {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<LoginPage />} />

        <Route path="/" element={
          <ProtectedRoute>
            <AppLayout />
          </ProtectedRoute>
        }>
          <Route index element={<Navigate to="/dashboard" replace />} />
          <Route path="dashboard" element={<DashboardPage />} />

          <Route path="patients"     element={<RoleRoute module="patients"><PatientListPage /></RoleRoute>} />
          <Route path="patients/:id" element={<RoleRoute module="patients"><PatientDetailPage /></RoleRoute>} />

          <Route path="medecins"     element={<RoleRoute module="medecins"><MedecinListPage /></RoleRoute>} />

          <Route path="consultations"     element={<RoleRoute module="consultations"><ConsultationListPage /></RoleRoute>} />
          <Route path="consultations/:id" element={<RoleRoute module="consultations"><ConsultationDetailPage /></RoleRoute>} />

          <Route path="ordonnances"     element={<RoleRoute module="ordonnances"><OrdonnanceListPage /></RoleRoute>} />
          <Route path="ordonnances/:id" element={<RoleRoute module="ordonnances"><OrdonnanceDetailPage /></RoleRoute>} />

          <Route path="laboratoire"     element={<RoleRoute module="laboratoire"><DemandeListPage /></RoleRoute>} />
          <Route path="laboratoire/:id" element={<RoleRoute module="laboratoire"><DemandeDetailPage /></RoleRoute>} />

          <Route path="pharmacie" element={<RoleRoute module="pharmacie"><PharmaciePage /></RoleRoute>} />
        </Route>

        <Route path="*" element={<Navigate to="/dashboard" replace />} />
      </Routes>
    </BrowserRouter>
  );
};

export default App;
