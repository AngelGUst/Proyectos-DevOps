import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import Layout from './components/Layout';
import Login from './pages/Login';
import RegisterTenant from './pages/RegisterTenant';
import Dashboard from './pages/Dashboard';
import Patients from './pages/Patients';
import PatientDetail from './pages/PatientDetail';
import Passport from './pages/Passport';
import Audit from './pages/Audit';
import Admin from './pages/Admin';
import PatientPortal from './pages/PatientPortal';
import Reports from './pages/Reports';
import { puede } from './permisos';

function Protected({ children }) {
  const { user, loading } = useAuth();
  if (loading) return <div className="p-8 text-center">Cargando...</div>;
  if (!user) return <Navigate to="/login" replace />;
  return children;
}

// Solo muestra la página si el rol tiene permiso; si no, vuelve al inicio.
function ConPermiso({ accion, children }) {
  const { user } = useAuth();
  if (!puede(user?.rol, accion)) return <Navigate to="/" replace />;
  return children;
}

function Inicio() {
  const { user } = useAuth();
  if (user?.rol === 'PACIENTE') return <Navigate to="/portal" replace />;
  return <Dashboard />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<RegisterTenant />} />
      <Route path="/portal/*" element={<Protected><PatientPortal /></Protected>} />
      <Route path="/" element={<Protected><Layout /></Protected>}>
        <Route index element={<Inicio />} />
        <Route path="patients" element={<ConPermiso accion="patients"><Patients /></ConPermiso>} />
        <Route path="patients/:id" element={<ConPermiso accion="patients"><PatientDetail /></ConPermiso>} />
        <Route path="passport" element={<ConPermiso accion="passport"><Passport /></ConPermiso>} />
        <Route path="audit" element={<ConPermiso accion="audit"><Audit /></ConPermiso>} />
        <Route path="admin" element={<ConPermiso accion="admin"><Admin /></ConPermiso>} />
        <Route path="reports" element={<ConPermiso accion="reports"><Reports /></ConPermiso>} />
      </Route>
    </Routes>
  );
}
