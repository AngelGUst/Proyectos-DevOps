import { useEffect, useState } from 'react';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { puede } from '../permisos';
import Clinicas from './admin/Clinicas';
import Planes from './admin/Planes';
import Usuarios from './admin/Usuarios';
import Sucursales from './admin/Sucursales';
import { Building2, CreditCard, Users, MapPin } from 'lucide-react';

// Catálogos de la plataforma. El SUPER_ADMIN ve todo; el ADMIN_CLINICA, usuarios y sucursales de su clínica.
export default function Admin() {
  const { user } = useAuth();
  const esSuper = puede(user?.rol, 'catalogos');
  const secciones = [
    esSuper && { clave: 'clinicas', texto: 'Clínicas', icono: Building2 },
    esSuper && { clave: 'planes', texto: 'Planes', icono: CreditCard },
    { clave: 'usuarios', texto: 'Usuarios', icono: Users },
    { clave: 'sucursales', texto: 'Sucursales', icono: MapPin },
  ].filter(Boolean);

  const [seccion, setSeccion] = useState(secciones[0].clave);
  const [clinicas, setClinicas] = useState([]);
  const [planes, setPlanes] = useState([]);
  const [metricas, setMetricas] = useState({});

  const cargar = async () => {
    if (!esSuper) return;
    const [t, m, p] = await Promise.all([api.get('/tenants'), api.get('/admin/metrics'), api.get('/admin/plans')]);
    setClinicas(t.data); setMetricas(m.data); setPlanes(p.data);
  };
  useEffect(() => { cargar().catch(() => {}); }, [esSuper]);

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">{esSuper ? 'Administración de la plataforma' : 'Administración de la clínica'}</h1>

      {esSuper && (
        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 mb-6">
          {[
            [metricas.tenantsTotal ?? 0, 'Clínicas registradas'],
            [metricas.tenantsActivos ?? 0, 'Clínicas activas'],
            [`$${Number(metricas.mrr ?? 0).toLocaleString('es-MX')}`, 'Ingreso mensual estimado (MXN)'],
          ].map(([valor, texto]) => (
            <div key={texto} className="bg-white rounded-xl shadow p-5">
              <div className="text-2xl font-bold">{valor}</div>
              <div className="text-sm text-muted">{texto}</div>
            </div>
          ))}
        </div>
      )}

      <div role="tablist" className="flex flex-wrap gap-2 mb-4">
        {secciones.map(({ clave, texto, icono: Icono }) => (
          <button key={clave} role="tab" aria-selected={seccion === clave} onClick={() => setSeccion(clave)}
            className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm ${seccion === clave ? 'bg-primary text-white' : 'bg-white shadow hover:bg-gray-50'}`}>
            <Icono className="w-4 h-4" /> {texto}
          </button>
        ))}
      </div>

      <div className="bg-white rounded-xl shadow p-5">
        {seccion === 'clinicas' && <Clinicas clinicas={clinicas} recargar={cargar} />}
        {seccion === 'planes' && <Planes planes={planes} recargar={cargar} />}
        {seccion === 'usuarios' && <Usuarios clinicas={clinicas} />}
        {seccion === 'sucursales' && <Sucursales clinicas={clinicas} />}
      </div>
    </div>
  );
}
