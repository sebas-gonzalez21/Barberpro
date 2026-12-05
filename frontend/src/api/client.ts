import axios from 'axios'

// En desarrollo, baseURL "/api" usa el proxy de Vite hacia el backend.
// Se puede sobreescribir con la variable de entorno VITE_API_URL.
const client = axios.create({
  baseURL: import.meta.env.VITE_API_URL || '/api',
  withCredentials: true
})

/** Convierte un error de axios en un mensaje claro para el usuario. */
export function mensajeDeError(error: unknown): string {
  const axiosError = error as { response?: { data?: { mensaje?: string; detalles?: Record<string, string> } } }
  const data = axiosError.response?.data
  if (!data) {
    return 'No se pudo conectar con el servidor.'
  }
  if (data.mensaje) {
    const detalles = data.detalles ? Object.values(data.detalles) : []
    return detalles.length ? `${data.mensaje}: ${detalles.join(', ')}` : data.mensaje
  }
  return 'Ocurrio un error inesperado.'
}

// Si el token vencio o es invalido (401), se cierra la sesion.
client.interceptors.response.use(
  (respuesta) => respuesta,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('barberpro_usuario')
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
    }
    return Promise.reject(error)
  },
)

export default client
