import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import client from '../api/client'
import { useAuth } from '../context/AuthContext'

interface Conteos {
  [clave: string]: number | null
}

export default function Dashboard() {
  const { usuario } = useAuth()
  const [conteos, setConteos] = useState<Conteos>({})

  const esAdmin = usuario?.rol === 'ADMINISTRADOR'

  useEffect(() => {
    async function cargar() {
      const peticiones: Record<string, Promise<{ data: unknown }>> = {
        citas: client.get('/citas'),
        servicios: client.get('/servicios'),
      }
      if (esAdmin) {
        peticiones.clientes = client.get('/clientes')
        peticiones.barberos = client.get('/barberos')
      }

      const claves = Object.keys(peticiones)
      const resultados = await Promise.allSettled(Object.values(peticiones))
      const nuevo: Conteos = {}
      claves.forEach((clave, indice) => {
        const resultado = resultados[indice]
        if (resultado.status === 'fulfilled') {
          const data = (resultado.value as { data: { length: number } }).data
          nuevo[clave] = data?.length ?? null
        } else {
          nuevo[clave] = null
        }
      })
      setConteos(nuevo)
    }
    cargar()
  }, [esAdmin])

  const tarjetas: {
    clave: string
    etiqueta: string
    to: string
  }[] = [
    { clave: 'citas', etiqueta: usuario?.rol === 'CLIENTE' ? 'Mis citas' : 'Citas', to: '/citas' },
    { clave: 'servicios', etiqueta: 'Servicios', to: '/servicios' },
    ...(esAdmin
      ? [
          { clave: 'clientes', etiqueta: 'Clientes', to: '/clientes' },
          { clave: 'barberos', etiqueta: 'Barberos', to: '/barberos' },
        ]
      : []),
  ]

  return (
    <div>
      <h1 className="text-2xl font-bold text-marca-900 mb-1">
        Hola, {usuario?.nombreCompleto}
      </h1>
      <p className="text-slate-500 mb-6">Rol: {usuario?.rol}</p>

      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-4">
        {tarjetas.map((tarjeta) => (
          <Link
            key={tarjeta.clave}
            to={tarjeta.to}
            className="bg-white rounded-xl p-5 shadow-sm hover:shadow-md transition"
          >
            <p className="text-sm text-slate-500">{tarjeta.etiqueta}</p>
            <p className="text-3xl font-bold text-marca-900 mt-1">
              {conteos[tarjeta.clave] ?? '--'}
            </p>
          </Link>
        ))}
      </div>
    </div>
  )
}
