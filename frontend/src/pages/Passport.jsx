import { useState } from 'react';
import api from '../services/api';
import { CheckCircle, XCircle } from 'lucide-react';
import { mensajeError } from '../services/errores';

export default function Passport() {
  const [code, setCode] = useState('');
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');

  const consume = async (e) => {
    e.preventDefault();
    setError(''); setResult(null);
    try {
      const r = await api.post('/passport/consume', { codigo: code });
      setResult(r.data);
    } catch (err) {
      setError(mensajeError(err, 'No se pudo usar el código'));
    }
  };

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Pasaporte clínico portátil</h1>

      <div className="bg-white rounded-xl shadow p-6 mb-6">
        <h2 className="font-semibold mb-4">Consumir código de pasaporte (clínica receptora)</h2>
        <form onSubmit={consume} className="flex flex-wrap items-end gap-3">
          <label className="block">
            <span className="block text-xs font-medium mb-1">Código de 8 dígitos que te dio el paciente</span>
            <input className="w-48 border rounded px-3 py-2 text-lg font-mono tracking-widest" inputMode="numeric" maxLength={8} placeholder="00000000"
              value={code} onChange={(e) => setCode(e.target.value.replace(/\D/g, ''))} required pattern="\d{8}" />
          </label>
          <button className="bg-primary text-white px-4 py-2 rounded-lg text-sm h-11">Recibir expediente</button>
        </form>
        {error && <div className="text-danger text-sm mt-3">{error}</div>}
        {result && (
          <div className="mt-4 p-4 bg-blue-50 border border-blue-200 rounded-lg">
            <div className="font-medium">Pasaporte consumido</div>
            <div className="text-sm mt-1">ID: {result.pasaporteId}</div>
            <div className="text-sm">Paciente copia ID: {result.pacienteCopiaId}</div>
            <div className="text-sm">Estado: {result.estado}</div>
            <div className="flex gap-2 mt-3">
              <button onClick={async () => { await api.post(`/passport/${result.pasaporteId}/confirmar`); alert('Confirmado'); }}
                className="flex items-center gap-1 bg-green-600 text-white px-3 py-1.5 rounded text-sm">
                <CheckCircle className="w-4 h-4" /> Confirmar (paciente)
              </button>
              <button onClick={async () => { await api.post(`/passport/${result.pasaporteId}/rechazar`); alert('Rechazado'); }}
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
