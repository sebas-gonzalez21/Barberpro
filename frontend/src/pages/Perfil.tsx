import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import { useAuth } from '../context/AuthContext'
import Mensaje from '../components/Mensaje'
import type { PerfilResponse } from '../types'

const DATOS_VACIO = { nombreCompleto: '', correo: '', telefono: '' }
const CLAVE_VACIA = { contrasenaActual: '', contrasenaNueva: '', confirmar: '' }

export default function Perfil() {
  const { actualizarSesion } = useAuth()

  const [perfil, setPerfil] = useState<PerfilResponse | null>(null)
  const [datos, setDatos] = useState<typeof DATOS_VACIO>({ ...DATOS_VACIO })
  const [clave, setClave] = useState<typeof CLAVE_VACIA>({ ...CLAVE_VACIA })
  const [error, setError] = useState('')
  const [exito, setExito] = useState('')
  const [subiendo, setSubiendo] = useState(false)

  async function cargar() {
    try {
      const { data } = await client.get<{ data: PerfilResponse }>('/perfil')
      setPerfil(data.data)
      setDatos({
        nombreCompleto: data.data.nombreCompleto || '',
        correo: data.data.correo || '',
        telefono: data.data.telefono || '',
      })
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  useEffect(() => {
    cargar()
  }, [])

  async function guardarDatos(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setExito('')
    try {
      const { data } = await client.put<{ data: { token: string; perfil: PerfilResponse } }>('/perfil', datos)
      setPerfil(data.data.perfil)
      setDatos({
        nombreCompleto: data.data.perfil.nombreCompleto,
        correo: data.data.perfil.correo,
        telefono: data.data.perfil.telefono || '',
      })
      // El backend devuelve un token nuevo porque el correo (sujeto del JWT) pudo cambiar.
      actualizarSesion({
        nombreCompleto: data.data.perfil.nombreCompleto,
        correo: data.data.perfil.correo,
        fotoPerfil: data.data.perfil.fotoPerfil,
        token: data.data.token,
      })
      setExito('Datos actualizados correctamente.')
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  async function subirFoto(evento: React.ChangeEvent<HTMLInputElement>) {
    const archivo = evento.target.files?.[0]
    if (!archivo) {
      return
    }
    setError('')
    setExito('')
    setSubiendo(true)
    const formulario = new FormData()
    formulario.append('archivo', archivo)
    try {
      const { data } = await client.post<{ data: PerfilResponse }>('/perfil/foto', formulario)
      setPerfil(data.data)
      actualizarSesion({ fotoPerfil: data.data.fotoPerfil })
      setExito('Foto de perfil actualizada.')
    } catch (err) {
      setError(mensajeDeError(err))
    } finally {
      setSubiendo(false)
      evento.target.value = ''
    }
  }

  async function cambiarContrasena(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setExito('')
    if (clave.contrasenaNueva !== clave.confirmar) {
      setError('La confirmacion no coincide con la nueva contrasena.')
      return
    }
    try {
      await client.patch('/perfil/password', {
        contrasenaActual: clave.contrasenaActual,
        contrasenaNueva: clave.contrasenaNueva,
      })
      setClave({ ...CLAVE_VACIA })
      setExito('Contrasena actualizada correctamente.')
    } catch (err) {
      setError(mensajeDeError(err))
    }
  }

  const inicial = (perfil?.nombreCompleto || '?').trim().charAt(0).toUpperCase()

  return (
    <div>
      <h1 className="text-2xl font-bold text-marca-900 mb-4">Mi perfil</h1>

      <Mensaje tipo="error">{error}</Mensaje>
      <Mensaje tipo="exito">{exito}</Mensaje>

      <div className="grid gap-6 lg:grid-cols-3">
        {/* Foto */}
        <section className="bg-white rounded-xl shadow-sm p-5 text-center">
          <div className="mx-auto w-28 h-28 rounded-full overflow-hidden bg-marca-800 flex items-center justify-center text-white text-4xl font-bold">
            {perfil?.fotoPerfil ? (
              <img src={perfil.fotoPerfil} alt="Foto de perfil" className="w-full h-full object-cover" />
            ) : (
              inicial
            )}
          </div>
          <p className="mt-3 font-semibold text-marca-900">{perfil?.nombreCompleto}</p>
          <p className="text-sm text-slate-500">{perfil?.rol}</p>
          <label className="mt-4 inline-block cursor-pointer rounded-lg bg-marca-800 px-4 py-2 text-sm text-white hover:bg-marca-700">
            {subiendo ? 'Subiendo...' : 'Cambiar foto'}
            <input
              type="file"
              accept="image/png,image/jpeg,image/webp"
              className="hidden"
              onChange={subirFoto}
              disabled={subiendo}
            />
          </label>
          <p className="text-xs text-slate-400 mt-2">JPG, PNG o WEBP (max. 2 MB)</p>
        </section>

        {/* Datos */}
        <section className="bg-white rounded-xl shadow-sm p-5 lg:col-span-2">
          <h2 className="font-semibold text-marca-900 mb-3">Datos personales</h2>
          <form onSubmit={guardarDatos} className="grid gap-4 sm:grid-cols-2">
            <div className="sm:col-span-2">
              <label className="block text-sm font-medium text-slate-700 mb-1">Nombre completo</label>
              <input
                value={datos.nombreCompleto}
                onChange={(e) => setDatos({ ...datos, nombreCompleto: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Correo</label>
              <input
                type="email"
                value={datos.correo}
                onChange={(e) => setDatos({ ...datos, correo: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Telefono</label>
              <input
                value={datos.telefono}
                onChange={(e) => setDatos({ ...datos, telefono: e.target.value })}
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              />
            </div>
            <div className="sm:col-span-2">
              <button type="submit" className="rounded-lg bg-acento-500 px-4 py-2 text-sm font-medium text-marca-900 hover:bg-acento-400">
                Guardar cambios
              </button>
            </div>
          </form>

          <hr className="my-6 border-slate-100" />

          <h2 className="font-semibold text-marca-900 mb-3">Cambiar contrasena</h2>
          <form onSubmit={cambiarContrasena} className="grid gap-4 sm:grid-cols-3">
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Contrasena actual</label>
              <input
                type="password"
                value={clave.contrasenaActual}
                onChange={(e) => setClave({ ...clave, contrasenaActual: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Nueva</label>
              <input
                type="password"
                minLength={6}
                value={clave.contrasenaNueva}
                onChange={(e) => setClave({ ...clave, contrasenaNueva: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Confirmar</label>
              <input
                type="password"
                minLength={6}
                value={clave.confirmar}
                onChange={(e) => setClave({ ...clave, confirmar: e.target.value })}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2"
              />
            </div>
            <div className="sm:col-span-3">
              <button type="submit" className="rounded-lg bg-marca-800 px-4 py-2 text-sm text-white hover:bg-marca-700">
                Cambiar contrasena
              </button>
            </div>
          </form>
        </section>
      </div>
    </div>
  )
}
