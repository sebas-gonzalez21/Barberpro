/// Respuesta paginada generica de la API.
export interface PaginaResponse<T> {
  contenido: T[]
  totalElementos: number
  totalPaginas: number
  numeroPagina: number
  tamanoPagina: number
  hayPrimera: boolean
  hayUltima: boolean
}

/// Usuario autenticado (datos de sesion, sin token).
export interface UsuarioSesion {
  correo: string
  nombreCompleto: string
  rol: 'ADMINISTRADOR' | 'BARBERO' | 'CLIENTE'
  fotoPerfil: string | null
}

/// DTO: Cliente
export interface ClienteResponse {
  id: number
  nombreCompleto: string
  telefono: string | null
  correo: string | null
  fechaNacimiento: string | null
  notas: string | null
  tieneCuenta: boolean
  fechaRegistro: string
}

/// DTO: Servicio
export interface ServicioResponse {
  id: number
  nombre: string
  descripcion: string | null
  precio: number
  duracionMinutos: number
  activo: boolean
}

/// DTO: Barbero (respuesta)
export interface BarberoResponse {
  id: number
  nombreCompleto: string
  correo: string
  telefono: string | null
  especialidad: string | null
  activo: boolean
  servicios: { id: number; nombre: string }[]
}

/// DTO: Cita (respuesta)
export interface CitaResponse {
  id: number
  clienteId: number
  barberoId: number
  clienteNombre: string
  barberoNombre: string
  fecha: string
  hora: string
  horaFin: string | null
  duracionTotalMinutos: number
  estado: string
  observaciones: string | null
  fechaCreacion: string
  total: number
  servicios: { id: number; nombre: string; precioAplicado: number; duracionAplicada: number }[]
}

/// DTO: Pago (respuesta)
export interface PagoResponse {
  id: number
  citaId: number
  fechaCita: string
  clienteNombre: string
  barberoNombre: string
  monto: number
  metodoPago: string
  estado: string
  fechaPago: string
}

/// DTO: Disponibilidad (respuesta)
export interface DisponibilidadResponse {
  id: number
  barberoId: number
  diaSemana: number
  horaInicio: string
  horaFin: string
  tipo: 'TRABAJO' | 'DESCANSO'
  activo: boolean
}

/// DTO: Auth (registro/login respuesta)
export interface AuthResponse {
  token: string
  tipo: string
  correo: string
  nombreCompleto: string
  rol: string
  fotoPerfil?: string | null
}

/// DTO: Perfil
export interface PerfilResponse {
  correo: string
  nombreCompleto: string
  telefono: string | null
  rol: string
  fotoPerfil: string | null
}

export interface PerfilActualizadoResponse {
  token: string
  perfil: PerfilResponse
}
