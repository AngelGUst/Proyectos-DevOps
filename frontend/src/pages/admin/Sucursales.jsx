import { useEffect, useState } from 'react';
import api from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import { mensajeError } from '../../services/errores';
import { Campo, claseInput, Aviso, BotonesForm } from '../../components/ui';
import { Plus, Pencil, Trash2 } from 'lucide-react';

export default function Sucursales({ clinicas }) {
  const { user } = useAuth();
  const esSuper = user?.rol === 'SUPER_ADMIN';
  const [clinica, setClinica] = useState(esSuper ? '' : user?.tenantId);
  const [sucursales, setSucursales] = useState([]);
  const [form, setForm] = useState(null);
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const [guardando, setGuardando] = useState(false);

  // El superadmin elige la clínica; por defecto, la primera que no sea la plataforma.
  useEffect(() => {
    if (esSuper && !clinica && clinicas.length) {
      setClinica((clinicas.find((c) => c.id !== '00000000-0000-0000-0000-000000000001') || clinicas[0]).id);
    }
  }, [esSuper, clinica, clinicas]);

  const cargar = () => {
    if (!clinica) return;
    api.get(`/tenants/${clinica}/sucursales`).then((r) => setSucursales(r.data)).catch((err) => setError(mensajeError(err)));
  };
  useEffect(() => { cargar(); }, [clinica]);

  const abrir = (s) => { setError(''); setOk(''); setForm(s ? { id: s.id, nombre: s.nombre, direccion: s.direccion || '' } : { nombre: '', direccion: '' }); };

  const guardar = async (e) => {
    e.preventDefault();
    setGuardando(true); setError('');
    const { id, ...datos } = form;
    try {
      if (id) await api.put(`/tenants/${clinica}/sucursales/${id}`, datos); else await api.post(`/tenants/${clinica}/sucursales`, datos);
      setOk(id ? 'Sucursal actualizada' : 'Sucursal creada');
      setForm(null);
      cargar();
    } catch (err) { setError(mensajeError(err)); } finally { setGuardando(false); }
  };

  const borrar = async (s) => {
    if (!window.confirm(`¿Borrar la sucursal "${s.nombre}"?`)) return;
    setError(''); setOk('');
    try {
      await api.delete(`/tenants/${clinica}/sucursales/${s.id}`);
      setOk(`Sucursal "${s.nombre}" borrada`);
      cargar();
    } catch (err) { setError(mensajeError(err)); }
  };

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
        {esSuper ? (
          <select aria-label="Clínica" className="border rounded-lg px-3 py-2 text-sm" value={clinica} onChange={(e) => { setClinica(e.target.value); setForm(null); }}>
            {clinicas.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>
        ) : <p className="text-sm text-muted">Sedes de tu clínica.</p>}
        {!form && clinica && (
          <button onClick={() => abrir(null)} className="flex items-center gap-2 bg-primary text-white px-3 py-2 rounded-lg text-sm hover:bg-primary-dark">
            <Plus className="w-4 h-4" /> Nueva sucursal
          </button>
        )}
      </div>
      {!form && <div className="mb-3"><Aviso error={error} ok={ok} /></div>}

      {form && (
        <form onSubmit={guardar} className="bg-gray-50 border rounded-xl p-4 mb-4 grid grid-cols-1 md:grid-cols-2 gap-3">
          <Campo label="Nombre *"><input className={claseInput} value={form.nombre} onChange={(e) => setForm({ ...form, nombre: e.target.value })} required /></Campo>
          <Campo label="Dirección"><input className={claseInput} value={form.direccion} onChange={(e) => setForm({ ...form, direccion: e.target.value })} /></Campo>
          <Aviso error={error} />
          <BotonesForm onCancelar={() => setForm(null)} guardando={guardando} texto={form.id ? 'Guardar cambios' : 'Crear sucursal'} />
        </form>
      )}

      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-gray-50"><tr><th className="px-3 py-2 text-left">Nombre</th><th className="px-3 py-2 text-left">Dirección</th><th className="px-3 py-2 text-right">Acciones</th></tr></thead>
          <tbody>
            {sucursales.map((s) => (
              <tr key={s.id} className="border-t">
                <td className="px-3 py-2 font-medium">{s.nombre}</td>
                <td className="px-3 py-2 text-muted">{s.direccion || '—'}</td>
                <td className="px-3 py-2">
                  <div className="flex justify-end gap-1">
                    <button title="Editar" aria-label={`Editar ${s.nombre}`} onClick={() => abrir(s)} className="p-1.5 rounded hover:bg-gray-100"><Pencil className="w-4 h-4" /></button>
                    <button title="Borrar" aria-label={`Borrar ${s.nombre}`} onClick={() => borrar(s)} className="p-1.5 rounded hover:bg-gray-100 text-danger"><Trash2 className="w-4 h-4" /></button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {sucursales.length === 0 && <div className="p-4 text-muted text-sm">Esta clínica no tiene sucursales registradas.</div>}
      </div>
    </div>
  );
}
