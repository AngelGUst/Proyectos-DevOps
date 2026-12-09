import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { mensajeError } from '../services/errores';
import { Stethoscope, Building2 } from 'lucide-react';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  // Si el correo está en varias clínicas, el backend devuelve la lista para elegir por nombre.
  const [clinicas, setClinicas] = useState(null);

  const entrar = async (tenantId) => {
    setError(''); setLoading(true);
    try {
      const datos = await login(email, password, tenantId);
      navigate(datos.rol === 'PACIENTE' ? '/portal' : '/');
    } catch (err) {
      if (err.response?.status === 409 && err.response.data?.clinicas) {
        setClinicas(err.response.data.clinicas);
      } else {
        setError(mensajeError(err, 'Error al iniciar sesión'));
      }
    } finally { setLoading(false); }
  };

  const submit = (e) => { e.preventDefault(); setClinicas(null); entrar(undefined); };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-dark to-primary p-4">
      <div className="bg-white rounded-2xl shadow-xl p-8 w-full max-w-md">
        <div className="flex items-center gap-2 mb-6">
          <Stethoscope className="w-8 h-8 text-primary" />
          <h1 className="text-2xl font-bold text-primary-dark">MediLink MX</h1>
        </div>
        <p className="text-muted mb-6">Expediente Clínico Electrónico</p>
        <form onSubmit={submit} className="space-y-4">
          <div>
            <label htmlFor="email" className="block text-sm font-medium mb-1">Correo</label>
            <input id="email" className="w-full border rounded-lg px-3 py-2" type="email" autoComplete="username" autoFocus
              value={email} onChange={(e) => { setEmail(e.target.value); setClinicas(null); }} required />
          </div>
          <div>
            <label htmlFor="password" className="block text-sm font-medium mb-1">Contraseña</label>
            <input id="password" className="w-full border rounded-lg px-3 py-2" type="password" autoComplete="current-password"
              value={password} onChange={(e) => setPassword(e.target.value)} required />
          </div>
          {error && <div role="alert" className="text-danger text-sm">{error}</div>}
          {!clinicas && (
            <button disabled={loading} className="w-full bg-primary text-white py-2 rounded-lg font-medium hover:bg-primary-dark transition disabled:opacity-60">
              {loading ? 'Ingresando...' : 'Ingresar'}
            </button>
          )}
        </form>

        {clinicas && (
          <div className="mt-4">
            <div className="text-sm font-medium mb-2">Tu cuenta está en varias clínicas. ¿A cuál quieres entrar?</div>
            <div className="space-y-2">
              {clinicas.map((c) => (
                <button key={c.id} disabled={loading} onClick={() => entrar(c.id)}
                  className="w-full flex items-center gap-2 border rounded-lg px-3 py-2 text-left hover:border-primary hover:bg-primary/5 disabled:opacity-60">
                  <Building2 className="w-4 h-4 text-primary" /> {c.nombre}
                </button>
              ))}
            </div>
          </div>
        )}

        <div className="mt-4 text-sm text-center">
          <Link to="/register" className="text-primary hover:underline">Registrar nueva clínica</Link>
        </div>

        <p className="mt-6 text-xs text-center text-muted">Versión 1.2.2 del sistema</p>
      </div>
    </div>
  );
}
