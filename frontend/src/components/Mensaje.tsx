/** Mensaje de aviso reutilizable (error, exito o informativo). */
export default function Mensaje({
  tipo = 'info',
  children,
}: {
  tipo?: 'error' | 'exito' | 'info'
  children: React.ReactNode
}) {
  if (!children) {
    return null
  }

  const estilos: Record<string, string> = {
    error: 'bg-red-50 text-red-700 border-red-200',
    exito: 'bg-green-50 text-green-700 border-green-200',
    info: 'bg-slate-50 text-slate-700 border-slate-200',
  }

  return (
    <div className={`mb-4 rounded-lg border px-4 py-3 text-sm ${estilos[tipo]}`}>
      {children}
    </div>
  )
}
