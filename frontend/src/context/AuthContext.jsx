import { createContext, useContext, useState, useEffect } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token');
    if (token) {
      api.get('/auth/me').then((r) => setUser(r.data)).catch(() => localStorage.removeItem('token')).finally(() => setLoading(false));
    } else {
      setLoading(false);
    }
  }, []);

  const login = async (email, password, tenantId) => {
    const r = await api.post('/auth/login', { email, password, tenantId });
    localStorage.setItem('token', r.data.token);
    setUser({ id: r.data.userId, nombre: r.data.nombre, rol: r.data.rol, tenantId: r.data.tenantId });
    return r.data;
  };

  const registerTenant = async (payload) => {
    const r = await api.post('/auth/register-tenant', payload);
    localStorage.setItem('token', r.data.token);
    setUser({ id: r.data.userId, rol: r.data.rol, tenantId: r.data.tenantId });
    return r.data;
  };

  const logout = () => { localStorage.removeItem('token'); setUser(null); };

  return <AuthContext.Provider value={{ user, loading, login, registerTenant, logout }}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
