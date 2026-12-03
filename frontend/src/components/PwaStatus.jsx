import { useEffect, useState } from 'react';
import { WifiOff, Download } from 'lucide-react';

// Banner de modo offline + botón para instalar la PWA.
export default function PwaStatus() {
  const [online, setOnline] = useState(navigator.onLine);
  const [installEvt, setInstallEvt] = useState(null);

  useEffect(() => {
    const on = () => setOnline(true);
    const off = () => setOnline(false);
    const beforeInstall = (e) => { e.preventDefault(); setInstallEvt(e); };
    const installed = () => setInstallEvt(null);
    window.addEventListener('online', on);
    window.addEventListener('offline', off);
    window.addEventListener('beforeinstallprompt', beforeInstall);
    window.addEventListener('appinstalled', installed);
    return () => {
      window.removeEventListener('online', on);
      window.removeEventListener('offline', off);
      window.removeEventListener('beforeinstallprompt', beforeInstall);
      window.removeEventListener('appinstalled', installed);
    };
  }, []);

  const install = async () => {
    installEvt.prompt();
    await installEvt.userChoice;
    setInstallEvt(null);
  };

  return (
    <>
      {!online && (
        <div role="status" aria-live="polite"
          className="fixed top-0 inset-x-0 z-50 bg-amber-500 text-white text-sm font-medium py-2 px-4 flex items-center justify-center gap-2 shadow">
          <WifiOff className="w-4 h-4" /> Sin conexión: estás fuera de línea. Algunas funciones no estarán disponibles.
        </div>
      )}
      {installEvt && (
        <button onClick={install}
          className="fixed bottom-4 right-4 z-50 bg-primary text-white rounded-full shadow-lg px-4 py-3 text-sm font-medium flex items-center gap-2 hover:bg-primary-dark">
          <Download className="w-4 h-4" /> Instalar app
        </button>
      )}
    </>
  );
}
