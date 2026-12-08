import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Stethoscope } from 'lucide-react';

export default function Login() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [tenantId, setTenantId] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (e) => {
    e.preventDefault();
    setError(''); setLoading(true);
    try {
      const datos = await login(email, password, tenantId || undefined);
      navigate(datos.rol === 'PACIENTE' ? '/portal' : '/');
    } catch (err) {
      setError(err.response?.data?.error || 'Error al iniciar sesión');
    } finally { setLoading(false); }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-primary-dark to-primary">
      <div className="bg-white rounded-2xl shadow-xl p-8 w-full max-w-md">
        <div className="flex items-center gap-2 mb-6">
          <Stethoscope className="w-8 h-8 text-primary" />
          <h1 className="text-2xl font-bold text-primary-dark">MediLink MX</h1>
        </div>
        <p className="text-muted mb-6">Expediente Clínico Electrónico</p>
        <form onSubmit={submit} className="space-y-4">
          <div>
            <label className="block text-sm font-medium mb-1">Correo</label>
            <input className="w-full border rounded-lg px-3 py-2" type="email" value={email} onChange={e=>setEmail(e.target.value)} required />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Contraseña</label>
            <input className="w-full border rounded-lg px-3 py-2" type="password" value={password} onChange={e=>setPassword(e.target.value)} required />
          </div>
          <div>
            <label className="block text-sm font-medium mb-1">Tenant ID (opcional)</label>
            <input className="w-full border rounded-lg px-3 py-2" value={tenantId} onChange={e=>setTenantId(e.target.value)} placeholder="UUID del tenant" />
          </div>
          {error && <div className="text-danger text-sm">{error}</div>}
          <button disabled={loading} className="w-full bg-primary text-white py-2 rounded-lg font-medium hover:bg-primary-dark transition">
            {loading ? 'Ingresando...' : 'Ingresar'}
          </button>
        </form>
        <div className="mt-4 text-sm text-center">
          <Link to="/register" className="text-primary hover:underline">Registrar nueva clínica</Link>
          {' · '}
          <Link to="/portal" className="text-primary hover:underline">Portal del paciente</Link>
        </div>
      </div>
    </div>
  );
}
