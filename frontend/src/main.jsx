import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext'
import App from './App'
import PwaStatus from './components/PwaStatus'
import { registerSW } from './pwa'
import './index.css'

registerSW()

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter basename={import.meta.env.BASE_URL.replace(/\/$/, '')}>
      <AuthProvider>
        <PwaStatus />
        <App />
      </AuthProvider>
    </BrowserRouter>
  </StrictMode>,
)
