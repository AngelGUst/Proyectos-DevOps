import { useState } from 'react';
import api from '../../services/api';
import { mensajeError } from '../../services/errores';
import { Campo, claseInput, Aviso, BotonesForm, Estado } from '../../components/ui';
import { Plus, Pencil, Ban, RotateCcw } from 'lucide-react';

const PLATAFORMA = '00000000-0000-0000-0000-000000000001';
const VACIO = { nombre: '', rfc: '', plan: 'BASICO', estado: 'ACTIVO', modulosActivos: 'ECE,PASAPORTE,AUDITORIA' };

export default function Clinicas({ clinicas, recargar }) {
  const [form, setForm] = useState(null); // null = cerrado; { id? , ...campos }
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const [guardando, setGuardando] = useState(false);

  const abrir = (c) => {
    setError(''); setOk('');
    setForm(c ? { id: c.id, nombre: c.nombre, rfc: c.rfc || '', plan: c.plan || 'BASICO', estado: c.estado, modulosActivos: c.modulosActivos || '' } : VACIO);
  };

  const guardar = async (e) => {
    e.preventDefault();
    setGuardando(true); setError('');
    const { id, ...datos } = form;
    try {
      if (id) await api.put(`/tenants/${id}`, datos); else await api.post('/tenants', datos);
      setOk(id ? 'Clínica actualizada' : 'Clínica creada');
      setForm(null);
      recargar();
    } catch (err) { setError(mensajeError(err)); } finally { setGuardando(false); }
  };

  const cambiarEstado = async (c) => {
    const suspender = c.estado === 'ACTIVO';
    if (suspender && !window.confirm(`¿Suspender "${c.nombre}"? Sus usuarios ya no podrán iniciar sesión.`)) return;
    setError(''); setOk('');
    try {
      if (suspender) await api.delete(`/tenants/${c.id}`);
      else await api.put(`/tenants/${c.id}`, { nombre: c.nombre, rfc: c.rfc, plan: c.plan, modulosActivos: c.modulosActivos, estado: 'ACTIVO' });
      setOk(suspender ? `"${c.nombre}" suspendida` : `"${c.nombre}" reactivada`);
      recargar();
    } catch (err) { setError(mensajeError(err)); }
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-3">
        <p className="text-sm text-muted">Clínicas que usan la plataforma. Suspender una clínica bloquea el acceso de sus usuarios.</p>
        {!form && (
          <button onClick={() => abrir(null)} className="flex items-center gap-2 bg-primary text-white px-3 py-2 rounded-lg text-sm hover:bg-primary-dark">
            <Plus className="w-4 h-4" /> Nueva clínica
          </button>
        )}
      </div>
      {!form && <div className="mb-3"><Aviso error={error} ok={ok} /></div>}

      {form && (
        <form onSubmit={guardar} className="bg-gray-50 border rounded-xl p-4 mb-4 grid grid-cols-1 md:grid-cols-2 gap-3">
          <Campo label="Nombre *"><input className={claseInput} value={form.nombre} onChange={(e) => setForm({ ...form, nombre: e.target.value })} required /></Campo>
          <Campo label="RFC"><input className={claseInput} value={form.rfc} maxLength={13} onChange={(e) => setForm({ ...form, rfc: e.target.value.toUpperCase() })} /></Campo>
          <Campo label="Plan">
            <select className={claseInput} value={form.plan} onChange={(e) => setForm({ ...form, plan: e.target.value })}>
              <option value="BASICO">Básico</option><option value="PROFESIONAL">Profesional</option><option value="EMPRESARIAL">Empresarial</option>
            </select>
          </Campo>
          <Campo label="Estado">
            <select className={claseInput} value={form.estado} disabled={form.id === PLATAFORMA} onChange={(e) => setForm({ ...form, estado: e.target.value })}>
              <option value="ACTIVO">Activa</option><option value="SUSPENDIDO">Suspendida</option>
            </select>
          </Campo>
          <Campo label="Módulos activos (separados por coma)" ancho>
            <input className={claseInput} value={form.modulosActivos} onChange={(e) => setForm({ ...form, modulosActivos: e.target.value })} />
          </Campo>
          <Aviso error={error} />
          <BotonesForm onCancelar={() => setForm(null)} guardando={guardando} texto={form.id ? 'Guardar cambios' : 'Crear clínica'} />
        </form>
      )}

      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-gray-50">
            <tr><th className="px-3 py-2 text-left">Nombre</th><th className="px-3 py-2 text-left">RFC</th><th className="px-3 py-2 text-left">Plan</th><th className="px-3 py-2 text-left">Estado</th><th className="px-3 py-2 text-right">Acciones</th></tr>
          </thead>
          <tbody>
            {clinicas.map((c) => (
              <tr key={c.id} className="border-t">
                <td className="px-3 py-2 font-medium">{c.nombre}</td>
                <td className="px-3 py-2 text-muted">{c.rfc || '—'}</td>
                <td className="px-3 py-2">{c.plan}</td>
                <td className="px-3 py-2"><Estado valor={c.estado} /></td>
                <td className="px-3 py-2">
                  <div className="flex justify-end gap-1">
                    <button title="Editar" aria-label={`Editar ${c.nombre}`} onClick={() => abrir(c)} className="p-1.5 rounded hover:bg-gray-100"><Pencil className="w-4 h-4" /></button>
                    {c.id !== PLATAFORMA && (
                      <button title={c.estado === 'ACTIVO' ? 'Suspender' : 'Reactivar'} aria-label={`${c.estado === 'ACTIVO' ? 'Suspender' : 'Reactivar'} ${c.nombre}`}
                        onClick={() => cambiarEstado(c)} className={`p-1.5 rounded hover:bg-gray-100 ${c.estado === 'ACTIVO' ? 'text-danger' : 'text-green-700'}`}>
                        {c.estado === 'ACTIVO' ? <Ban className="w-4 h-4" /> : <RotateCcw className="w-4 h-4" />}
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
