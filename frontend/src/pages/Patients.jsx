import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import { useAuth } from '../context/AuthContext';
import { puede } from '../permisos';
import { mensajeError } from '../services/errores';
import { Plus, Search } from 'lucide-react';

export default function Patients() {
  const { user } = useAuth();
  const puedeCrear = puede(user?.rol, 'crearPaciente');
  const [patients, setPatients] = useState([]);
  const [q, setQ] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [error, setError] = useState('');
  const [guardando, setGuardando] = useState(false);
  const [form, setForm] = useState({ nombre: '', apellidoPaterno: '', apellidoMaterno: '', curp: '', telefono: '', correo: '', fechaNacimiento: '', sexo: 'M', tipoSangre: '', alergias: '', medicamentosActuales: '' });

  const load = () => api.get('/patients', { params: q ? { q } : {} }).then((r) => setPatients(r.data)).catch(() => {});
  useEffect(() => { load(); }, []);

  const search = (e) => { e.preventDefault(); load(); };

  const create = async (e) => {
    e.preventDefault();
    setError(''); setGuardando(true);
    try {
      await api.post('/patients', form);
    } catch (err) {
      setError(mensajeError(err, 'No se pudo registrar al paciente'));
      return;
    } finally { setGuardando(false); }
    setShowForm(false);
    setForm({ nombre: '', apellidoPaterno: '', apellidoMaterno: '', curp: '', telefono: '', correo: '', fechaNacimiento: '', sexo: 'M', tipoSangre: '', alergias: '', medicamentosActuales: '' });
    load();
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold">Pacientes</h1>
        {puedeCrear && (
        <button onClick={() => { setShowForm(!showForm); setError(''); }} className="flex items-center gap-2 bg-primary text-white px-4 py-2 rounded-lg hover:bg-primary-dark">
          <Plus className="w-4 h-4" /> Nuevo paciente
        </button>
        )}
      </div>

      <form onSubmit={search} className="mb-4 flex gap-2">
        <input className="flex-1 border rounded-lg px-3 py-2" placeholder="Buscar por nombre o CURP..." value={q} onChange={(e) => setQ(e.target.value)} />
        <button className="bg-gray-100 px-4 rounded-lg"><Search className="w-4 h-4" /></button>
      </form>

      {showForm && puedeCrear && (
        <form onSubmit={create} className="bg-white rounded-xl shadow p-5 mb-6 grid grid-cols-1 md:grid-cols-2 gap-3">
          {[
            ['nombre', 'Nombre', 'text', true],
            ['apellidoPaterno', 'Apellido paterno', 'text', true],
            ['apellidoMaterno', 'Apellido materno', 'text', false],
            ['curp', 'CURP (18 caracteres)', 'text', false],
            ['telefono', 'Teléfono', 'text', false],
            ['correo', 'Correo', 'email', false],
            ['fechaNacimiento', 'Fecha nacimiento', 'date', false],
          ].map(([k, label, type, req]) => (
            <div key={k}>
              <label className="block text-xs font-medium mb-1">{label}</label>
              <input className="w-full border rounded px-2 py-1.5 text-sm" type={type} value={form[k]} required={req}
                maxLength={k === 'curp' ? 18 : undefined}
                onChange={(e) => setForm({ ...form, [k]: k === 'curp' ? e.target.value.toUpperCase() : e.target.value })} />
            </div>
          ))}
          <div>
            <label className="block text-xs font-medium mb-1">Sexo</label>
            <select className="w-full border rounded px-2 py-1.5 text-sm" value={form.sexo} onChange={(e) => setForm({ ...form, sexo: e.target.value })}>
              <option value="M">Masculino</option>
              <option value="F">Femenino</option>
            </select>
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Tipo de sangre</label>
            <select className="w-full border rounded px-2 py-1.5 text-sm" value={form.tipoSangre} onChange={(e) => setForm({ ...form, tipoSangre: e.target.value })}>
              <option value="">No se sabe</option>
              {['O+', 'O-', 'A+', 'A-', 'B+', 'B-', 'AB+', 'AB-'].map((t) => <option key={t} value={t}>{t}</option>)}
            </select>
          </div>
          <div className="md:col-span-2">
            <label className="block text-xs font-medium mb-1">Alergias</label>
            <input className="w-full border rounded px-2 py-1.5 text-sm" value={form.alergias} onChange={(e) => setForm({ ...form, alergias: e.target.value })} />
          </div>
          <div className="md:col-span-2">
            <label className="block text-xs font-medium mb-1">Medicamentos actuales</label>
            <input className="w-full border rounded px-2 py-1.5 text-sm" value={form.medicamentosActuales} onChange={(e) => setForm({ ...form, medicamentosActuales: e.target.value })} />
          </div>
          {error && <div role="alert" className="md:col-span-2 bg-red-50 border border-red-200 text-danger text-sm rounded-lg px-3 py-2">{error}</div>}
          <div className="md:col-span-2 flex justify-end gap-2">
            <button type="button" onClick={() => setShowForm(false)} className="px-4 py-2 text-sm">Cancelar</button>
            <button disabled={guardando} className="bg-primary text-white px-4 py-2 rounded-lg text-sm disabled:opacity-60">{guardando ? 'Guardando...' : 'Guardar'}</button>
          </div>
        </form>
      )}

      <div className="bg-white rounded-xl shadow overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50 text-left">
            <tr>
              <th className="px-4 py-3">Nombre</th>
              <th className="px-4 py-3">CURP</th>
              <th className="px-4 py-3">Teléfono</th>
              <th className="px-4 py-3">Tipo sangre</th>
              <th className="px-4 py-3"></th>
            </tr>
          </thead>
          <tbody>
            {patients.map((p) => (
              <tr key={p.id} className="border-t hover:bg-gray-50">
                <td className="px-4 py-3 font-medium">{p.nombre} {p.apellidoPaterno} {p.apellidoMaterno}</td>
                <td className="px-4 py-3 text-muted">{p.curp}</td>
                <td className="px-4 py-3">{p.telefono}</td>
                <td className="px-4 py-3">{p.tipoSangre}</td>
                <td className="px-4 py-3 text-right">
                  <Link to={`/patients/${p.id}`} className="text-primary hover:underline">Ver</Link>
                </td>
              </tr>
            ))}
            {patients.length === 0 && <tr><td colSpan={5} className="px-4 py-8 text-center text-muted">Sin pacientes</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
