import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import { useAuth } from '../context/AuthContext'
import Mensaje from '../components/Mensaje'
import type { ServicioResponse, PaginaResponse } from '../types'

const VACIO = {
  nombre: '',
  descripcion: '',
  precio: '',
  duracionMinutos: '',
  activo: true,
}

const formatoMoneda = (valor: number) =>
  Number(valor).toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })

export default function Servicios() {
  const { usuario } = useAuth()
  const esAdmin = usuario?.rol === 'ADMINISTRADOR'

  const [pagina, setPagina] = useState<PaginaResponse<ServicioResponse> | null>(null)
  const [form, setForm] = useState<typeof VACIO>({ ...VACIO })
  const [editandoId, setEditandoId] = useState<number | null>(null)
  const [mostrarForm, setMostrarForm] = useState(false)
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')

  const servicios = pagina?.contenido ?? []

  async function cargar(page = 0) {
    try {
      const { data } = await client.get<{ data: PaginaResponse<ServicioResponse> }>('/servicios', {
        params: { page, size: 10 },
      })
      setPagina(data.data)
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  useEffect(() => {
    cargar()
  }, [])

  function abrirNuevo() {
    setForm({ ...VACIO })
    setEditandoId(null)
    setMostrarForm(true)
  }

  function abrirEditar(servicio: ServicioResponse) {
    setForm({
      nombre: servicio.nombre,
      descripcion: servicio.descripcion || '',
      precio: String(servicio.precio),
      duracionMinutos: String(servicio.duracionMinutos),
      activo: servicio.activo,
    })
    setEditandoId(servicio.id)
    setMostrarForm(true)
  }

  async function guardar(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setExito('')
    const payload = {
      nombre: form.nombre,
      descripcion: form.descripcion,
      precio: Number(form.precio),
      duracionMinutos: Number(form.duracionMinutos),
      activo: form.activo,
    }
    try {
      if (editandoId) {
        await client.put(`/servicios/${editandoId}`, payload)
        setExito('Servicio actualizado.')
      } else {
        await client.post('/servicios', payload)
        setExito('Servicio creado.')
      }
      setMostrarForm(false)
      cargar()
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  async function eliminar(id: number) {
    if (!confirm('¿Eliminar este servicio?')) return
    try {
      await client.delete(`/servicios/${id}`)
      cargar()
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-2xl font-bold text-marca-900">Servicios</h1>
        {esAdmin && (
          <button
            onClick={abrirNuevo}
            className="rounded-lg bg-acento-500 px-4 py-2 text-sm font-medium text-marca-900 hover:bg-acento-400"
          >
            Nuevo servicio
          </button>
        )}
      </div>

      <Mensaje tipo="error">{error}</Mensaje>
      <Mensaje tipo="exito">{exito}</Mensaje>

      {mostrarForm && (
        <form onSubmit={guardar} className="bg-white rounded-xl shadow-sm p-5 mb-5 grid gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Nombre</label>
            <input
              value={form.nombre}
              onChange={(e) => setForm({ ...form, nombre: e.target.value })}
              required
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Descripcion</label>
            <input
              value={form.descripcion}
              onChange={(e) => setForm({ ...form, descripcion: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Precio</label>
            <input
              type="number"
              min="0"
              step="0.01"
              value={form.precio}
              onChange={(e) => setForm({ ...form, precio: e.target.value })}
              required
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Duracion (min)</label>
            <input
              type="number"
              min="1"
              max="600"
              value={form.duracionMinutos}
              onChange={(e) => setForm({ ...form, duracionMinutos: e.target.value })}
              required
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
          </div>
          <label className="flex items-center gap-2 text-sm text-slate-700">
            <input
              type="checkbox"
              checked={form.activo}
              onChange={(e) => setForm({ ...form, activo: e.target.checked })}
            />
            Activo
          </label>
          <div className="sm:col-span-2 flex gap-3">
            <button type="submit" className="rounded-lg bg-marca-800 px-4 py-2 text-sm text-white hover:bg-marca-700">
              {editandoId ? 'Guardar cambios' : 'Crear'}
            </button>
            <button
              type="button"
              onClick={() => setMostrarForm(false)}
              className="rounded-lg border border-slate-300 px-4 py-2 text-sm"
            >
              Cancelar
            </button>
          </div>
        </form>
      )}

      <div className="bg-white rounded-xl shadow-sm overflow-x-auto">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500 text-left">
            <tr>
              <th className="px-4 py-3">Nombre</th>
              <th className="px-4 py-3">Precio</th>
              <th className="px-4 py-3">Duracion</th>
              <th className="px-4 py-3">Estado</th>
              {esAdmin && <th className="px-4 py-3"></th>}
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {servicios.map((servicio) => (
              <tr key={servicio.id}>
                <td className="px-4 py-3 font-medium text-marca-900">
                  {servicio.nombre}
                </td>
                <td className="px-4 py-3">{formatoMoneda(servicio.precio)}</td>
                <td className="px-4 py-3">{servicio.duracionMinutos} min</td>
                <td className="px-4 py-3">
                  <span className={`rounded-full px-2 py-0.5 text-xs ${servicio.activo ? 'bg-green-100 text-green-700' : 'bg-slate-100 text-slate-500'}`}>
                    {servicio.activo ? 'Activo' : 'Inactivo'}
                  </span>
                </td>
                {esAdmin && (
                  <td className="px-4 py-3 text-right space-x-2">
                    <button
                      onClick={() => abrirEditar(servicio)}
                      className="text-marca-700 hover:underline"
                    >
                      Editar
                    </button>
                    <button
                      onClick={() => eliminar(servicio.id)}
                      className="text-red-600 hover:underline"
                    >
                      Eliminar
                    </button>
                  </td>
                )}
              </tr>
            ))}
            {servicios.length === 0 && (
              <tr>
                <td colSpan={esAdmin ? 5 : 4} className="px-4 py-6 text-center text-slate-400">
                  Sin servicios.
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
