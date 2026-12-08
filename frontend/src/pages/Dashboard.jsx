import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { puede } from '../permisos';
import { Users, FileText, ShieldCheck, Stethoscope, UserPlus, HeartPulse, ClipboardList, Settings } from 'lucide-react';

// Accesos directos según lo que cada rol hace con más frecuencia.
const ACCESOS = [
  { accion: 'crearPaciente', to: '/patients', texto: 'Registrar o buscar paciente', icono: UserPlus },
  { accion: 'registrarSignos', to: '/patients', texto: 'Capturar signos vitales', icono: HeartPulse },
  { accion: 'crearNota', to: '/patients', texto: 'Escribir nota de consulta', icono: Stethoscope },
  { accion: 'passport', to: '/passport', texto: 'Recibir un pasaporte clínico', icono: ShieldCheck },
  { accion: 'audit', to: '/audit', texto: 'Revisar la bitácora', icono: ClipboardList },
  { accion: 'admin', to: '/admin', texto: 'Usuarios y catálogos', icono: Settings },
];

export default function Dashboard() {
  const { user } = useAuth();
  const veReportes = puede(user?.rol, 'reports');
  const [stats, setStats] = useState(null);
  useEffect(() => {
    if (!veReportes) return;
    api.get('/reports/operativo').then((r) => setStats(r.data)).catch(() => {});
  }, [veReportes]);

  const accesos = ACCESOS.filter((a) => puede(user?.rol, a.accion))
    .filter((a, i, lista) => lista.findIndex((b) => b.texto === a.texto) === i);

  return (
    <div>
      <h1 className="text-2xl font-bold mb-1">Hola{user?.nombre ? `, ${user.nombre}` : ''}</h1>
      <p className="text-muted text-sm mb-6">¿Qué quieres hacer hoy?</p>

      {veReportes && stats && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
          {[
            [stats.pacientes, 'Pacientes', Users],
            [stats.consultas, 'Consultas', Stethoscope],
            [stats.recetas, 'Recetas emitidas', FileText],
            [stats.pasaportes, 'Pasaportes', ShieldCheck],
          ].map(([valor, texto, Icono]) => (
            <div key={texto} className="bg-white rounded-xl shadow p-5 flex items-center gap-4">
              <Icono className="w-9 h-9 text-primary" />
              <div>
                <div className="text-2xl font-bold">{valor ?? 0}</div>
                <div className="text-sm text-muted">{texto}</div>
              </div>
            </div>
          ))}
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {accesos.map(({ to, texto, icono: Icono }) => (
          <Link key={texto} to={to} className="bg-white rounded-xl shadow p-5 flex items-center gap-3 hover:shadow-md hover:ring-2 hover:ring-primary/30 transition">
            <Icono className="w-6 h-6 text-primary" />
            <span className="font-medium">{texto}</span>
          </Link>
        ))}
      </div>

      <div className="mt-8 bg-white rounded-xl shadow p-6">
        <h2 className="font-semibold mb-2">MediLink MX</h2>
        <p className="text-muted text-sm">
          Expediente clínico electrónico multi-clínica con pasaporte clínico portátil.
          Diseñado conforme a NOM-004, NOM-024 y LFPDPPP.
        </p>
      </div>
    </div>
  );
}
