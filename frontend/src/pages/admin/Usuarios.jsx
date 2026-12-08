import { useEffect, useState } from 'react';
import api from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import { mensajeError } from '../../services/errores';
import { Campo, claseInput, Aviso, BotonesForm, Estado } from '../../components/ui';
import { Plus, Pencil, UserX, UserCheck } from 'lucide-react';

const ROLES = {
  SUPER_ADMIN: 'Superadministrador', ADMIN_CLINICA: 'Administrador de clínica', MEDICO: 'Médico',
  ENFERMERIA: 'Enfermería', RECEPCION: 'Recepción', AUDITOR: 'Auditor', PACIENTE: 'Paciente',
};

export default function Usuarios({ clinicas }) {
  const { user } = useAuth();
  const esSuper = user?.rol === 'SUPER_ADMIN';
  const [usuarios, setUsuarios] = useState([]);
  const [filtro, setFiltro] = useState('');
  const [form, setForm] = useState(null);
  const [error, setError] = useState('');
  const [ok, setOk] = useState('');
  const [guardando, setGuardando] = useState(false);

  const cargar = () => api.get('/users').then((r) => setUsuarios(r.data)).catch((err) => setError(mensajeError(err)));
  useEffect(() => { cargar(); }, []);

  const nombreClinica = (id) => clinicas.find((c) => c.id === id)?.nombre || '—';
  const roles = Object.entries(ROLES).filter(([r]) => esSuper || r !== 'SUPER_ADMIN');
  const visibles = usuarios
    .filter((u) => !filtro || u.tenantId === filtro)
    .sort((a, b) => a.nombre.localeCompare(b.nombre));

  const abrir = (u) => {
    setError(''); setOk('');
    setForm(u
      ? { id: u.id, nombre: u.nombre, correo: u.correo, rol: u.rol, cedula: u.cedula || '', password: '' }
      : { nombre: '', correo: '', rol: 'MEDICO', cedula: '', password: '', tenantId: filtro || user?.tenantId });
  };

  const guardar = async (e) => {
    e.preventDefault();
    setGuardando(true); setError('');
    try {
      if (form.id) {
        const cambios = { nombre: form.nombre, rol: form.rol, cedula: form.cedula };
        if (form.password) cambios.password = form.password;
        await api.put(`/users/${form.id}`, cambios);
        setOk(form.password ? 'Usuario actualizado y contraseña cambiada' : 'Usuario actualizado');
      } else {
        const { id: _id, ...datos } = form;
        await api.post('/users', esSuper ? datos : { ...datos, tenantId: undefined });
        setOk('Usuario creado');
      }
      setForm(null);
      cargar();
    } catch (err) { setError(mensajeError(err)); } finally { setGuardando(false); }
  };

  const cambiarActivo = async (u) => {
    if (u.activo && !window.confirm(`¿Desactivar a ${u.nombre}? Ya no podrá iniciar sesión.`)) return;
    setError(''); setOk('');
    try {
      if (u.activo) await api.delete(`/users/${u.id}`); else await api.put(`/users/${u.id}`, { activo: true });
      setOk(u.activo ? `${u.nombre} desactivado` : `${u.nombre} reactivado`);
      cargar();
    } catch (err) { setError(mensajeError(err)); }
  };

  return (
    <div>
      <div className="flex flex-wrap items-center justify-between gap-2 mb-3">
        {esSuper ? (
          <select aria-label="Filtrar por clínica" className="border rounded-lg px-3 py-2 text-sm" value={filtro} onChange={(e) => setFiltro(e.target.value)}>
            <option value="">Todas las clínicas</option>
            {clinicas.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>
        ) : <p className="text-sm text-muted">Personal y pacientes con acceso a tu clínica.</p>}
        {!form && (
          <button onClick={() => abrir(null)} className="flex items-center gap-2 bg-primary text-white px-3 py-2 rounded-lg text-sm hover:bg-primary-dark">
            <Plus className="w-4 h-4" /> Nuevo usuario
          </button>
        )}
      </div>
      {!form && <div className="mb-3"><Aviso error={error} ok={ok} /></div>}

      {form && (
        <form onSubmit={guardar} className="bg-gray-50 border rounded-xl p-4 mb-4 grid grid-cols-1 md:grid-cols-2 gap-3">
          <Campo label="Nombre completo *"><input className={claseInput} value={form.nombre} onChange={(e) => setForm({ ...form, nombre: e.target.value })} required /></Campo>
          <Campo label="Correo *">
            <input className={claseInput} type="email" value={form.correo} disabled={!!form.id} onChange={(e) => setForm({ ...form, correo: e.target.value })} required />
          </Campo>
          <Campo label="Rol *">
            <select className={claseInput} value={form.rol} onChange={(e) => setForm({ ...form, rol: e.target.value })}>
              {roles.map(([valor, texto]) => <option key={valor} value={valor}>{texto}</option>)}
            </select>
          </Campo>
          {esSuper && !form.id ? (
            <Campo label="Clínica *">
              <select className={claseInput} value={form.tenantId} onChange={(e) => setForm({ ...form, tenantId: e.target.value })}>
                {clinicas.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
              </select>
            </Campo>
          ) : (
            <Campo label="Cédula profesional"><input className={claseInput} value={form.cedula} onChange={(e) => setForm({ ...form, cedula: e.target.value })} /></Campo>
          )}
          {esSuper && !form.id && (
            <Campo label="Cédula profesional"><input className={claseInput} value={form.cedula} onChange={(e) => setForm({ ...form, cedula: e.target.value })} /></Campo>
          )}
          <Campo label={form.id ? 'Nueva contraseña (déjala vacía para no cambiarla)' : 'Contraseña * (mínimo 8 caracteres)'}>
            <input className={claseInput} type="password" autoComplete="new-password" minLength={8} value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })} required={!form.id} />
          </Campo>
          {form.rol === 'PACIENTE' && (
            <p className="md:col-span-2 text-xs text-muted">El paciente verá el expediente cuya ficha tenga este mismo correo.</p>
          )}
          <Aviso error={error} />
          <BotonesForm onCancelar={() => setForm(null)} guardando={guardando} texto={form.id ? 'Guardar cambios' : 'Crear usuario'} />
        </form>
      )}

      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-3 py-2 text-left">Nombre</th><th className="px-3 py-2 text-left">Correo</th><th className="px-3 py-2 text-left">Rol</th>
              {esSuper && <th className="px-3 py-2 text-left">Clínica</th>}
              <th className="px-3 py-2 text-left">Estado</th><th className="px-3 py-2 text-right">Acciones</th>
            </tr>
          </thead>
          <tbody>
            {visibles.map((u) => (
              <tr key={u.id} className="border-t">
                <td className="px-3 py-2 font-medium">{u.nombre}</td>
                <td className="px-3 py-2 text-muted">{u.correo}</td>
                <td className="px-3 py-2">{ROLES[u.rol] || u.rol}</td>
                {esSuper && <td className="px-3 py-2 text-xs">{nombreClinica(u.tenantId)}</td>}
                <td className="px-3 py-2"><Estado valor={u.activo} /></td>
                <td className="px-3 py-2">
                  <div className="flex justify-end gap-1">
                    <button title="Editar" aria-label={`Editar ${u.nombre}`} onClick={() => abrir(u)} className="p-1.5 rounded hover:bg-gray-100"><Pencil className="w-4 h-4" /></button>
                    {u.id !== user?.id && (
                      <button title={u.activo ? 'Desactivar' : 'Reactivar'} aria-label={`${u.activo ? 'Desactivar' : 'Reactivar'} ${u.nombre}`}
                        onClick={() => cambiarActivo(u)} className={`p-1.5 rounded hover:bg-gray-100 ${u.activo ? 'text-danger' : 'text-green-700'}`}>
                        {u.activo ? <UserX className="w-4 h-4" /> : <UserCheck className="w-4 h-4" />}
                      </button>
                    )}
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
        {visibles.length === 0 && <div className="p-4 text-muted text-sm">Sin usuarios.</div>}
      </div>
    </div>
  );
}
