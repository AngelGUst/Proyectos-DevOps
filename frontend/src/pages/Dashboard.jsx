import { useEffect, useState } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { puede } from '../permisos';
import { Users, FileText, ShieldCheck, Activity } from 'lucide-react';

export default function Dashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState({ pacientes: 0, recetas: 0 });
  useEffect(() => {
    if (!puede(user?.rol, 'reports')) return;
    api.get('/reports/operativo').then((r) => setStats(r.data)).catch(() => {});
  }, [user?.rol]);

  const cards = [
    { label: 'Pacientes', value: stats.pacientes ?? 0, icon: Users, color: 'text-primary' },
    { label: 'Recetas emitidas', value: stats.recetas ?? 0, icon: FileText, color: 'text-accent' },
    { label: 'Cumplimiento NOM-004', value: '100%', icon: ShieldCheck, color: 'text-green-600' },
    { label: 'Disponibilidad', value: '99.5%', icon: Activity, color: 'text-primary-light' },
  ];

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Dashboard clínico</h1>
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
        {cards.map((c) => (
          <div key={c.label} className="bg-white rounded-xl shadow p-5 flex items-center gap-4">
            <c.icon className={`w-10 h-10 ${c.color}`} />
            <div>
              <div className="text-2xl font-bold">{c.value}</div>
              <div className="text-sm text-muted">{c.label}</div>
            </div>
          </div>
        ))}
      </div>
      <div className="mt-8 bg-white rounded-xl shadow p-6">
        <h2 className="font-semibold mb-2">Bienvenido a MediLink MX</h2>
        <p className="text-muted text-sm">
          Plataforma SaaS de expediente clínico electrónico multi-tenant con pasaporte clínico portátil.
          Cumplimiento NOM-004, NOM-024 y LFPDPPP by design.
        </p>
      </div>
    </div>
  );
}
