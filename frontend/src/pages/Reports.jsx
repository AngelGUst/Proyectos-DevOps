import { useEffect, useState } from 'react';
import api from '../services/api';
import { mensajeError } from '../services/errores';
import { Users, Stethoscope, FileText, ShieldCheck } from 'lucide-react';

const INDICADORES = [
  { clave: 'pacientes', texto: 'Pacientes registrados', icono: Users },
  { clave: 'consultas', texto: 'Consultas (notas clínicas)', icono: Stethoscope },
  { clave: 'recetas', texto: 'Recetas emitidas', icono: FileText },
  { clave: 'pasaportes', texto: 'Pasaportes generados', icono: ShieldCheck },
];

export default function Reports() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => {
    api.get('/reports/operativo').then((r) => setData(r.data)).catch((err) => setError(mensajeError(err)));
  }, []);

  const consultasPorPaciente = data?.pacientes ? (data.consultas / data.pacientes).toFixed(1) : '0';
  const recetasPorConsulta = data?.consultas ? Math.round((data.recetas / data.consultas) * 100) : 0;

  return (
    <div>
      <h1 className="text-2xl font-bold mb-2">Reportes operativos</h1>
      <p className="text-muted text-sm mb-6">Actividad de tu clínica desde su alta en la plataforma.</p>
      {error && <div role="alert" className="text-danger mb-4">{error}</div>}
      {!data && !error && <div className="text-muted">Cargando...</div>}
      {data && (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
            {INDICADORES.map(({ clave, texto, icono: Icono }) => (
              <div key={clave} className="bg-white rounded-xl shadow p-5 flex items-center gap-4">
                <Icono className="w-9 h-9 text-primary" />
                <div>
                  <div className="text-2xl font-bold">{Number(data[clave] ?? 0).toLocaleString('es-MX')}</div>
                  <div className="text-sm text-muted">{texto}</div>
                </div>
              </div>
            ))}
          </div>
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <div className="bg-white rounded-xl shadow p-5">
              <div className="text-sm text-muted">Consultas por paciente</div>
              <div className="text-3xl font-bold mt-1">{consultasPorPaciente}</div>
            </div>
            <div className="bg-white rounded-xl shadow p-5">
              <div className="text-sm text-muted">Consultas que terminaron en receta</div>
              <div className="text-3xl font-bold mt-1">{recetasPorConsulta}%</div>
              <div className="h-2 bg-gray-100 rounded-full mt-3" aria-hidden="true">
                <div className="h-2 bg-primary rounded-full" style={{ width: `${Math.min(recetasPorConsulta, 100)}%` }} />
              </div>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
