import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { puede } from '../permisos';
import { mensajeError } from '../services/errores';
import { Plus, HeartPulse, FileText, Pill, ShieldCheck } from 'lucide-react';

export default function PatientDetail() {
  const { id } = useParams();
  const [patient, setPatient] = useState(null);
  const [expediente, setExpediente] = useState(null);
  const [notas, setNotas] = useState([]);
  const [signos, setSignos] = useState([]);
  const [tab, setTab] = useState('notas');
  const [showNota, setShowNota] = useState(false);
  const [showSigno, setShowSigno] = useState(false);
  const [notaForm, setNotaForm] = useState({ motivoConsulta: '', antecedentes: '', exploracion: '', diagnostico: '', plan: '', tratamiento: '' });
  const [signoForm, setSignoForm] = useState({ temperatura: '', presionSistolica: '', presionDiastolica: '', frecuenciaCardiaca: '', frecuenciaRespiratoria: '', saturacionO2: '', peso: '', talla: '' });
  const [passportCode, setPassportCode] = useState(null);
  const [error, setError] = useState('');

  const { user } = useAuth();
  const load = async () => {
    const p = await api.get(`/patients/${id}`);
    setPatient(p.data);
    if (!puede(user?.rol, 'verExpediente')) return;
    const e = await api.get(`/clinical/expediente/${id}`);
    setExpediente(e.data);
    if (e.data?.id) {
      const n = await api.get(`/clinical/expedientes/${e.data.id}/notas`);
      setNotas(n.data);
      const s = await api.get(`/clinical/expedientes/${e.data.id}/signos`);
      setSignos(s.data);
    }
  };
  useEffect(() => { load(); }, [id, user?.rol]);

  const crearNota = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/clinical/notas', { expedienteId: expediente.id, ...notaForm });
    } catch (err) { setError(mensajeError(err, 'No se pudo guardar la nota')); return; }
    setShowNota(false);
    setNotaForm({ motivoConsulta: '', antecedentes: '', exploracion: '', diagnostico: '', plan: '', tratamiento: '' });
    load();
  };

  const crearSigno = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await api.post('/clinical/signos', { expedienteId: expediente.id, ...signoForm });
    } catch (err) { setError(mensajeError(err, 'No se pudieron guardar los signos')); return; }
    setShowSigno(false);
    setSignoForm({ temperatura: '', presionSistolica: '', presionDiastolica: '', frecuenciaCardiaca: '', frecuenciaRespiratoria: '', saturacionO2: '', peso: '', talla: '' });
    load();
  };

  const generarPasaporte = async () => {
    setError('');
    try {
      const r = await api.post('/passport/generate', { pacienteId: id });
      setPassportCode(r.data);
    } catch (err) { setError(mensajeError(err, 'No se pudo generar el pasaporte')); }
  };

  if (!patient) return <div>Cargando...</div>;

  return (
    <div>
      <div className="bg-white rounded-xl shadow p-6 mb-6">
        <h1 className="text-2xl font-bold">{patient.nombre} {patient.apellidoPaterno} {patient.apellidoMaterno}</h1>
        <div className="text-sm text-muted mt-1">CURP: {patient.curp || '—'} · Tel: {patient.telefono || '—'} · Sangre: {patient.tipoSangre || '—'}</div>
        {patient.alergias && <div className="mt-2 text-sm"><span className="font-medium text-danger">Alergias:</span> {patient.alergias}</div>}
        {patient.medicamentosActuales && <div className="text-sm"><span className="font-medium">Medicamentos:</span> {patient.medicamentosActuales}</div>}
        {puede(user?.rol, 'passport') && (
        <div className="mt-4 flex gap-2">
          <button onClick={generarPasaporte} className="flex items-center gap-2 bg-accent text-white px-4 py-2 rounded-lg text-sm hover:opacity-90">
            <ShieldCheck className="w-4 h-4" /> Generar pasaporte
          </button>
        </div>
        )}
        {passportCode && (
          <div className="mt-4 p-4 bg-green-50 border border-green-200 rounded-lg">
            <div className="font-medium text-green-800">Código de pasaporte generado</div>
            <div className="text-2xl font-mono font-bold mt-1">{passportCode.codigo}</div>
            <div className="text-xs text-green-700 mt-1">Vigencia: {new Date(passportCode.expiraEn).toLocaleString()}</div>
          </div>
        )}
      </div>

      {puede(user?.rol, 'verExpediente') && (<>
      {error && <div role="alert" className="bg-red-50 border border-red-200 text-danger text-sm rounded-lg px-3 py-2 mb-4">{error}</div>}
      <div className="flex gap-2 mb-4">
        {['notas', 'signos'].map((t) => (
          <button key={t} onClick={() => setTab(t)} className={`px-4 py-2 rounded-lg text-sm ${tab === t ? 'bg-primary text-white' : 'bg-white shadow'}`}>
            {t === 'notas' ? 'Notas clínicas' : 'Signos vitales'}
          </button>
        ))}
      </div>

      {tab === 'notas' && (
        <div>
          {puede(user?.rol, 'crearNota') && (
          <button onClick={() => setShowNota(!showNota)} className="flex items-center gap-2 bg-primary text-white px-4 py-2 rounded-lg text-sm mb-4">
            <Plus className="w-4 h-4" /> Nueva nota NOM-004
          </button>
          )}
          {showNota && puede(user?.rol, 'crearNota') && (
            <form onSubmit={crearNota} className="bg-white rounded-xl shadow p-5 mb-4 space-y-3">
              {[
                ['motivoConsulta', 'Motivo de consulta'],
                ['antecedentes', 'Antecedentes'],
                ['exploracion', 'Exploración física'],
                ['diagnostico', 'Diagnóstico'],
                ['plan', 'Plan'],
                ['tratamiento', 'Tratamiento'],
              ].map(([k, label]) => (
                <div key={k}>
                  <label className="block text-xs font-medium mb-1">{label}</label>
                  <textarea className="w-full border rounded px-2 py-1.5 text-sm" rows={2} value={notaForm[k]} onChange={(e) => setNotaForm({ ...notaForm, [k]: e.target.value })} />
                </div>
              ))}
              <div className="flex justify-end gap-2">
                <button type="button" onClick={() => setShowNota(false)} className="px-4 py-2 text-sm">Cancelar</button>
                <button className="bg-primary text-white px-4 py-2 rounded-lg text-sm">Guardar nota</button>
              </div>
            </form>
          )}
          <div className="space-y-3">
            {notas.map((n) => (
              <div key={n.id} className="bg-white rounded-xl shadow p-5">
                <div className="flex items-center justify-between mb-2">
                  <div className="font-medium">Nota v{n.version} {n.firmada && <span className="text-xs text-green-600 ml-2">● Firmada</span>}</div>
                  <div className="text-xs text-muted">{new Date(n.creadoEn).toLocaleString()}</div>
                </div>
                {n.motivoConsulta && <div className="text-sm"><b>Motivo:</b> {n.motivoConsulta}</div>}
                {n.antecedentes && <div className="text-sm"><b>Antecedentes:</b> {n.antecedentes}</div>}
                {n.exploracion && <div className="text-sm"><b>Exploración:</b> {n.exploracion}</div>}
                {n.diagnostico && <div className="text-sm"><b>Diagnóstico:</b> {n.diagnostico}</div>}
                {n.plan && <div className="text-sm"><b>Plan:</b> {n.plan}</div>}
                {n.tratamiento && <div className="text-sm"><b>Tratamiento:</b> {n.tratamiento}</div>}
              </div>
            ))}
            {notas.length === 0 && <div className="text-muted text-sm">Sin notas clínicas</div>}
          </div>
        </div>
      )}

      {tab === 'signos' && (
        <div>
          {puede(user?.rol, 'registrarSignos') && (
          <button onClick={() => setShowSigno(!showSigno)} className="flex items-center gap-2 bg-primary text-white px-4 py-2 rounded-lg text-sm mb-4">
            <Plus className="w-4 h-4" /> Capturar signos vitales
          </button>
          )}
          {showSigno && puede(user?.rol, 'registrarSignos') && (
            <form onSubmit={crearSigno} className="bg-white rounded-xl shadow p-5 mb-4 grid grid-cols-2 md:grid-cols-4 gap-3">
              {[
                ['temperatura', 'Temperatura °C'],
                ['presionSistolica', 'PA sistólica'],
                ['presionDiastolica', 'PA diastólica'],
                ['frecuenciaCardiaca', 'FC'],
                ['frecuenciaRespiratoria', 'FR'],
                ['saturacionO2', 'SpO2 %'],
                ['peso', 'Peso kg'],
                ['talla', 'Talla cm'],
              ].map(([k, label]) => (
                <div key={k}>
                  <label className="block text-xs font-medium mb-1">{label}</label>
                  <input className="w-full border rounded px-2 py-1.5 text-sm" value={signoForm[k]} onChange={(e) => setSignoForm({ ...signoForm, [k]: e.target.value })} />
                </div>
              ))}
              <div className="col-span-2 md:col-span-4 flex justify-end gap-2">
                <button type="button" onClick={() => setShowSigno(false)} className="px-4 py-2 text-sm">Cancelar</button>
                <button className="bg-primary text-white px-4 py-2 rounded-lg text-sm">Guardar</button>
              </div>
            </form>
          )}
          <div className="bg-white rounded-xl shadow overflow-hidden">
            <table className="w-full text-sm">
              <thead className="bg-gray-50">
                <tr>
                  <th className="px-4 py-3">Fecha</th>
                  <th className="px-4 py-3">Temp</th>
                  <th className="px-4 py-3">PA</th>
                  <th className="px-4 py-3">FC</th>
                  <th className="px-4 py-3">FR</th>
                  <th className="px-4 py-3">SpO2</th>
                  <th className="px-4 py-3">Peso</th>
                  <th className="px-4 py-3">IMC</th>
                </tr>
              </thead>
              <tbody>
                {signos.map((s) => (
                  <tr key={s.id} className="border-t">
                    <td className="px-4 py-2">{new Date(s.tomadoEn).toLocaleString()}</td>
                    <td className="px-4 py-2">{s.temperatura}</td>
                    <td className="px-4 py-2">{s.presionSistolica}/{s.presionDiastolica}</td>
                    <td className="px-4 py-2">{s.frecuenciaCardiaca}</td>
                    <td className="px-4 py-2">{s.frecuenciaRespiratoria}</td>
                    <td className="px-4 py-2">{s.saturacionO2}</td>
                    <td className="px-4 py-2">{s.peso}</td>
                    <td className="px-4 py-2">{s.imc?.toFixed(1)}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
      </>)}
    </div>
  );
}
