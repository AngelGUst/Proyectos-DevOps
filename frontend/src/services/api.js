import axios from 'axios';

// La clave incluye la ruta base para que test y prod no compartan el token en el mismo dominio.
export const TOKEN_KEY = `token:${import.meta.env.BASE_URL}`;

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use(
  (r) => r,
  (err) => {
    // En /auth/login el 401 es "contraseña incorrecta": se muestra en el formulario, sin recargar.
    if (err.response?.status === 401 && !err.config?.url?.startsWith('/auth/')) {
      localStorage.removeItem(TOKEN_KEY);
      window.location.href = `${import.meta.env.BASE_URL}login`;
    }
    return Promise.reject(err);
  }
);

export default api;
