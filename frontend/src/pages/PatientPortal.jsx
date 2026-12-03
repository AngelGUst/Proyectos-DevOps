import { useState } from 'react';
import api from '../services/api';

export default function PatientPortal() {
  const [pacienteId, setPacienteId] = useState('');
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const p = await api.get(`/patients/${pacienteId}`);
      const exp = await api.get(`/clinical/expediente/${pacienteId}`);
      let notas = [];
      if (exp.data?.id) {
        const n = await api.get(`/clinical/expedientes/${exp.data.id}/notas`);
        notas = n.data;
      }
      setData({ patient: p.data, notas });
    } catch (e) {
      setError('No se pudo cargar el expediente');
    }
  };

  return (
    <div className="min-h-screen bg-gray-50 p-6">
      <div className="max-w-3xl mx-auto">
        <h1 className="text-2xl font-bold text-primary-dark mb-2">Portal del Paciente</h1>
        <p className="text-muted text-sm mb-6">Consulta tu expediente, pasaportes y consentimientos.</p>
        <div className="bg-white rounded-xl shadow p-5 mb-6 flex gap-2">
          <input className="flex-1 border rounded px-3 py-2" placeholder="ID de paciente (UUID)" value={pacienteId} onChange={(e) => setPacienteId(e.target.value)} />
          <button onClick={load} className="bg-primary text-white px-4 rounded-lg">Consultar</button>
        </div>
        {error && <div className="text-danger mb-4">{error}</div>}
        {data && (
          <div className="bg-white rounded-xl shadow p-6">
            <h2 className="text-xl font-bold">{data.patient.nombre} {data.patient.apellidoPaterno}</h2>
            <div className="text-sm text-muted mb-4">CURP: {data.patient.curp}</div>
            <h3 className="font-semibold mt-4 mb-2">Notas clínicas</h3>
            {data.notas.map((n) => (
              <div key={n.id} className="border rounded p-3 mb-2 text-sm">
                <div className="text-xs text-muted">{new Date(n.creadoEn).toLocaleString()}</div>
                <div>{n.motivoConsulta}</div>
                {n.diagnostico && <div className="text-muted">{n.diagnostico}</div>}
              </div>
            ))}
            {data.notas.length === 0 && <div className="text-muted text-sm">Sin notas</div>}
          </div>
        )}
      </div>
    </div>
  );
}
