import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import { useAuth } from '../context/AuthContext'
import Mensaje from '../components/Mensaje'
import type { CitaResponse, PaginaResponse } from '../types'

const formatoMoneda = (valor: number) =>
  Number(valor).toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })

export default function Historial() {
  const { usuario } = useAuth()
  const [pagina, setPagina] = useState<PaginaResponse<CitaResponse> | null>(null)
  const [error, setError] = useState('')

  const esAdmin = usuario?.rol === 'ADMINISTRADOR'

  const citas = pagina?.contenido ?? []

  useEffect(() => {
    client
      .get<{ data: PaginaResponse<CitaResponse> }>('/historial', { params: { page: 0, size: 20 } })
      .then((respuesta) => setPagina(respuesta.data.data))
      .catch((err) => setError(mensajeDeError(err)))
  }, [])

  return (
    <div>
      <h1 className="text-2xl font-bold text-marca-900 mb-1">Historial de servicios</h1>
      <p className="text-slate-500 mb-4">
        {esAdmin ? 'Todas las citas completadas' : 'Tus citas completadas'}
      </p>

      <Mensaje tipo="error">{error}</Mensaje>

      <div className="bg-white rounded-xl shadow-sm overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500 text-left">
            <tr>
              <th className="px-4 py-3">Fecha</th>
              <th className="px-4 py-3">Horario</th>
              <th className="px-4 py-3">Cliente</th>
              <th className="px-4 py-3">Barbero</th>
              <th className="px-4 py-3">Servicios</th>
              <th className="px-4 py-3">Total</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {citas.map((cita) => (
              <tr key={cita.id}>
                <td className="px-4 py-3">{cita.fecha}</td>
                <td className="px-4 py-3">
                  {cita.hora?.slice(0, 5)} - {cita.horaFin?.slice(0, 5)}
                </td>
                <td className="px-4 py-3 font-medium text-marca-900">
                  {cita.clienteNombre}
                </td>
                <td className="px-4 py-3">{cita.barberoNombre}</td>
                <td className="px-4 py-3">
                  {cita.servicios.map((s) => s.nombre).join(', ') || '-'}
                </td>
                <td className="px-4 py-3">{formatoMoneda(cita.total)}</td>
              </tr>
            ))}
            {citas.length === 0 && (
              <tr>
                <td colSpan={6} className="px-4 py-6 text-center text-slate-400">
                  Sin servicios en el historial.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>

      {pagina && (
        <div className="flex gap-2 mt-4">
          {pagina.numeroPagina > 0 && (
            <button
              onClick={() => {
                client
                  .get<{ data: PaginaResponse<CitaResponse> }>('/historial', {
                    params: { page: pagina.numeroPagina - 1, size: 20 },
                  })
                  .then((respuesta) => setPagina(respuesta.data.data))
                  .catch((err) => setError(mensajeDeError(err)))
              }}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              Anterior
            </button>
          )}
          <span className="px-3 py-2 text-sm text-slate-600">
            Pagina {pagina.numeroPagina + 1} de {pagina.totalPaginas}
          </span>
          {pagina.hayUltima === false && (
            <button
              onClick={() => {
                client
                  .get<{ data: PaginaResponse<CitaResponse> }>('/historial', {
                    params: { page: pagina.numeroPagina + 1, size: 20 },
                  })
                  .then((respuesta) => setPagina(respuesta.data.data))
                  .catch((err) => setError(mensajeDeError(err)))
              }}
              className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
            >
              Siguiente
            </button>
          )}
        </div>
      )}
    </div>
  )
}
