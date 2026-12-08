// Piezas de formulario compartidas para que todas las pantallas se vean y se comporten igual.

export function Campo({ label, children, ancho }) {
  return (
    <label className={`block ${ancho ? 'md:col-span-2' : ''}`}>
      <span className="block text-xs font-medium mb-1">{label}</span>
      {children}
    </label>
  );
}

export const claseInput = 'w-full border rounded px-2 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-primary/40';

export function Aviso({ error, ok }) {
  if (error) return <div role="alert" className="md:col-span-2 bg-red-50 border border-red-200 text-danger text-sm rounded-lg px-3 py-2">{error}</div>;
  if (ok) return <div role="status" className="md:col-span-2 bg-green-50 border border-green-200 text-green-800 text-sm rounded-lg px-3 py-2">{ok}</div>;
  return null;
}

export function BotonesForm({ onCancelar, guardando, texto = 'Guardar' }) {
  return (
    <div className="md:col-span-2 flex justify-end gap-2">
      <button type="button" onClick={onCancelar} className="px-4 py-2 text-sm rounded-lg hover:bg-gray-100">Cancelar</button>
      <button disabled={guardando} className="bg-primary text-white px-4 py-2 rounded-lg text-sm hover:bg-primary-dark disabled:opacity-60">
        {guardando ? 'Guardando...' : texto}
      </button>
    </div>
  );
}

export function Estado({ valor }) {
  const activo = valor === 'ACTIVO' || valor === true;
  return (
    <span className={`inline-block px-2 py-0.5 rounded-full text-xs font-medium ${activo ? 'bg-green-100 text-green-800' : 'bg-gray-200 text-gray-700'}`}>
      {typeof valor === 'boolean' ? (valor ? 'Activo' : 'Inactivo') : valor === 'ACTIVO' ? 'Activa' : 'Suspendida'}
    </span>
  );
}
