import { createContext, useContext, useEffect, useState } from 'react'
import client from '../api/client'
import type { AuthResponse, UsuarioSesion } from '../types'

const AuthContext = createContext<{
  usuario: UsuarioSesion | null
  estaAutenticado: boolean
  login: (correo: string, contrasena: string) => Promise<void>
  registrar: (datos: { nombreCompleto: string; correo: string; contrasena: string; telefono?: string }) => Promise<void>
  logout: () => void
  actualizarSesion: (parcial: Partial<UsuarioSesion> & { token?: string }) => void
} | null>(null)

/**
 * Guarda los datos del usuario en localStorage para que la sesion
 * sobreviva al recargar la pagina. El token JWT viaja en una cookie
 * HttpOnly gestionada por el navegador (no se guarda aqui).
 */
function guardarSesion(data: AuthResponse, setUsuario: (u: UsuarioSesion | null) => void) {
  const usuario: UsuarioSesion = {
    correo: data.correo,
    nombreCompleto: data.nombreCompleto,
    rol: data.rol as 'ADMINISTRADOR' | 'BARBERO' | 'CLIENTE',
    fotoPerfil: data.fotoPerfil ?? null,
  }
  localStorage.setItem('barberpro_usuario', JSON.stringify(usuario))
  setUsuario(usuario)
}

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [usuario, setUsuario] = useState<UsuarioSesion | null>(() => {
    const guardado = localStorage.getItem('barberpro_usuario')
    return guardado ? JSON.parse(guardado) : null
  })

  async function login(correo: string, contrasena: string) {
    const { data } = await client.post<{ data: AuthResponse }>('/auth/login', { correo, contrasena })
    guardarSesion(data.data, setUsuario)
  }

  async function registrar(datos: {
    nombreCompleto: string
    correo: string
    contrasena: string
    telefono?: string
  }) {
    const { data } = await client.post<{ data: AuthResponse }>('/auth/registro', datos)
    guardarSesion(data.data, setUsuario)
  }

  /**
   * Actualiza los datos de la sesion en memoria y en localStorage.
   * Se usa tras editar el perfil (nombre, correo, foto).
   */
  function actualizarSesion(parcial: Partial<UsuarioSesion> & { token?: string }) {
    setUsuario((actual) => {
      if (!actual) return null
      const nuevo = { ...actual, ...parcial }
      localStorage.setItem('barberpro_usuario', JSON.stringify(nuevo))
      return nuevo
    })
  }

  function logout() {
    localStorage.removeItem('barberpro_usuario')
    setUsuario(null)
  }

  // Al cargar, sincroniza los datos del perfil (por ejemplo la foto).
  useEffect(() => {
    if (!usuario) {
      return
    }
    client
      .get<{ data: { nombreCompleto: string; correo: string; fotoPerfil: string | null } }>('/perfil')
      .then(({ data }) => {
        actualizarSesion({
          nombreCompleto: data.data.nombreCompleto,
          correo: data.data.correo,
          fotoPerfil: data.data.fotoPerfil,
        })
      })
      .catch(() => {})
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const value = {
    usuario,
    estaAutenticado: Boolean(usuario),
    login,
    registrar,
    logout,
    actualizarSesion,
  }

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const contexto = useContext(AuthContext)
  if (!contexto) {
    throw new Error('useAuth debe usarse dentro de AuthProvider')
  }
  return contexto
}
