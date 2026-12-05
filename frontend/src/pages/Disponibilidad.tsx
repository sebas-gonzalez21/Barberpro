import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import Mensaje from '../components/Mensaje'
import type { BarberoResponse, DisponibilidadResponse, PaginaResponse } from '../types'

const DIAS = ['Lunes', 'Martes', 'Miercoles', 'Jueves', 'Viernes', 'Sabado', 'Domingo']
const VACIO = { diaSemana: '', horaInicio: '', horaFin: '', tipo: 'TRABAJO' as 'TRABAJO' | 'DESCANSO' }

export default function Disponibilidad() {
  const [barberos, setBarberos] = useState<BarberoResponse[]>([])
  const [barberoId, setBarberoId] = useState('')
  const [pagina, setPagina] = useState<PaginaResponse<DisponibilidadResponse> | null>(null)
  const [form, setForm] = useState<typeof VACIO>({ ...VACIO })
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')

  const bloques = pagina?.contenido ?? []

  useEffect(() => {
    client
      .get<{ data: BarberoResponse[] }>('/barberos')
      .then((respuesta) => setBarberos(respuesta.data.data))
      .catch((err) => setError(mensajeDeError(err)))
  }, [])

  async function cargarBloques(id: string) {
    if (!id) {
      setPagina(null)
      return
    }
    try {
      const { data } = await client.get<{ data: PaginaResponse<DisponibilidadResponse> }>('/disponibilidad', {
        params: { barberoId: Number(id), page: 0, size: 50 },
      })
      setPagina(data.data)
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  function elegirBarbero(evento: React.ChangeEvent<HTMLSelectElement>) {
    const id = evento.target.value
    setBarberoId(id)
    cargarBloques(id)
  }

  async function agregar(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setExito('')
    try {
      await client.post('/disponibilidad', {
        barberoId: Number(barberoId),
        diaSemana: Number(form.diaSemana),
        horaInicio: form.horaInicio,
        horaFin: form.horaFin,
        tipo: form.tipo,
      })
      setExito('Bloque agregado.')
      setForm({ ...VACIO })
      cargarBloques(barberoId)
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  async function eliminar(id: number) {
    if (!confirm('¿Eliminar este bloque?')) return
    try {
      await client.delete(`/disponibilidad/${id}`)
      cargarBloques(barberoId)
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  return (
    <div>
      <h1 className="text-2xl font-bold text-marca-900 mb-4">Disponibilidad de barberos</h1>

      <Mensaje tipo="error">{error}</Mensaje>
      <Mensaje tipo="exito">{exito}</Mensaje>

      <div className="bg-white rounded-xl shadow-sm p-5 mb-5">
        <label className="block text-sm font-medium text-slate-700 mb-1">Barbero</label>
        <select
          value={barberoId}
          onChange={elegirBarbero}
          className="w-full sm:w-80 rounded-lg border border-slate-300 px-3 py-2"
        >
          <option value="">Seleccione un barbero</option>
          {barberos.map((b) => (
            <option key={b.id} value={b.id}>
              {b.nombreCompleto}
            </option>
          ))}
        </select>
      </div>

      {barberoId && (
        <>
          <form onSubmit={agregar} className="bg-white rounded-xl shadow-sm p-5 mb-5 grid gap-4 sm:grid-cols-4">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Dia</label>
              <select
                value={form.diaSemana}
                onChange={(e) => setForm({ ...form, diaSemana: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              >
                <option value="">Seleccione</option>
                {DIAS.map((dia, indice) => (
                  <option key={indice + 1} value={String(indice + 1)}>
                    {dia}
                  </option>
                ))}
              </select>
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Desde</label>
              <input
                type="time"
                value={form.horaInicio}
                onChange={(e) => setForm({ ...form, horaInicio: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Hasta</label>
              <input
                type="time"
                value={form.horaFin}
                onChange={(e) => setForm({ ...form, horaFin: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Tipo</label>
              <select
                value={form.tipo}
                onChange={(e) => setForm({ ...form, tipo: e.target.value as 'TRABAJO' | 'DESCANSO' })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              >
                <option value="TRABAJO">Trabajo</option>
                <option value="DESCANSO">Descanso</option>
              </select>
            </div>
            <div className="sm:col-span-4">
              <button type="submit" className="rounded-lg bg-acento-500 px-4 py-2 text-sm font-medium text-marca-900 hover:bg-acento-400">
                Agregar bloque
              </button>
            </div>
          </form>

          <div className="bg-white rounded-xl shadow-sm overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 text-slate-500 text-left">
                <tr>
                  <th className="px-4 py-3">Dia</th>
                  <th className="px-4 py-3">Horario</th>
                  <th className="px-4 py-3">Tipo</th>
                  <th className="px-4 py-3"></th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {bloques.map((bloque) => (
                  <tr key={bloque.id}>
                    <td className="px-4 py-3">{DIAS[bloque.diaSemana - 1]}</td>
                    <td className="px-4 py-3">
                      {bloque.horaInicio?.slice(0, 5)} - {bloque.horaFin?.slice(0, 5)}
                    </td>
                    <td className="px-4 py-3">
                      <span className={`rounded-full px-2 py-0.5 text-xs ${bloque.tipo === 'DESCANSO' ? 'bg-amber-100 text-amber-700' : 'bg-green-100 text-green-700'}`}>
                        {bloque.tipo}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-right">
                      <button
                        onClick={() => eliminar(bloque.id)}
                        className="text-red-600 hover:underline"
                      >
                        Eliminar
                      </button>
                    </td>
                  </tr>
                ))}
                {bloques.length === 0 && (
                  <tr>
                    <td colSpan={4} className="px-4 py-6 text-center text-slate-400">
                      Sin bloques configurados.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  )
}
