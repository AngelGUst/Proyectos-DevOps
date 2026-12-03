import { useEffect, useState } from 'react';
import api from '../services/api';

export default function Audit() {
  const [logs, setLogs] = useState([]);
  useEffect(() => { api.get('/audit').then((r) => setLogs(r.data)).catch(() => {}); }, []);

  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Bitácora de auditoría</h1>
      <div className="bg-white rounded-xl shadow overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-gray-50">
            <tr>
              <th className="px-4 py-3">Fecha</th>
              <th className="px-4 py-3">Acción</th>
              <th className="px-4 py-3">Recurso</th>
              <th className="px-4 py-3">Recurso ID</th>
              <th className="px-4 py-3">IP</th>
              <th className="px-4 py-3">Detalle</th>
            </tr>
          </thead>
          <tbody>
            {logs.map((l) => (
              <tr key={l.id} className="border-t">
                <td className="px-4 py-2 text-xs">{new Date(l.timestamp).toLocaleString()}</td>
                <td className="px-4 py-2 font-medium">{l.accion}</td>
                <td className="px-4 py-2">{l.recurso}</td>
                <td className="px-4 py-2 text-xs text-muted">{l.recursoId}</td>
                <td className="px-4 py-2 text-xs">{l.ip}</td>
                <td className="px-4 py-2 text-xs">{l.detalle}</td>
              </tr>
            ))}
            {logs.length === 0 && <tr><td colSpan={6} className="px-4 py-8 text-center text-muted">Sin registros</td></tr>}
          </tbody>
        </table>
      </div>
    </div>
  );
}
