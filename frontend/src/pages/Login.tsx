import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { mensajeDeError } from '../api/client'
import Mensaje from '../components/Mensaje'

export default function Login() {
  const { login, registrar } = useAuth()
  const navigate = useNavigate()
  const [modo, setModo] = useState<'login' | 'registro'>('login')
  const [form, setForm] = useState({
    nombreCompleto: '',
    correo: '',
    contrasena: '',
    telefono: '',
  })
  const [error, setError] = useState('')
  const [cargando, setCargando] = useState(false)

  function cambiar(evento: React.ChangeEvent<HTMLInputElement>) {
    setForm({ ...form, [evento.target.name]: evento.target.value })
  }

  async function enviar(evento: React.FormEvent) {
    evento.preventDefault()
    setError('')
    setCargando(true)
    try {
      if (modo === 'login') {
        await login(form.correo, form.contrasena)
      } else {
        await registrar(form)
      }
      navigate('/')
    } catch (err) {
      setError(mensajeDeError(err))
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-marca-900 px-4">
      <div className="w-full max-w-md">
        <div className="text-center mb-6">
          <h1 className="text-3xl font-bold text-white tracking-wide">
            BARBER<span className="text-acento-400">PRO</span>
          </h1>
          <p className="text-slate-400 text-sm mt-1">Sistema de gestion de barberia</p>
        </div>

        <div className="bg-white rounded-2xl shadow-xl p-8">
          <div className="flex mb-6 rounded-lg bg-slate-100 p-1">
            <button
              type="button"
              onClick={() => setModo('login')}
              className={`flex-1 rounded-md py-2 text-sm font-medium ${
                modo === 'login' ? 'bg-white shadow text-marca-900' : 'text-slate-500'
              }`}
            >
              Iniciar sesion
            </button>
            <button
              type="button"
              onClick={() => setModo('registro')}
              className={`flex-1 rounded-md py-2 text-sm font-medium ${
                modo === 'registro' ? 'bg-white shadow text-marca-900' : 'text-slate-500'
              }`}
            >
              Registrarme
            </button>
          </div>

          <Mensaje tipo="error">{error}</Mensaje>

          <form onSubmit={enviar} className="space-y-4">
            {modo === 'registro' && (
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Nombre completo</label>
                <input
                  name="nombreCompleto"
                  value={form.nombreCompleto}
                  onChange={cambiar}
                  required
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 focus:border-acento-500 focus:outline-none"
                />
              </div>
            )}

            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Correo</label>
              <input
                type="email"
                name="correo"
                value={form.correo}
                onChange={cambiar}
                required
                className="w-full rounded-lg border border-slate-300 px-3 py-2 focus:border-acento-500 focus:outline-none"
              />
            </div>

            <div>
              <label className="block text-sm font-medium text-slate-700 mb-1">Contrasena</label>
              <input
                type="password"
                name="contrasena"
                value={form.contrasena}
                onChange={cambiar}
                required
                minLength={modo === 'registro' ? 6 : undefined}
                className="w-full rounded-lg border border-slate-300 px-3 py-2 focus:border-acento-500 focus:outline-none"
              />
            </div>

            {modo === 'registro' && (
              <div>
                <label className="block text-sm font-medium text-slate-700 mb-1">Telefono (opcional)</label>
                <input
                  name="telefono"
                  value={form.telefono}
                  onChange={cambiar}
                  className="w-full rounded-lg border border-slate-300 px-3 py-2 focus:border-acento-500 focus:outline-none"
                />
              </div>
            )}

            <button
              type="submit"
              disabled={cargando}
              className="w-full rounded-lg bg-marca-800 py-2.5 font-medium text-white hover:bg-marca-700 disabled:opacity-60"
            >
              {cargando ? 'Procesando...' : modo === 'login' ? 'Entrar' : 'Crear cuenta'}
            </button>
          </form>
        </div>
      </div>
    </div>
  )
}
