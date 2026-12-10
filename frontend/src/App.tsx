import React from 'react';
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom';
import { Lock } from 'lucide-react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { PublicLayout } from './components/layout/PublicLayout';

import { HomePage } from './pages/public/HomePage';
import { RegistroEvaluadorPage } from './pages/public/RegistroEvaluadorPage';
import { EstadoSolicitudPage } from './pages/public/EstadoSolicitudPage';
import { ConfirmarInvitacionPage } from './pages/public/ConfirmarInvitacionPage';
import { ActivacionPage } from './pages/public/ActivacionPage';
import { LoginPage } from './pages/public/LoginPage';
import { RecuperarContrasenaPage } from './pages/public/RecuperarContrasenaPage';

import { ResumenOrganizadorPage } from './pages/organizador/ResumenOrganizadorPage';
import { SolicitudesEvaluadorPage } from './pages/organizador/SolicitudesEvaluadorPage';
import { DetalleSolicitudPage } from './pages/organizador/DetalleSolicitudPage';
import { EvaluadoresAutorizadosPage } from './pages/organizador/EvaluadoresAutorizadosPage';
import { AuditoriaPage } from './pages/organizador/AuditoriaPage';

import { PerfilEvaluadorPage } from './pages/evaluador/PerfilEvaluadorPage';
import { PreferenciasEvaluadorPage } from './pages/evaluador/PreferenciasEvaluadorPage';
import { NotificacionesEvaluadorPage } from './pages/evaluador/NotificacionesEvaluadorPage';

function ProtectedRoute({
  rolesPermitidos,
  children,
}: {
  rolesPermitidos: string[];
  children: React.ReactNode;
}) {
  const { usuario, cargando, tieneRol } = useAuth();

  if (cargando) {
    return (
      <PublicLayout>
        <div className="card">Verificando sesión segura...</div>
      </PublicLayout>
    );
  }

  if (!usuario) {
    return <Navigate to="/login" replace />;
  }

  if (!tieneRol(...rolesPermitidos)) {
    return (
      <PublicLayout>
        <div style={{ maxWidth: 560, margin: '0 auto' }}>
          <section className="card" style={{ textAlign: 'center', padding: 32 }}>
            <Lock size={34} color="var(--color-danger)" aria-hidden="true" />
            <h1 style={{ fontSize: '1.45rem', marginTop: 12 }}>No tienes permiso para esta acción</h1>
            <p className="text-muted" style={{ marginTop: 8, marginBottom: 20 }}>
              Tu rol actual no cuenta con autorización para consultar esta sección de la plataforma.
            </p>
            <Link to="/" className="btn btn-primary">
              Volver al inicio
            </Link>
          </section>
        </div>
      </PublicLayout>
    );
  }

  return <>{children}</>;
}

export function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* Sitio público */}
          <Route path="/" element={<HomePage />} />
          <Route path="/registro-evaluador" element={<RegistroEvaluadorPage />} />
          <Route path="/estado-solicitud" element={<EstadoSolicitudPage />} />
          <Route path="/confirmar-invitacion" element={<ConfirmarInvitacionPage />} />
          <Route path="/activacion" element={<ActivacionPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/recuperar-contrasena" element={<RecuperarContrasenaPage />} />

          {/* Panel del organizador */}
          <Route
            path="/organizador/resumen"
            element={
              <ProtectedRoute rolesPermitidos={['ORGANIZADOR', 'ADMINISTRADOR']}>
                <ResumenOrganizadorPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/organizador/solicitudes"
            element={
              <ProtectedRoute rolesPermitidos={['ORGANIZADOR', 'ADMINISTRADOR']}>
                <SolicitudesEvaluadorPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/organizador/solicitudes/:idSolicitud"
            element={
              <ProtectedRoute rolesPermitidos={['ORGANIZADOR', 'ADMINISTRADOR']}>
                <DetalleSolicitudPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/organizador/evaluadores"
            element={
              <ProtectedRoute rolesPermitidos={['ORGANIZADOR', 'ADMINISTRADOR']}>
                <EvaluadoresAutorizadosPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/organizador/auditoria"
            element={
              <ProtectedRoute rolesPermitidos={['ORGANIZADOR', 'ADMINISTRADOR']}>
                <AuditoriaPage />
              </ProtectedRoute>
            }
          />

          {/* Área del evaluador autorizado */}
          <Route
            path="/evaluador/perfil"
            element={
              <ProtectedRoute rolesPermitidos={['EVALUADOR']}>
                <PerfilEvaluadorPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/evaluador/preferencias"
            element={
              <ProtectedRoute rolesPermitidos={['EVALUADOR']}>
                <PreferenciasEvaluadorPage />
              </ProtectedRoute>
            }
          />
          <Route
            path="/evaluador/notificaciones"
            element={
              <ProtectedRoute rolesPermitidos={['EVALUADOR']}>
                <NotificacionesEvaluadorPage />
              </ProtectedRoute>
            }
          />

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}

export default App;
