import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

const ENLACES: {
  to: string
  etiqueta: string
  roles: ('ADMINISTRADOR' | 'BARBERO' | 'CLIENTE')[]
}[] = [
  { to: '/', etiqueta: 'Inicio', roles: ['ADMINISTRADOR', 'BARBERO', 'CLIENTE'] },
  { to: '/citas', etiqueta: 'Citas', roles: ['ADMINISTRADOR', 'BARBERO', 'CLIENTE'] },
  { to: '/clientes', etiqueta: 'Clientes', roles: ['ADMINISTRADOR', 'BARBERO'] },
  { to: '/pagos', etiqueta: 'Pagos', roles: ['ADMINISTRADOR', 'BARBERO'] },
  { to: '/barberos', etiqueta: 'Barberos', roles: ['ADMINISTRADOR'] },
  { to: '/servicios', etiqueta: 'Servicios', roles: ['ADMINISTRADOR', 'BARBERO', 'CLIENTE'] },
  { to: '/disponibilidad', etiqueta: 'Disponibilidad', roles: ['ADMINISTRADOR'] },
  { to: '/historial', etiqueta: 'Historial', roles: ['ADMINISTRADOR', 'BARBERO', 'CLIENTE'] },
  { to: '/reportes', etiqueta: 'Reportes', roles: ['ADMINISTRADOR'] },
  { to: '/perfil', etiqueta: 'Mi perfil', roles: ['ADMINISTRADOR', 'BARBERO', 'CLIENTE'] },
]

export default function Layout() {
  const { usuario, logout } = useAuth()
  const navigate = useNavigate()
  const rol = usuario?.rol
  const visibles = ENLACES.filter((enlace) => enlace.roles.includes(rol as 'ADMINISTRADOR' | 'BARBERO' | 'CLIENTE'))

  function salir() {
    logout()
    navigate('/login')
  }

  const nombreCompleto = usuario?.nombreCompleto || ''
  const fotoPerfil = usuario?.fotoPerfil ?? undefined
  const inicial = nombreCompleto.trim().charAt(0).toUpperCase()

  return (
    <div className="min-h-screen flex bg-slate-100">
      <aside className="hidden md:flex w-64 flex-col bg-marca-900 text-slate-200">
        <div className="px-6 py-5 border-b border-white/10 text-xl font-bold tracking-wide">
          BARBER<span className="text-acento-400">PRO</span>
        </div>
        <nav className="flex-1 p-3 space-y-1">
          {visibles.map((enlace) => (
            <NavLink
              key={enlace.to}
              to={enlace.to}
              end={enlace.to === '/'}
              className={({ isActive }) =>
                `block rounded-lg px-4 py-2 text-sm font-medium transition ${
                  isActive ? 'bg-acento-500 text-marca-900' : 'hover:bg-white/10'
                }`
              }
            >
              {enlace.etiqueta}
            </NavLink>
          ))}
        </nav>
        {rol && (
          <div className="p-4 border-t border-white/10 text-xs text-slate-400">
            Rol: {rol}
          </div>
        )}
      </aside>

      <div className="flex-1 flex flex-col">
        <header className="bg-white border-b border-slate-200 px-6 py-4 flex items-center justify-between">
          <Link to="/perfil" className="flex items-center gap-3">
            <span className="w-9 h-9 rounded-full overflow-hidden bg-marca-800 text-white flex items-center justify-center text-sm font-bold">
              {fotoPerfil ? (
                <img src={fotoPerfil} alt="" className="w-full h-full object-cover" />
              ) : (
                inicial
              )}
            </span>
            <span>
              <p className="text-xs uppercase tracking-wide text-slate-400">Barberpro</p>
              <p className="font-semibold text-marca-900">{nombreCompleto}</p>
            </span>
          </Link>
          <button
            onClick={salir}
            className="rounded-lg bg-marca-800 px-4 py-2 text-sm font-medium text-white hover:bg-marca-700"
          >
            Cerrar sesion
          </button>
        </header>
        <main className="flex-1 p-4 md:p-6">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
