import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { mensajeError } from '../services/errores';
import { Stethoscope, LogOut, FileText, HeartPulse, AlertTriangle } from 'lucide-react';

// Portal del paciente: con su sesión ve su propia ficha, notas y signos, sin capturar ningún identificador.
export default function PatientPortal() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  const [tab, setTab] = useState('notas');

  useEffect(() => {
    const cargar = async () => {
      try {
        const p = await api.get('/patients/me');
        const exp = await api.get(`/clinical/expediente/${p.data.id}`);
        const [n, s] = await Promise.all([
          api.get(`/clinical/expedientes/${exp.data.id}/notas`),
          api.get(`/clinical/expedientes/${exp.data.id}/signos`),
        ]);
        setData({ patient: p.data, notas: n.data, signos: s.data });
      } catch (err) {
        setError(err.response?.status === 404
          ? 'Tu cuenta todavía no está ligada a un expediente. Pide en recepción que registren tu correo en tu ficha.'
          : mensajeError(err, 'No se pudo cargar tu expediente'));
      }
    };
    cargar();
  }, []);

  const salir = () => { logout(); navigate('/login'); };
  const p = data?.patient;

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="bg-primary-dark text-white">
        <div className="max-w-3xl mx-auto px-4 py-4 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Stethoscope className="w-6 h-6 text-primary-light" />
            <div>
              <div className="font-bold">Mi expediente</div>
              <div className="text-xs text-white/70">{user?.nombre}</div>
            </div>
          </div>
          <button onClick={salir} className="flex items-center gap-2 text-sm text-white/80 hover:text-white">
            <LogOut className="w-4 h-4" /> Cerrar sesión
          </button>
        </div>
      </header>

      <main className="max-w-3xl mx-auto p-4 md:p-6">
        {!data && !error && <div className="text-muted">Cargando tu expediente...</div>}
        {error && <div role="alert" className="bg-white rounded-xl shadow p-5 text-danger">{error}</div>}

        {p && (
          <>
            <div className="bg-white rounded-xl shadow p-6 mb-4">
              <h1 className="text-xl font-bold">{p.nombre} {p.apellidoPaterno} {p.apellidoMaterno}</h1>
              <div className="text-sm text-muted mt-1">
                CURP: {p.curp || '—'} · Sangre: {p.tipoSangre || '—'} · Nacimiento: {p.fechaNacimiento || '—'}
              </div>
              {p.alergias && (
                <div className="mt-3 flex items-center gap-2 text-sm text-danger">
                  <AlertTriangle className="w-4 h-4" /> Alergias: {p.alergias}
                </div>
              )}
              {p.medicamentosActuales && <div className="text-sm mt-1">Medicamentos: {p.medicamentosActuales}</div>}
            </div>

            <div className="flex gap-2 mb-4">
              <button onClick={() => setTab('notas')} className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm ${tab === 'notas' ? 'bg-primary text-white' : 'bg-white shadow'}`}>
                <FileText className="w-4 h-4" /> Consultas ({data.notas.length})
              </button>
              <button onClick={() => setTab('signos')} className={`flex items-center gap-2 px-4 py-2 rounded-lg text-sm ${tab === 'signos' ? 'bg-primary text-white' : 'bg-white shadow'}`}>
                <HeartPulse className="w-4 h-4" /> Signos vitales ({data.signos.length})
              </button>
            </div>

            {tab === 'notas' && (
              <div className="space-y-3">
                {data.notas.map((n) => (
                  <div key={n.id} className="bg-white rounded-xl shadow p-5 text-sm">
                    <div className="flex justify-between text-xs text-muted mb-2">
                      <span>{new Date(n.creadoEn).toLocaleDateString()}</span>
                      {n.firmada && <span className="text-green-600">● Firmada por el médico</span>}
                    </div>
                    <div><b>Motivo:</b> {n.motivoConsulta}</div>
                    {n.diagnostico && <div><b>Diagnóstico:</b> {n.diagnostico}</div>}
                    {n.tratamiento && <div><b>Tratamiento:</b> {n.tratamiento}</div>}
                    {n.plan && <div><b>Indicaciones:</b> {n.plan}</div>}
                  </div>
                ))}
                {data.notas.length === 0 && <div className="text-muted text-sm">Todavía no tienes consultas registradas.</div>}
              </div>
            )}

            {tab === 'signos' && (
              <div className="bg-white rounded-xl shadow overflow-x-auto">
                <table className="w-full text-sm">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-3 py-2 text-left">Fecha</th><th className="px-3 py-2">Temp</th><th className="px-3 py-2">PA</th>
                      <th className="px-3 py-2">FC</th><th className="px-3 py-2">Peso</th><th className="px-3 py-2">IMC</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.signos.map((s) => (
                      <tr key={s.id} className="border-t text-center">
                        <td className="px-3 py-2 text-left">{new Date(s.tomadoEn).toLocaleDateString()}</td>
                        <td className="px-3 py-2">{s.temperatura ?? '—'}</td>
                        <td className="px-3 py-2">{s.presionSistolica ? `${s.presionSistolica}/${s.presionDiastolica}` : '—'}</td>
                        <td className="px-3 py-2">{s.frecuenciaCardiaca ?? '—'}</td>
                        <td className="px-3 py-2">{s.peso ?? '—'}</td>
                        <td className="px-3 py-2">{s.imc ? s.imc.toFixed(1) : '—'}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
                {data.signos.length === 0 && <div className="p-4 text-muted text-sm">Sin registros.</div>}
              </div>
            )}
          </>
        )}
      </main>
    </div>
  );
}
