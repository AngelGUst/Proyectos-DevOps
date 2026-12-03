import { useEffect, useState } from 'react';
import api from '../services/api';
import { Search, CheckCircle, XCircle } from 'lucide-react';

export default function Passport() {
  const [code, setCode] = useState('');
  const [tenantDestino, setTenantDestino] = useState('');
  const [consumidoPor, setConsumidoPor] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [pasaportes, setPasaportes] = useState([]);

  const consume = async (e) => {
    e.preventDefault();
    setError(''); setResult(null);
    try {
      const r = await api.post('/passport/consume', { codigo: code, tenantDestino, consumidoPor });
      setResult(r.data);
    } catch (err) {
      setError(err.response?.data?.error || 'Error');
    }
  };

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Pasaporte clínico portátil</h1>

      <div className="bg-white rounded-xl shadow p-6 mb-6">
        <h2 className="font-semibold mb-4">Consumir código de pasaporte (clínica receptora)</h2>
        <form onSubmit={consume} className="grid grid-cols-1 md:grid-cols-3 gap-3">
          <div>
            <label className="block text-xs font-medium mb-1">Código de 8 dígitos</label>
            <input className="w-full border rounded px-2 py-1.5 text-sm font-mono" value={code} onChange={(e) => setCode(e.target.value)} required />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Tenant destino (UUID)</label>
            <input className="w-full border rounded px-2 py-1.5 text-sm" value={tenantDestino} onChange={(e) => setTenantDestino(e.target.value)} required />
          </div>
          <div>
            <label className="block text-xs font-medium mb-1">Consumido por (user UUID)</label>
            <input className="w-full border rounded px-2 py-1.5 text-sm" value={consumidoPor} onChange={(e) => setConsumidoPor(e.target.value)} required />
          </div>
          <div className="md:col-span-3 flex justify-end">
            <button className="bg-primary text-white px-4 py-2 rounded-lg text-sm">Consumir</button>
          </div>
        </form>
        {error && <div className="text-danger text-sm mt-3">{error}</div>}
        {result && (
          <div className="mt-4 p-4 bg-blue-50 border border-blue-200 rounded-lg">
            <div className="font-medium">Pasaporte consumido</div>
            <div className="text-sm mt-1">ID: {result.pasaporteId}</div>
            <div className="text-sm">Paciente copia ID: {result.pacienteCopiaId}</div>
            <div className="text-sm">Estado: {result.estado}</div>
            <div className="flex gap-2 mt-3">
              <button onClick={async () => { await api.post(`/passport/${result.pasaporteId}/confirmar`, { usuarioId: consumidoPor }); alert('Confirmado'); }}
                className="flex items-center gap-1 bg-green-600 text-white px-3 py-1.5 rounded text-sm">
                <CheckCircle className="w-4 h-4" /> Confirmar (paciente)
              </button>
              <button onClick={async () => { await api.post(`/passport/${result.pasaporteId}/rechazar`, { usuarioId: consumidoPor }); alert('Rechazado'); }}
                className="flex items-center gap-1 bg-danger text-white px-3 py-1.5 rounded text-sm">
                <XCircle className="w-4 h-4" /> Rechazar
              </button>
            </div>
          </div>
        )}
      </div>

      <div className="bg-white rounded-xl shadow p-6">
        <h2 className="font-semibold mb-3">Flujo del pasaporte</h2>
        <ol className="list-decimal list-inside text-sm text-muted space-y-1">
          <li>Clínica A genera código de 8 dígitos (desde expediente del paciente).</li>
          <li>Clínica B consume el código → recibe copia del expediente.</li>
          <li>El paciente confirma o rechaza en un plazo de 5 días.</li>
          <li>Si confirma: la copia queda activa en B; A conserva respaldo.</li>
          <li>Si rechaza o no confirma: la copia queda inaccesible para B.</li>
        </ol>
      </div>
    </div>
  );
}
