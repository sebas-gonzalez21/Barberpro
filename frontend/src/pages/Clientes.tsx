import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import { useAuth } from '../context/AuthContext'
import Mensaje from '../components/Mensaje'
import type { ClienteResponse, PaginaResponse } from '../types'

const VACIO = {
  nombreCompleto: '',
  telefono: '',
  correo: '',
  fechaNacimiento: '',
  notas: '',
}

export default function Clientes() {
  const { usuario } = useAuth()
  const esAdmin = usuario?.rol === 'ADMINISTRADOR'

  const [pagina, setPagina] = useState<PaginaResponse<ClienteResponse> | null>(null)
  const [buscar, setBuscar] = useState('')
  const [form, setForm] = useState<typeof VACIO>({ ...VACIO })
  const [editandoId, setEditandoId] = useState<number | null>(null)
  const [mostrarForm, setMostrarForm] = useState(false)
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')

  const clientes = pagina?.contenido ?? []

  async function cargar(texto = '', page = 0) {
    try {
      const { data } = await client.get<{ data: PaginaResponse<ClienteResponse> }>('/clientes', {
        params: { buscar: texto, page, size: 10 },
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

  function abrirEditar(cliente: ClienteResponse) {
    setForm({
      nombreCompleto: cliente.nombreCompleto,
      telefono: cliente.telefono || '',
      correo: cliente.correo || '',
      fechaNacimiento: cliente.fechaNacimiento || '',
      notas: cliente.notas || '',
    })
    setEditandoId(cliente.id)
    setMostrarForm(true)
  }

  async function guardar(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setExito('')
    const payload = {
      nombreCompleto: form.nombreCompleto,
      telefono: form.telefono,
      correo: form.correo,
      fechaNacimiento: form.fechaNacimiento || null,
      notas: form.notas,
    }
    try {
      if (editandoId) {
        await client.put(`/clientes/${editandoId}`, payload)
        setExito('Cliente actualizado.')
      } else {
        await client.post('/clientes', payload)
        setExito('Cliente creado.')
      }
      setMostrarForm(false)
      cargar(buscar)
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  async function eliminar(id: number) {
    if (!confirm('¿Eliminar este cliente?')) return
    try {
      await client.delete(`/clientes/${id}`)
      cargar(buscar)
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  return (
    <div>
      <div className="flex items-center justify-between mb-4 gap-3 flex-wrap">
        <h1 className="text-2xl font-bold text-marca-900">Clientes</h1>
        <div className="flex gap-2">
          <input
            value={buscar}
            onChange={(e) => setBuscar(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && cargar(buscar)}
            placeholder="Buscar por nombre, correo o telefono"
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
          />
          <button
            onClick={() => cargar(buscar)}
            className="rounded-lg border border-slate-300 px-3 py-2 text-sm"
          >
            Buscar
          </button>
          <button
            onClick={abrirNuevo}
            className="rounded-lg bg-acento-500 px-4 py-2 text-sm font-medium text-marca-900 hover:bg-acento-400"
          >
            Nuevo cliente
          </button>
        </div>
      </div>

      <Mensaje tipo="error">{error}</Mensaje>
      <Mensaje tipo="exito">{exito}</Mensaje>

      {mostrarForm && (
        <form onSubmit={guardar} className="bg-white rounded-xl shadow-sm p-5 mb-5 grid gap-4 sm:grid-cols-2">
          <div className="sm:col-span-2">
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
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Correo</label>
            <input
              type="email"
              value={form.correo}
              onChange={(e) => setForm({ ...form, correo: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Fecha de nacimiento</label>
            <input
              type="date"
              value={form.fechaNacimiento}
              onChange={(e) => setForm({ ...form, fechaNacimiento: e.target.value })}
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
          </div>
          <div className="sm:col-span-2">
            <label className="block text-sm font-medium text-slate-700 mb-1">Notas</label>
            <textarea
              value={form.notas}
              onChange={(e) => setForm({ ...form, notas: e.target.value })}
              rows={2}
              className="w-full rounded-lg border border-slate-300 px-3 py-2"
            />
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
              <th className="px-4 py-3">Telefono</th>
              <th className="px-4 py-3">Correo</th>
              <th className="px-4 py-3">Cuenta</th>
              <th className="px-4 py-3"></th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100">
            {clientes.map((cliente) => (
              <tr key={cliente.id}>
                <td className="px-4 py-3 font-medium text-marca-900">
                  {cliente.nombreCompleto}
                </td>
                <td className="px-4 py-3">{cliente.telefono || '-'}</td>
                <td className="px-4 py-3">{cliente.correo || '-'}</td>
                <td className="px-4 py-3">{cliente.tieneCuenta ? 'Si' : 'No'}</td>
                <td className="px-4 py-3 text-right space-x-2 whitespace-nowrap">
                  <button
                    onClick={() => abrirEditar(cliente)}
                    className="text-marca-700 hover:underline"
                  >
                    Editar
                  </button>
                  {esAdmin && (
                    <button
                      onClick={() => eliminar(cliente.id)}
                      className="text-red-600 hover:underline"
                    >
                      Eliminar
                    </button>
                  )}
                </td>
              </tr>
            ))}
            {clientes.length === 0 && (
              <tr>
                <td colSpan={5} className="px-4 py-6 text-center text-slate-400">
                  Sin clientes.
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
              onClick={() => cargar(buscar, pagina.numeroPagina - 1)}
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
              onClick={() => cargar(buscar, pagina.numeroPagina + 1)}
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
