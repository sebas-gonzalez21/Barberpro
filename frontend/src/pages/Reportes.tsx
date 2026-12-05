import { useEffect, useState } from 'react'
import client, { mensajeDeError } from '../api/client'
import Mensaje from '../components/Mensaje'

const formatoMoneda = (valor: number) =>
  Number(valor).toLocaleString('es-CO', { style: 'currency', currency: 'COP', maximumFractionDigits: 0 })

interface Resumen {
  totalCitas: number
  citasHoy: number
  ingresosTotales: number
  totalClientes: number
  totalBarberos: number
  totalServicios: number
  citasPorEstado: Record<string, number>
}

interface ServicioPopular {
  nombre: string
  cantidad: number
}

export default function Reportes() {
  const [resumen, setResumen] = useState<Resumen | null>(null)
  const [populares, setPopulares] = useState<ServicioPopular[]>([])
  const [error, setError] = useState('')

  useEffect(() => {
    Promise.all([
      client.get<{ data: Resumen }>('/reportes/resumen'),
      client.get<{ data: ServicioPopular[] }>('/reportes/servicios-populares'),
    ])
      .then(([resResumen, resPopulares]) => {
        setResumen(resResumen.data.data)
        setPopulares(resPopulares.data.data)
      })
      .catch((err) => setError(mensajeDeError(err)))
  }, [])

  return (
    <div>
      <h1 className="text-2xl font-bold text-marca-900 mb-4">Reportes</h1>

      <Mensaje tipo="error">{error}</Mensaje>

      {resumen && (
        <>
          <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3 mb-6">
            <Tarjeta etiqueta="Citas totales" valor={resumen.totalCitas} />
            <Tarjeta etiqueta="Citas de hoy" valor={resumen.citasHoy} />
            <Tarjeta
              etiqueta="Ingresos (pagados)"
              valor={formatoMoneda(resumen.ingresosTotales)}
            />
            <Tarjeta etiqueta="Clientes" valor={resumen.totalClientes} />
            <Tarjeta etiqueta="Barberos" valor={resumen.totalBarberos} />
            <Tarjeta etiqueta="Servicios" valor={resumen.totalServicios} />
          </div>

          <div className="grid gap-6 lg:grid-cols-2">
            <section className="bg-white rounded-xl shadow-sm p-5">
              <h2 className="font-semibold text-marca-900 mb-3">Citas por estado</h2>
              <table className="w-full text-sm">
                <tbody className="divide-y divide-slate-100">
                  {Object.entries(resumen.citasPorEstado).map(([estado, cantidad]) => (
                    <tr key={estado}>
                      <td className="py-2">{estado}</td>
                      <td className="py-2 text-right font-medium">{cantidad}</td>
                    </tr>
                  ))}
                  {Object.keys(resumen.citasPorEstado).length === 0 && (
                    <tr>
                      <td className="py-2 text-slate-400">Sin datos.</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </section>

            <section className="bg-white rounded-xl shadow-sm p-5">
              <h2 className="font-semibold text-marca-900 mb-3">
                Servicios mas solicitados
              </h2>
              <table className="w-full text-sm">
                <tbody className="divide-y divide-slate-100">
                  {populares.map((servicio) => (
                    <tr key={servicio.nombre}>
                      <td className="py-2">{servicio.nombre}</td>
                      <td className="py-2 text-right font-medium">{servicio.cantidad}</td>
                    </tr>
                  ))}
                  {populares.length === 0 && (
                    <tr>
                      <td className="py-2 text-slate-400">Sin datos.</td>
                    </tr>
                  )}
                </tbody>
              </table>
            </section>
          </div>
        </>
      )}
    </div>
  )
}

function Tarjeta({ etiqueta, valor }: { etiqueta: string; valor: string | number }) {
  return (
    <div className="bg-white rounded-xl p-5 shadow-sm">
      <p className="text-sm text-slate-500">{etiqueta}</p>
      <p className="text-2xl font-bold text-marca-900 mt-1">{valor}</p>
    </div>
  )
}
