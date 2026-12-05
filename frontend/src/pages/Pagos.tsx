import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import { useAuth } from '../context/AuthContext'
import Mensaje from '../components/Mensaje'
import type { PagoResponse, CitaResponse, PaginaResponse } from '../types'

const VACIO = { citaId: '', metodoPago: 'EFECTIVO', monto: '' }

const formatoMoneda = (valor: number) =>
  Number(valor).toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })

export default function Pagos() {
  const { usuario } = useAuth()
  const esAdmin = usuario?.rol === 'ADMINISTRADOR'

  const [pagina, setPagina] = useState<PaginaResponse<PagoResponse> | null>(null)
  const [citas, setCitas] = useState<CitaResponse[]>([])
  const [form, setForm] = useState<typeof VACIO>({ ...VACIO })
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')

  const pagos = pagina?.contenido ?? []

  async function cargar(page = 0) {
    try {
      const [resPagos, resCitas] = await Promise.all([
        client.get<{ data: PaginaResponse<PagoResponse> }>('/pagos', { params: { page, size: 10 } }),
        client.get<{ data: CitaResponse[] }>('/citas'),
      ])
      setPagina(resPagos.data.data)
      setCitas(resCitas.data.data.filter((cita) => cita.estado === 'COMPLETADA'))
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  useEffect(() => {
    cargar()
  }, [])

  async function registrar(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setExito('')
    const payload: Record<string, unknown> = {
      citaId: Number(form.citaId),
      metodoPago: form.metodoPago,
    }
    if (form.monto) {
      payload.monto = Number(form.monto)
    }
    try {
      await client.post('/pagos', payload)
      setExito('Pago registrado.')
      setForm({ ...VACIO })
      cargar()
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  async function anular(id: number) {
    if (!confirm('¿Anular este pago?')) return
    try {
      await client.patch(`/pagos/${id}/anular`)
      cargar()
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-marca-900 mb-4">Pagos</h1>

      <Mensaje tipo="error">{error}</Mensaje>
      <Mensaje tipo="exito">{exito}</Mensaje>

      <form onSubmit={registrar} className="bg-white rounded-xl shadow-sm p-5 mb-5 grid gap-4 sm:grid-cols-4">
        <h2 className="sm:col-span-4 font-semibold text-marca-900">
          Registrar pago de una cita completada
        </h2>
        <div className="sm:col-span-2">
          <label className="block text-sm font-medium text-slate-700 mb-1">Cita completada</label>
          <select
            value={form.citaId}
            onChange={(e) => setForm({ ...form, citaId: e.target.value })}
            required
            className="w-full rounded-lg border border-slate-300 px-3 py-2"
          >
            <option value="">Seleccione una cita</option>
            {citas.map((cita) => (
              <option key={cita.id} value={cita.id}>
                {cita.fecha} {cita.hora?.slice(0, 5)} - {cita.clienteNombre} ({formatoMoneda(cita.total)})
              </option>
            ))}
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">Metodo</label>
          <select
            value={form.metodoPago}
            onChange={(e) => setForm({ ...form, metodoPago: e.target.value })}
            className="w-full rounded-lg border border-slate-300 px-3 py-2"
          >
            <option value="EFECTIVO">Efectivo</option>
            <option value="TARJETA">Tarjeta</option>
            <option value="TRANSFERENCIA">Transferencia</option>
          </select>
        </div>
        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">Monto (opcional)</label>
          <input
            type="number"
            min="0"
            step="0.01"
            value={form.monto}
            onChange={(e) => setForm({ ...form, monto: e.target.value })}
            placeholder="Total de la cita"
            className="w-full rounded-lg border border-slate-300 px-3 py-2"
          />
        </div>
        <div className="sm:col-span-4">
          <button type="submit" className="rounded-lg bg-acento-500 px-4 py-2 text-sm font-medium text-marca-900 hover:bg-acento-400">
            Registrar pago
          </button>
        </div>
      </form>

      <div className="bg-white rounded-xl shadow-sm overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500 text-left">
            <tr>
              <th className="px-4 py-3">Cita</th>
              <th className="px-4 py-3">Cliente</th>
              <th className="px-4 py-3">Barbero</th>
              <th className="px-4 py-3">Monto</th>
              <th className="px-4 py-3">Metodo</th>
              <th className="px-4 py-3">Estado</th>
              {esAdmin && <th className="px-4 py-3"></th>}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {pagos.map((pago) => (
              <tr key={pago.id}>
                <td className="px-4 py-3">{pago.fechaCita}</td>
                <td className="px-4 py-3">{pago.clienteNombre}</td>
                <td className="px-4 py-3">{pago.barberoNombre}</td>
                <td className="px-4 py-3">{formatoMoneda(pago.monto)}</td>
                <td className="px-4 py-3">{pago.metodoPago}</td>
                <td className="px-4 py-3">
                  <span className={`rounded-full px-2 py-0.5 text-xs ${pago.estado === 'PAGADO' ? 'bg-green-100 text-green-700' : 'bg-amber-100 text-amber-700'}`}>
                    {pago.estado}
                  </span>
                </td>
                {esAdmin && (
                  <td className="px-4 py-3 text-right">
                    {pago.estado === 'PAGADO' && (
                      <button onClick={() => anular(pago.id)} className="text-red-600 hover:underline">
                        Anular
                      </button>
                    )}
                  </td>
                )}
              </tr>
            ))}
            {pagos.length === 0 && (
              <tr>
                <td colSpan={esAdmin ? 7 : 6} className="px-4 py-6 text-center text-slate-400">
                  Sin pagos registrados.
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
              onClick={() => cargar(pagina.numeroPagina - 1)}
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
              onClick={() => cargar(pagina.numeroPagina + 1)}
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
