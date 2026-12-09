import { useState } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { LayoutDashboard, Users, ShieldCheck, FileText, Settings, LogOut, Stethoscope, Menu, X } from 'lucide-react';
import { puede } from '../permisos';

const nav = [
  { to: '/', label: 'Dashboard', icon: LayoutDashboard, clave: 'dashboard' },
  { to: '/patients', label: 'Pacientes', icon: Users, clave: 'patients' },
  { to: '/passport', label: 'Pasaporte', icon: ShieldCheck, clave: 'passport' },
  { to: '/audit', label: 'Auditoría', icon: FileText, clave: 'audit' },
  { to: '/reports', label: 'Reportes', icon: FileText, clave: 'reports' },
  { to: '/admin', label: 'Administración', icon: Settings, clave: 'admin' },
];

export default function Layout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [abierto, setAbierto] = useState(false); // menú en pantallas chicas
  return (
    <div className="flex h-screen">
      {abierto && <div className="fixed inset-0 bg-black/40 z-30 md:hidden" onClick={() => setAbierto(false)} aria-hidden="true" />}
      <aside className={`w-64 bg-primary-dark text-white flex flex-col fixed inset-y-0 left-0 z-40 transform transition-transform md:static md:translate-x-0 ${abierto ? 'translate-x-0' : '-translate-x-full'}`}>
        <div className="p-5 border-b border-white/10 flex items-center gap-2">
          <Stethoscope className="w-7 h-7 text-primary-light" />
          <div>
            <div className="font-bold text-lg">MediLink MX</div>
            <div className="text-xs text-white/60">Expediente Clínico</div>
          </div>
          <button className="ml-auto md:hidden p-1" onClick={() => setAbierto(false)} aria-label="Cerrar menú"><X className="w-5 h-5" /></button>
        </div>
        <nav className="flex-1 p-3 space-y-1">
          {nav.filter((n) => puede(user?.rol, n.clave)).map(({ to, label, icon: Icon }) => (
            <NavLink key={to} to={to} end={to === '/'} onClick={() => setAbierto(false)}
              className={({ isActive }) => `flex items-center gap-3 px-3 py-2 rounded-lg text-sm transition ${isActive ? 'bg-white/15 text-white' : 'text-white/70 hover:bg-white/10 hover:text-white'}`}>
              <Icon className="w-4 h-4" /> {label}
            </NavLink>
          ))}
        </nav>
        <div className="p-4 border-t border-white/10">
          <div className="text-sm font-medium truncate">{user?.nombre || user?.rol}</div>
          <div className="text-xs text-white/60 mb-3">{user?.rol}</div>
          <button onClick={() => { logout(); navigate('/login'); }}
            className="flex items-center gap-2 text-sm text-white/70 hover:text-white">
            <LogOut className="w-4 h-4" /> Cerrar sesión
          </button>
        </div>
      </aside>
      <main className="flex-1 overflow-auto">
        <div className="md:hidden sticky top-0 z-20 bg-primary-dark text-white flex items-center gap-3 px-4 py-3">
          <button onClick={() => setAbierto(true)} aria-label="Abrir menú"><Menu className="w-6 h-6" /></button>
          <span className="font-bold">MediLink MX</span>
        </div>
        <div className="p-4 md:p-6 max-w-7xl mx-auto">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
