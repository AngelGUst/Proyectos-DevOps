import { useState } from 'react';
import api from '../../services/api';
import { mensajeError } from '../../services/errores';
import { Campo, claseInput, Aviso, BotonesForm } from '../../components/ui';
import { Plus, Pencil, Trash2 } from 'lucide-react';

const VACIO = { nombre: '', maxMedicos: 1, modulos: 'ECE', precioMensual: 0 };

export default function Planes({ planes, recargar }) {
  const [form, setForm] = useState(null);
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const [guardando, setGuardando] = useState(false);

  const abrir = (p) => {
    setError(''); setOk('');
    setForm(p ? { id: p.id, nombre: p.nombre, maxMedicos: p.maxMedicos, modulos: p.modulos || '', precioMensual: p.precioMensual ?? 0 } : VACIO);
  };

  const guardar = async (e) => {
    e.preventDefault();
    setGuardando(true); setError('');
    const { id, ...datos } = form;
    const cuerpo = { ...datos, maxMedicos: Number(datos.maxMedicos), precioMensual: Number(datos.precioMensual) };
    try {
      if (id) await api.put(`/admin/plans/${id}`, cuerpo); else await api.post('/admin/plans', cuerpo);
      setOk(id ? 'Plan actualizado' : 'Plan creado');
      setForm(null);
      recargar();
    } catch (err) { setError(mensajeError(err)); } finally { setGuardando(false); }
  };

  const borrar = async (p) => {
    if (!window.confirm(`¿Borrar el plan "${p.nombre}"?`)) return;
    setError(''); setOk('');
    try {
      await api.delete(`/admin/plans/${p.id}`);
      setOk(`Plan "${p.nombre}" borrado`);
      recargar();
    } catch (err) { setError(mensajeError(err)); }
  };

  return (
    <div>
      <div className="flex items-center justify-between mb-3">
        <p className="text-sm text-muted">Planes de suscripción que pueden contratar las clínicas.</p>
        {!form && (
          <button onClick={() => abrir(null)} className="flex items-center gap-2 bg-primary text-white px-3 py-2 rounded-lg text-sm hover:bg-primary-dark">
            <Plus className="w-4 h-4" /> Nuevo plan
          </button>
        )}
      </div>
      {!form && <div className="mb-3"><Aviso error={error} ok={ok} /></div>}

      {form && (
        <form onSubmit={guardar} className="bg-gray-50 border rounded-xl p-4 mb-4 grid grid-cols-1 md:grid-cols-2 gap-3">
          <Campo label="Nombre *"><input className={claseInput} value={form.nombre} onChange={(e) => setForm({ ...form, nombre: e.target.value })} required /></Campo>
          <Campo label="Precio mensual (MXN)"><input className={claseInput} type="number" min="0" step="0.01" value={form.precioMensual} onChange={(e) => setForm({ ...form, precioMensual: e.target.value })} /></Campo>
          <Campo label="Máximo de médicos"><input className={claseInput} type="number" min="0" value={form.maxMedicos} onChange={(e) => setForm({ ...form, maxMedicos: e.target.value })} /></Campo>
          <Campo label="Módulos (separados por coma)"><input className={claseInput} value={form.modulos} onChange={(e) => setForm({ ...form, modulos: e.target.value })} /></Campo>
          <Aviso error={error} />
          <BotonesForm onCancelar={() => setForm(null)} guardando={guardando} texto={form.id ? 'Guardar cambios' : 'Crear plan'} />
        </form>
      )}

      <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
        {planes.map((p) => (
          <div key={p.id} className="border rounded-lg p-4 flex flex-col">
            <div className="flex items-start justify-between">
              <div className="font-bold">{p.nombre}</div>
              <div className="flex gap-1">
                <button title="Editar" aria-label={`Editar plan ${p.nombre}`} onClick={() => abrir(p)} className="p-1.5 rounded hover:bg-gray-100"><Pencil className="w-4 h-4" /></button>
                <button title="Borrar" aria-label={`Borrar plan ${p.nombre}`} onClick={() => borrar(p)} className="p-1.5 rounded hover:bg-gray-100 text-danger"><Trash2 className="w-4 h-4" /></button>
              </div>
            </div>
            <div className="text-sm text-muted">Hasta {p.maxMedicos} médicos</div>
            <div className="text-xs mt-1">{p.modulos}</div>
            <div className="text-lg font-bold text-primary mt-auto pt-2">${Number(p.precioMensual ?? 0).toLocaleString('es-MX')} MXN/mes</div>
          </div>
        ))}
      </div>
    </div>
  );
}
