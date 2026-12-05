import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import { useAuth } from '../context/AuthContext'
import Mensaje from '../components/Mensaje'
import type { CitaResponse, PaginaResponse, BarberoResponse, ServicioResponse, ClienteResponse } from '../types'

type FormCitas = {
  clienteModo: 'existente' | 'nuevo'
  clienteId: string
  nuevoCliente: { nombreCompleto: string; telefono: string; correo: string }
  barberoId: string
  fecha: string
  hora: string
  serviciosIds: number[]
  observaciones: string
}

const FORM_VACIO: FormCitas = {
  clienteModo: 'existente',
  clienteId: '',
  nuevoCliente: { nombreCompleto: '', telefono: '', correo: '' },
  barberoId: '',
  fecha: '',
  hora: '',
  serviciosIds: [],
  observaciones: '',
}

const formatoMoneda = (valor: number) =>
  Number(valor).toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })

function accionesDisponibles(estado: string, rol: string): string[] {
  if (rol === 'CLIENTE') {
    return estado === 'PENDIENTE' || estado === 'CONFIRMADA' ? ['CANCELADA'] : []
  }
  const mapa: Record<string, string[]> = {
    PENDIENTE: ['CONFIRMADA', 'CANCELADA'],
    CONFIRMADA: ['COMPLETADA', 'CANCELADA'],
    COMPLETADA: [],
    CANCELADA: [],
  }
  return mapa[estado] || []
}

export default function Citas() {
  const { usuario } = useAuth()
  const esCliente = usuario?.rol === 'CLIENTE'
  const esBarbero = usuario?.rol === 'BARBERO'

  const [pagina, setPagina] = useState<PaginaResponse<CitaResponse> | null>(null)
  const [barberos, setBarberos] = useState<BarberoResponse[]>([])
  const [servicios, setServicios] = useState<ServicioResponse[]>([])
  const [clientes, setClientes] = useState<ClienteResponse[]>([])
  const [form, setForm] = useState<FormCitas>({ ...FORM_VACIO })
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')
  const [cargando, setCargando] = useState(false)

  const citas = pagina?.contenido ?? []

  async function cargar(page = 0) {
    try {
      const [resCitas, resBarberos, resServicios] = await Promise.all([
        client.get<{ data: PaginaResponse<CitaResponse> }>('/citas', { params: { page, size: 10 } }),
        client.get<{ data: BarberoResponse[] }>('/barberos'),
        client.get<{ data: ServicioResponse[] }>('/servicios'),
      ])
      setPagina(resCitas.data.data)
      setBarberos(resBarberos.data.data)
      setServicios(resServicios.data.data)

      if (!esCliente) {
        const { data } = await client.get<{ data: ClienteResponse[] }>('/clientes')
        setClientes(data.data)
      }
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  useEffect(() => {
    cargar()
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  function alternarServicio(id: number) {
    setForm((actual) => ({
      ...actual,
      serviciosIds: actual.serviciosIds.includes(id)
        ? actual.serviciosIds.filter((x) => x !== id)
        : [...actual.serviciosIds, id],
    }))
  }

  async function crear(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setExito('')
    setCargando(true)

    const payload: Record<string, unknown> = {
      fecha: form.fecha,
      hora: form.hora,
      serviciosIds: form.serviciosIds,
      observaciones: form.observaciones || null,
    }
    if (!esBarbero) {
      payload.barberoId = Number(form.barberoId)
    }
    if (!esCliente) {
      if (form.clienteModo === 'existente') {
        payload.clienteId = Number(form.clienteId)
      } else {
        payload.nuevoCliente = form.nuevoCliente
      }
    }

    try {
      await client.post('/citas', payload)
      setExito('Cita creada correctamente.')
      setForm({ ...FORM_VACIO })
      cargar()
    } catch (err) {
      setError(mensajeDeError(err))
    } finally {
      setCargando(false)
    }
  }

  async function cambiarEstado(id: number, estado: string) {
    setError('')
    setExito('')
    try {
      await client.patch(`/citas/${id}/estado`, { estado })
      cargar()
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-marca-900 mb-4">Citas</h1>

      <Mensaje tipo="error">{error}</Mensaje>
      <Mensaje tipo="exito">{exito}</Mensaje>

      <form onSubmit={crear} className="bg-white rounded-xl shadow-sm p-5 mb-5 grid gap-4 sm:grid-cols-2">
        <h2 className="sm:col-span-2 font-semibold text-marca-900">Nueva cita</h2>

        {!esCliente && (
          <div className="sm:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Cliente</label>
            <div className="flex gap-4 mb-2 text-sm">
              <label className="flex items-center gap-2">
                <input
                  type="radio"
                  checked={form.clienteModo === 'existente'}
                  onChange={() =>
                    setForm({ ...form, clienteModo: 'existente' })
                  }
                />
                Existente
              </label>
              <label className="flex items-center gap-2">
                <input
                  type="radio"
                  checked={form.clienteModo === 'nuevo'}
                  onChange={() => setForm({ ...form, clienteModo: 'nuevo' })}
                />
                Nuevo
              </label>
            </div>
            {form.clienteModo === 'existente' ? (
              <select
                value={form.clienteId}
                onChange={(e) => setForm({ ...form, clienteId: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              >
                <option value="">Seleccione un cliente</option>
                {clientes.map((c) => (
                  <option key={c.id} value={c.id}>
                    {c.nombreCompleto} {c.telefono ? `(${c.telefono})` : ''}
                  </option>
                ))}
              </select>
            ) : (
              <div className="grid gap-3 sm:grid-cols-3">
                <input
                  placeholder="Nombre completo"
                  value={form.nuevoCliente.nombreCompleto}
                  onChange={(e) =>
                    setForm({
                      ...form,
                      nuevoCliente: { ...form.nuevoCliente, nombreCompleto: e.target.value },
                    })
                  }
                  required
                  className="rounded-lg border border-slate-300 px-3 py-2"
                />
                <input
                  placeholder="Telefono"
                  value={form.nuevoCliente.telefono}
                  onChange={(e) =>
                    setForm({
                      ...form,
                      nuevoCliente: { ...form.nuevoCliente, telefono: e.target.value },
                    })
                  }
                  className="rounded-lg border border-slate-300 px-3 py-2"
                />
                <input
                  type="email"
                  placeholder="Correo"
                  value={form.nuevoCliente.correo}
                  onChange={(e) =>
                    setForm({
                      ...form,
                      nuevoCliente: { ...form.nuevoCliente, correo: e.target.value },
                    })
                  }
                  className="rounded-lg border border-slate-300 px-3 py-2"
                />
              </div>
            )}
          </div>
        )}

        {!esBarbero && (
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Barbero</label>
            <select
              value={form.barberoId}
              onChange={(e) => setForm({ ...form, barberoId: e.target.value })}
              required
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            >
              <option value="">Seleccione un barbero</option>
              {barberos.filter((b) => b.activo).map((b) => (
                <option key={b.id} value={b.id}>
                  {b.nombreCompleto}
                </option>
              ))}
            </select>
          </div>
        )}

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">Fecha</label>
          <input
            type="date"
            value={form.fecha}
            onChange={(e) => setForm({ ...form, fecha: e.target.value })}
            required
            className="w-full rounded-lg border border-slate-300 px-3 py-2"
          />
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700 mb-1">Hora</label>
          <input
            type="time"
            value={form.hora}
            onChange={(e) => setForm({ ...form, hora: e.target.value })}
            required
            className="w-full rounded-lg border border-slate-300 px-3 py-2"
          />
        </div>

        <div className="sm:col-span-2">
          <p className="block text-sm font-medium text-slate-700 mb-2">Servicios</p>
          <div className="flex flex-wrap gap-3">
            {servicios.filter((s) => s.activo).map((servicio) => (
              <label key={servicio.id} className="flex items-center gap-2 text-sm">
                <input
                  type="checkbox"
                  checked={form.serviciosIds.includes(servicio.id)}
                  onChange={() => alternarServicio(servicio.id)}
                />
                {servicio.nombre} ({servicio.duracionMinutos} min)
              </label>
            ))}
          </div>
        </div>

        <div className="sm:col-span-2">
          <label className="block text-sm font-medium text-slate-700 mb-1">Observaciones (opcional)</label>
          <input
            value={form.observaciones}
            onChange={(e) => setForm({ ...form, observaciones: e.target.value })}
            className="w-full rounded-lg border border-slate-300 px-3 py-2"
          />
        </div>

        <div className="sm:col-span-2">
          <button
            type="submit"
            disabled={cargando}
            className="rounded-lg bg-acento-500 px-4 py-2 text-sm font-medium text-marca-900 hover:bg-acento-400 disabled:opacity-60"
          >
            {cargando ? 'Creando...' : 'Crear cita'}
          </button>
        </div>
      </form>

      <div className="bg-white rounded-xl shadow-sm overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500 text-left">
            <tr>
              <th className="px-4 py-3">Fecha</th>
              <th className="px-4 py-3">Horario</th>
              <th className="px-4 py-3">Cliente</th>
              <th className="px-4 py-3">Barbero</th>
              <th className="px-4 py-3">Total</th>
              <th className="px-4 py-3">Estado</th>
              <th className="px-4 py-3"></th>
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
                <td className="px-4 py-3">{formatoMoneda(cita.total)}</td>
                <td className="px-4 py-3">
                  <span className="rounded-full bg-slate-100 px-2 py-0.5 text-xs text-slate-700">
                    {cita.estado}
                  </span>
                </td>
                <td className="px-4 py-3 text-right space-x-2 whitespace-nowrap">
                  {accionesDisponibles(cita.estado, usuario?.rol ?? '').map((estado) => (
                    <button
                      key={estado}
                      onClick={() => cambiarEstado(cita.id, estado)}
                      className="text-marca-700 hover:underline"
                    >
                      {estado === 'CANCELADA' ? 'Cancelar' : estado}
                    </button>
                  ))}
                </td>
              </tr>
            ))}
            {citas.length === 0 && (
              <tr>
                <td colSpan={7} className="px-4 py-6 text-center text-slate-400">
                  Sin citas.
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
