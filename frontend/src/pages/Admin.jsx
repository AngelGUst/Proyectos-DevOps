import { useEffect, useState } from 'react';
import api from '../services/api';

export default function Admin() {
  const [tenants, setTenants] = useState([]);
  const [metrics, setMetrics] = useState({});
  const [plans, setPlans] = useState([]);

  const load = async () => {
    const [t, m, p] = await Promise.all([
      api.get('/tenants'),
      api.get('/admin/metrics'),
      api.get('/admin/plans'),
    ]);
    setTenants(t.data); setMetrics(m.data); setPlans(p.data);
  };
  useEffect(() => { load(); }, []);

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Administración del SaaS</h1>
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
        <div className="bg-white rounded-xl shadow p-5">
          <div className="text-2xl font-bold">{metrics.tenantsTotal ?? 0}</div>
          <div className="text-sm text-muted">Tenants totales</div>
        </div>
        <div className="bg-white rounded-xl shadow p-5">
          <div className="text-2xl font-bold">{metrics.tenantsActivos ?? 0}</div>
          <div className="text-sm text-muted">Tenants activos</div>
        </div>
        <div className="bg-white rounded-xl shadow p-5">
          <div className="text-2xl font-bold">${metrics.mrr ?? 0}</div>
          <div className="text-sm text-muted">MRR estimado (MXN)</div>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow p-6 mb-6">
        <h2 className="font-semibold mb-3">Tenants</h2>
        <table className="w-full text-sm">
          <thead className="bg-gray-50">
            <tr><th className="px-4 py-2 text-left">Nombre</th><th className="px-4 py-2 text-left">Plan</th><th className="px-4 py-2 text-left">Estado</th><th className="px-4 py-2 text-left">Módulos</th></tr>
          </thead>
          <tbody>
            {tenants.map((t) => (
              <tr key={t.id} className="border-t">
                <td className="px-4 py-2">{t.nombre}</td>
                <td className="px-4 py-2">{t.plan}</td>
                <td className="px-4 py-2">{t.estado}</td>
                <td className="px-4 py-2 text-xs text-muted">{t.modulosActivos}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div className="bg-white rounded-xl shadow p-6">
        <h2 className="font-semibold mb-3">Planes de suscripción</h2>
        <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
          {plans.map((p) => (
            <div key={p.id} className="border rounded-lg p-4">
              <div className="font-bold">{p.nombre}</div>
              <div className="text-sm text-muted">Hasta {p.maxMedicos} médicos</div>
              <div className="text-sm">{p.modulos}</div>
              <div className="text-lg font-bold text-primary mt-2">${p.precioMensual} MXN/mes</div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
