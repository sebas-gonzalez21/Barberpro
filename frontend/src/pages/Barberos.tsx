import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import Mensaje from '../components/Mensaje'
import type { BarberoResponse, PaginaResponse } from '../types'

const VACIO = {
  nombreCompleto: '',
  correo: '',
  contrasena: '',
  telefono: '',
  especialidad: '',
  activo: true,
  serviciosIds: [] as number[],
}

export default function Barberos() {
  const [pagina, setPagina] = useState<PaginaResponse<BarberoResponse> | null>(null)
  const [servicios, setServicios] = useState<{ id: number; nombre: string }[]>([])
  const [form, setForm] = useState<typeof VACIO>({ ...VACIO })
  const [editandoId, setEditandoId] = useState<number | null>(null)
  const [mostrarForm, setMostrarForm] = useState(false)
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')

  const barberos = pagina?.contenido ?? []

  async function cargar(page = 0) {
    try {
      const [resBarberos, resServicios] = await Promise.all([
        client.get<{ data: PaginaResponse<BarberoResponse> }>('/barberos', {
          params: { page, size: 10 },
        }),
        client.get<{ data: { id: number; nombre: string }[] }>('/servicios'),
      ])
      setPagina(resBarberos.data.data)
      setServicios(resServicios.data.data)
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

  function abrirEditar(barbero: BarberoResponse) {
    setForm({
      nombreCompleto: barbero.nombreCompleto,
      correo: barbero.correo,
      contrasena: '',
      telefono: barbero.telefono || '',
      especialidad: barbero.especialidad || '',
      activo: barbero.activo,
      serviciosIds: barbero.servicios.map((s) => s.id),
    })
    setEditandoId(barbero.id)
    setMostrarForm(true)
  }

  function alternarServicio(id: number) {
    setForm((actual: typeof VACIO) => ({
      ...actual,
      serviciosIds: actual.serviciosIds.includes(id)
        ? actual.serviciosIds.filter((x: number) => x !== id)
        : [...actual.serviciosIds, id],
    }))
  }

  async function guardar(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setExito('')
    try {
      if (editandoId) {
        const payload = {
          nombreCompleto: form.nombreCompleto,
          telefono: form.telefono,
          especialidad: form.especialidad,
          activo: form.activo,
          serviciosIds: form.serviciosIds,
        }
        await client.put(`/barberos/${editandoId}`, payload)
        setExito('Barbero actualizado.')
      } else {
        await client.post('/barberos', form)
        setExito('Barbero creado.')
      }
      setMostrarForm(false)
      cargar()
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  async function eliminar(id: number) {
    if (!confirm('¿Desactivar este barbero?')) return
    try {
      await client.delete(`/barberos/${id}`)
      cargar()
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-4">
        <h1 className="text-2xl font-bold text-marca-900">Barberos</h1>
        <button
          onClick={abrirNuevo}
          className="rounded-lg bg-acento-500 px-4 py-2 text-sm font-medium text-marca-900 hover:bg-acento-400"
        >
          Nuevo barbero
        </button>
      </div>

      <Mensaje tipo="error">{error}</Mensaje>
      <Mensaje tipo="exito">{exito}</Mensaje>

      {mostrarForm && (
        <form onSubmit={guardar} className="bg-white rounded-xl shadow-sm p-5 mb-5 grid gap-4 sm:grid-cols-2">
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Nombre completo</label>
            <input
              value={form.nombreCompleto}
              onChange={(e) => setForm({ ...form, nombreCompleto: e.target.value })}
              required
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Telefono</label>
            <input
              value={form.telefono}
              onChange={(e) => setForm({ ...form, telefono: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
          </div>
          {!editandoId && (
            <>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Correo</label>
                <input
                  type="email"
                  value={form.correo}
                  onChange={(e) => setForm({ ...form, correo: e.target.value })}
                  required
                  className="w-full rounded-lg border border-slate-300 px-3 py-2"
                />
              </div>
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Contrasena</label>
                <input
                  type="password"
                  minLength={6}
                  value={form.contrasena}
                  onChange={(e) => setForm({ ...form, contrasena: e.target.value })}
                  required
                  className="w-full rounded-lg border border-slate-300 px-3 py-2"
                />
              </div>
            </>
          )}
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Especialidad</label>
            <input
              value={form.especialidad}
              onChange={(e) => setForm({ ...form, especialidad: e.target.value })}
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
          <div className="sm:col-span-2">
            <p className="block text-sm font-medium text-slate-700 mb-2">Servicios que realiza</p>
            <div className="flex flex-wrap gap-3">
              {servicios.map((servicio) => (
                <label key={servicio.id} className="flex items-center gap-2 text-sm">
                  <input
                    type="checkbox"
                    checked={form.serviciosIds.includes(servicio.id)}
                    onChange={() => alternarServicio(servicio.id)}
                  />
                  {servicio.nombre}
                </label>
              ))}
            </div>
          </div>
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
              <th className="px-4 py-3">Especialidad</th>
              <th className="px-4 py-3">Servicios</th>
              <th className="px-4 py-3">Estado</th>
              <th className="px-4 py-3"></th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {barberos.map((barbero) => (
              <tr key={barbero.id}>
                <td className="px-4 py-3 font-medium text-marca-900">
                  {barbero.nombreCompleto}
                </td>
                <td className="px-4 py-3">{barbero.especialidad || '-'}</td>
                <td className="px-4 py-3">
                  {barbero.servicios.map((s) => s.nombre).join(', ') || '-'}
                </td>
                <td className="px-4 py-3">
                  <span className={`rounded-full px-2 py-0.5 text-xs ${barbero.activo ? 'bg-green-100 text-green-700' : 'bg-slate-100 text-slate-500'}`}>
                    {barbero.activo ? 'Activo' : 'Inactivo'}
                  </span>
                </td>
                <td className="px-4 py-3 text-right space-x-2 whitespace-nowrap">
                  <button
                    onClick={() => abrirEditar(barbero)}
                    className="text-marca-700 hover:underline"
                  >
                    Editar
                  </button>
                  <button
                    onClick={() => eliminar(barbero.id)}
                    className="text-red-600 hover:underline"
                  >
                    Desactivar
                  </button>
                </td>
              </tr>
            ))}
            {barberos.length === 0 && (
              <tr>
                <td colSpan={5} className="px-4 py-6 text-center text-slate-400">
                  Sin barberos.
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
