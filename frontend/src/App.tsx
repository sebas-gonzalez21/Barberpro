import { Navigate, Route, Routes } from 'react-router-dom'
import { useAuth } from './context/AuthContext'
import ProtectedRoute from './routes/ProtectedRoute'
import Layout from './components/Layout'
import Login from './pages/Login'
import Dashboard from './pages/Dashboard'
import Clientes from './pages/Clientes'
import Servicios from './pages/Servicios'
import Barberos from './pages/Barberos'
import Citas from './pages/Citas'
import Pagos from './pages/Pagos'
import Historial from './pages/Historial'
import Reportes from './pages/Reportes'
import Perfil from './pages/Perfil'
import Disponibilidad from './pages/Disponibilidad'

export default function App() {
  const { usuario } = useAuth()

  return (
    <Routes>
      <Route
        path="/login"
        element={
          usuario ? <Navigate to="/" replace /> : <Login />
        }
      />

      <Route
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route path="/" element={<Dashboard />} />
        <Route path="/citas" element={<Citas />} />
        <Route path="/servicios" element={<Servicios />} />
        <Route
          path="/clientes"
          element={
            <ProtectedRoute roles={['ADMINISTRADOR', 'BARBERO']}>
              <Clientes />
            </ProtectedRoute>
          }
        />
        <Route
          path="/pagos"
          element={
            <ProtectedRoute roles={['ADMINISTRADOR', 'BARBERO']}>
              <Pagos />
            </ProtectedRoute>
          }
        />
        <Route
          path="/barberos"
          element={
            <ProtectedRoute roles={['ADMINISTRADOR']}>
              <Barberos />
            </ProtectedRoute>
          }
        />
        <Route
          path="/disponibilidad"
          element={
            <ProtectedRoute roles={['ADMINISTRADOR']}>
              <Disponibilidad />
            </ProtectedRoute>
          }
        />
        <Route path="/historial" element={<Historial />} />
        <Route path="/perfil" element={<Perfil />} />
        <Route
          path="/reportes"
          element={
            <ProtectedRoute roles={['ADMINISTRADOR']}>
              <Reportes />
            </ProtectedRoute>
          }
        />
      </Route>

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
