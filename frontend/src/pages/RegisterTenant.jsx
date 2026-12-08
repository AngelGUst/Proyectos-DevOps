import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { mensajeError } from '../services/errores';
import { useAuth } from '../context/AuthContext';

export default function RegisterTenant() {
  const { registerTenant } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ nombreClinica: '', rfc: '', adminNombre: '', email: '', password: '' });
  const [error, setError] = useState('');
  const set = (k, v) => setForm((f) => ({ ...f, [k]: v }));

  const submit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await registerTenant(form);
      navigate('/');
    } catch (err) {
      setError(mensajeError(err, 'Error al registrar'));
    }
  };

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-50">
      <div className="bg-white rounded-2xl shadow-xl p-8 w-full max-w-lg">
        <h1 className="text-2xl font-bold text-primary-dark mb-6">Alta de clínica</h1>
        <form onSubmit={submit} className="space-y-4">
          {[
            ['nombreClinica', 'Nombre de la clínica', 'text'],
            ['rfc', 'RFC', 'text'],
            ['adminNombre', 'Nombre del administrador', 'text'],
            ['email', 'Correo', 'email'],
            ['password', 'Contraseña', 'password'],
          ].map(([k, label, type]) => (
            <div key={k}>
              <label className="block text-sm font-medium mb-1">{label}</label>
              <input className="w-full border rounded-lg px-3 py-2" type={type} value={form[k]} onChange={(e) => set(k, e.target.value)} required />
            </div>
          ))}
          {error && <div className="text-danger text-sm">{error}</div>}
          <button className="w-full bg-primary text-white py-2 rounded-lg font-medium hover:bg-primary-dark transition">Registrar</button>
        </form>
      </div>
    </div>
  );
}
