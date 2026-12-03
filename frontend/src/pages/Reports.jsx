import { useEffect, useState } from 'react';
import api from '../services/api';

export default function Reports() {
  const [data, setData] = useState({});
  useEffect(() => { api.get('/reports/operativo').then((r) => setData(r.data)).catch(() => {}); }, []);
  return (
    <div>
      <h1 className="text-2xl font-bold mb-6">Reportes operativos</h1>
      <div className="bg-white rounded-xl shadow p-6">
        <pre className="text-sm">{JSON.stringify(data, null, 2)}</pre>
      </div>
    </div>
  );
}
