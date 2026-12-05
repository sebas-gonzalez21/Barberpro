# BARBERPRO — Contexto y decisiones del proyecto

Documento maestro de referencia. Debe mantenerse actualizado.

## 1. Información general

- **Nombre:** BARBERPRO
- **Tipo:** Aplicación web para administrar una barbería y gestionar citas.
- **Contexto académico:** Proyecto formativo del programa Tecnólogo en Análisis y
  Desarrollo de Software (ADSO), SENA. Ficha **3229209**.
- **Ruta del proyecto:** `C:\Users\sgonz\OneDrive\Escritorio\Barberpro`

### Objetivo general

Desarrollar una aplicación web que permita gestionar clientes, barberos, servicios,
citas, pagos, usuarios y reportes, con controles de acceso y validaciones que
mejoren la organización y eficiencia de la barbería.

### Problema que resuelve

Centraliza la administración de la barbería (hoy en cuadernos, llamadas y
WhatsApp), evitando citas superpuestas, pérdida de información, falta de control
de horarios, errores de precios y dificultad para generar reportes.

## 2. Roles del sistema

| Rol | Capacidades principales |
|---|---|
| **Administrador** | Gestiona clientes, barberos, servicios, usuarios, citas, horarios/descansos, precios y duración. Consulta pagos, historial y reportes. Controla permisos. |
| **Barbero** | Consulta sus citas, crea citas asignadas a sí mismo, consulta datos necesarios de sus clientes, registra atenciones y pagos de citas completadas, consulta su historial. |
| **Cliente** | Consulta/actualiza su información permitida, crea citas, consulta sus propias citas e historial. |

Cada usuario accede únicamente a las funciones y datos que le correspondan.

## 3. Módulos funcionales

1. Autenticación y autorización.
2. Usuarios y roles.
3. Clientes.
4. Barberos.
5. Servicios.
6. Citas.
7. Disponibilidad, horarios y descansos.
8. Pagos.
9. Historial de servicios.
10. Dashboard y reportes.

## 4. Reglas de negocio obligatorias

### Citas
- Clientes, administradores y barberos pueden crear citas.
- Si un barbero crea una cita, esta queda asignada a ese mismo barbero.
- Impedir citas superpuestas para un mismo barbero.
- Comprobar disponibilidad del barbero antes de confirmar.
- Respetar horarios de descanso.
- Estados: `PENDIENTE`, `CONFIRMADA`, `COMPLETADA`, `CANCELADA`.
- Observaciones opcionales.
- Debe poder crearse un cliente durante la creación de una cita.

### Servicios y precios
- El administrador crea/modifica servicios y define precio y duración.
- Al crear una cita se guarda **copia** del precio y duración acordados.
- Cambios posteriores de precio/duración no alteran citas anteriores.

### Pagos
- El pago se registra cuando la cita está `COMPLETADA`.
- El barbero puede recibir y registrar el pago; el administrador también.
- Solo registro interno (sin pasarelas externas como Stripe/PayPal).
- Se almacenan monto, método, estado y fecha.

### Historial
- Consultable por cliente (citas y servicios).
- Se conserva la relación cliente–barbero–servicio–cita.
- Permite conocer el servicio prestado y los valores aplicados.

### Seguridad
- Contraseñas nunca en texto plano (BCrypt).
- Endpoints protegidos por rol.
- Un usuario no accede a datos privados de otro sin autorización.
- Validaciones importantes en backend (aunque existan en frontend).
- Los errores no exponen contraseñas, tokens ni información sensible.

## 5. Modelo de datos inicial propuesto

> Diseñar y validar las relaciones **antes** de implementar todas las entidades.

- **User:** id, nombre, email, passwordHash, rol, telefono, activo
- **Client:** id, userId (opcional), nombre, telefono, email, notas, createdAt
- **Barber:** id, userId, especialidad, activo
- **Service:** id, nombre, descripcion, precio, duracionMin, activo
- **Appointment:** id, clientId, barberId, serviceId, fechaHora, precioAcordado,
  duracionAcordada, estado, observaciones (opcional), createdAt
- **Payment:** id, appointmentId, monto, metodo, estado, fecha
- **BarberAvailability:** horarios de trabajo y descansos de cada barbero
  (estructura por definir).

El historial se consulta inicialmente através de las citas completadas y sus
relaciones. No duplicar información sin necesidad.

## 6. Interfaz visual

- Moderna, profesional, clara y fácil de usar.
- Identidad: **azul oscuro** principal, **gris** secundario, un acento elegante.
- Responsive: computadores, tabletas y celulares.
- Formularios claros, tablas legibles, navegación distinta según rol.
- Mensajes claros de error, confirmación y éxito.

Pantallas previstas: Inicio de sesión, Dashboard administrativo, Clientes,
Barberos, Servicios, Citas/calendario, Pagos, Historial, Reportes.

## 7. Alcance del MVP

1. Configuración y ejecución del proyecto.
2. Conexión Spring Boot ↔ MySQL.
3. Gestión básica de clientes.
4. Gestión básica de servicios.
5. Creación y consulta de citas.
6. Validación de disponibilidad y prevención de solapamientos.
7. Interfaz React conectada con la API.
8. Autenticación y autorización antes de exponer funciones protegidas.

Después: barberos, pagos, historial, reportes y mejoras de seguridad.

## 8. Estructura de carpetas prevista

```
Barberpro/
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/barberpro/
│       ├── config/        controllers/   services/
│       ├── repositories/  entities/      dtos/
│       ├── mappers/       security/      exceptions/
│   └── src/main/resources/
│       ├── application.yml
│       └── db/migration/
├── frontend/
│   ├── package.json
│   └── src/
│       ├── api/  components/  pages/
│       ├── context/  routes/  hooks/
├── docs/
├── README.md
├── PROJECT_CONTEXT.md
└── .gitignore
```

## 9. Diagnóstico del entorno (verificado)

### Windows 11 Pro Education (64 bits) — entorno de desarrollo elegido

| Herramienta | Estado | Detalle |
|---|---|---|
| Node.js | ✅ | v24.21.0 |
| npm | ✅ | 11.19.0 (`npm.cmd`; `npm.ps1` bloqueado por ExecutionPolicy) |
| JDK | ✅ | Temurin 25.0.4 LTS |
| MySQL Server | ✅ | 8.0.46, servicio `MySQL80` activo, puerto 3306 |
| MySQL Workbench | ✅ | 8.0 |
| Git | ✅ | 2.56.0 (`sebas-gonzalez21`) |
| VS Code | ✅ | con GitLens, Copilot, pack español |
| Maven | ❌ | no necesario → usar `mvnw` (Maven Wrapper) |
| Docker | ❌ | no necesario |
| winget | ✅ | disponible |

### WSL Ubuntu 26.04 — NO se usa para este proyecto

Solo tiene `git`. El `npm` visible es el de Windows. No hay Node, Java, Maven ni
MySQL nativos.

## 10. Decisiones tomadas

| Tema | Decisión |
|---|---|
| Entorno | **Windows nativo** (PowerShell + VS Code) |
| Java | **JDK 25** (Temurin, ya instalado) |
| Spring Boot | **4.1.1** (rama estable actual; Spring Framework 7; compatible Java 17–26) |
| Build backend | **Maven Wrapper** (`mvnw`), sin instalar Maven |
| Base de datos | **MySQL 8.0** (ya instalado y activo) |
| Migraciones | **Flyway desde el inicio** |
| Lombok | **No se usa** (getters/setters explícitos) |
| Frontend | React 19 + Vite 7 + **Tailwind v4** + React Router 7 + Axios |
| Puertos | MySQL `3306`, Backend `8080`, Frontend `5173` |
| Credenciales MySQL | Base `barberpro` y usuario ya creados por el usuario. Se guardan en `application-local.yml` (no versionado). |

## 11. Plan de desarrollo por fases

- **Fase 0 — Preparación:** extensiones VS Code, config local MySQL, `.gitignore`,
  `README.md`, `PROJECT_CONTEXT.md`, `git init`.
- **Fase 1 — Esqueleto backend:** Spring Initializr → `backend/`, `application.yml`,
  endpoint `/api/health`.
- **Fase 2 — MySQL + Flyway:** conexión real + primera migración.
- **Fase 3 — Modelo de datos:** justificar entidades/relaciones/índices antes de migrar.
- **Fase 4 — Seguridad:** `User`/roles, BCrypt, JWT, protección por rol.
- **Fase 5 — Clientes:** módulo guía completo (Repository→Service→Controller→DTO→Mapper + tests).
- **Fase 6 — Servicios** (precio/duración).
- **Fase 7 — Citas:** disponibilidad, descansos, solapamiento, copia de precio/duración, estados.
- **Fase 8 — Frontend base:** Vite+React+Tailwind+Router+Axios+AuthContext, navegación por rol.
- **Fase 9 — Pantallas MVP:** Login, Clientes, Servicios, Citas.
- **Después:** barberos, pagos, historial, dashboard/reportes.

## 12. Forma de trabajo

- Explicar conceptos con palabras sencillas antes de introducirlos.
- Pasos pequeños; una funcionalidad a la vez.
- Inspeccionar el estado actual antes de modificar archivos.
- No sobrescribir ni eliminar datos sin autorización.
- No afirmar que algo funciona sin haberlo ejecutado o verificado.
- Evitar dependencias y complejidad innecesarias.
- No agregar funcionalidades fuera del alcance sin aprobación.

## 13. Estado de avance

### Fase 0 — Preparación (COMPLETADA)

- Extensiones VS Code instaladas: Java Pack, Spring Boot Pack, Tailwind
  IntelliSense, ESLint, Prettier.
- `ExecutionPolicy` del usuario en `RemoteSigned` (permite usar `npm`).
- Archivos base: `.gitignore`, `.gitattributes`, `README.md`, `PROJECT_CONTEXT.md`.
- Repositorio Git inicializado en rama `main`.
- Credenciales de MySQL en `backend/src/main/resources/application-local.yml`
  (excluido de Git).

### Fase 1 — Esqueleto backend (COMPLETADA y verificada)

- Proyecto generado con Spring Initializr: Spring Boot **4.1.1**, Java **25**.
- Nota: el parent en `pom.xml` se corrigió a `4.1.1` (sin sufijo `.RELEASE`).
- Starters de Boot 4: `webmvc`, `data-jpa`, `security`, `validation`,
  `flyway` + `flyway-mysql`, `mysql-connector-j`.
- `application.yml` (config común) + `application-local.yml` (datasource).
- `SecurityConfig`: `/api/health` público; el resto exige autenticación.
- `HealthController`: `GET /api/health`.
- Verificado: `mvnw clean package` compila y la app arranca en el puerto 8080
  conectando a MySQL 8.0.46. Respuesta real:
  `{"status":"UP","aplicacion":"barberpro","hora":"..."}`.

### Decisión sobre la base de datos

- La base `barberpro` contenía un esquema previo no gestionado por Flyway
  (`rol`, `usuario`, `cliente`, `barbero`, `servicio`, `barbero_servicio`,
  `cita`, `cita_servicio`, `pago`), con 3 roles, 2 usuarios y 1 barbero.
- Se hizo **respaldo** en `backups/barberpro_backup_20261009_205742.sql`
  (carpeta `backups/` ignorada por Git).
- La base se **recreó vacía** (utf8mb4) para que Flyway gestione el esquema.
- **Modelo objetivo:** fusión del esquema existente con las mejoras del
  contexto (duración aplicada en la cita, disponibilidad/descansos,
  observaciones, `id_usuario` opcional en cliente, etc.).

### Fase 2/3 — MySQL + Flyway y modelo de datos (COMPLETADA y verificada)

- Nombres de entidades/columnas en **español** (coherentes con el esquema).
- Migraciones creadas en `backend/src/main/resources/db/migration/`:
  - `V1__esquema_inicial.sql`: 10 tablas (`rol`, `usuario`, `cliente`,
    `barbero`, `servicio`, `barbero_servicio`, `disponibilidad_barbero`,
    `cita`, `cita_servicio`, `pago`) con FKs, índices y checks.
  - `V2__datos_iniciales.sql`: semilla de roles (`ADMINISTRADOR`, `BARBERO`,
    `CLIENTE`).
- Verificado: la app arranca, Flyway reporta
  `Successfully applied 2 migrations ... now at version v2`, las 10 tablas
  existen y `/api/health` sigue respondiendo `{"status":"UP",...}`.

### Fase 4 — Seguridad: BCrypt + JWT (COMPLETADA y verificada)

- Entidades JPA: `Rol` y `Usuario` (mapeadas a las tablas existentes).
- Repositorios: `UsuarioRepository`, `RolRepository`.
- Seguridad (`com.barberpro.security`):
  - `JwtService`: genera y valida tokens (HS512, firmados con clave secreta).
  - `UsuarioDetailsService`: carga el usuario y expone el rol como `ROLE_<rol>`.
  - `JwtAuthenticationFilter`: autentica la petición si trae `Authorization: Bearer`.
- `SecurityConfig`: sin sesiones; públicas `/api/health`, `/api/auth/**` y `/error`;
  el resto exige token. `PasswordEncoder` = BCrypt.
- Endpoints:
  - `POST /api/auth/registro` (rol público = CLIENTE).
  - `POST /api/auth/login`.
  - `GET /api/usuarios/yo` (protegido).
- Manejo de errores con `GlobalExceptionHandler` (`ApiError`).
- Migración `V3__usuario_administrador.sql`: admin `admin@barberpro.com` /
  `admin123` (hash BCrypt). **Cambiar en un entorno real.**
- Clave JWT en `application.yml` (`security.jwt.secret`) sobreescribible con la
  variable de entorno `JWT_SECRET`.
- Verificado: login admin (ADMINISTRADOR), registro cliente (CLIENTE), login
  incorrecto 401, ruta protegida sin token 401, con token 200, ruta inexistente 404.

### Fase 5 — Módulo Clientes (COMPLETADA y verificada)

- `entities/Cliente.java` (usuario opcional → clientes sin cuenta).
- `repositories/ClienteRepository.java` (búsqueda por nombre/correo/teléfono).
- `dtos/ClienteRequest.java` y `dtos/ClienteResponse.java` (con validaciones).
- `mappers/ClienteMapper.java`.
- `services/ClienteService.java` (listar, obtener, crear, actualizar, eliminar).
- `controllers/ClienteController.java` con permisos por rol:
  - ADMINISTRADOR y BARBERO: listar, ver, crear, actualizar.
  - Solo ADMINISTRADOR: eliminar.
- `RecursoNoEncontradoException` + manejo 404 en `GlobalExceptionHandler`.
- `@EnableMethodSecurity` habilitado en `SecurityConfig`.
- Pruebas: `ClienteServiceTest` (4) + `BarberproApplicationTests` (1) → 5 OK.
- Verificado con la app corriendo:
  - Crear 201, listar 200, ver 200, actualizar 200, eliminar 204, borrado 404.
  - Sin token 401; con rol CLIENTE 403; nombre vacío 400.

### Fase 6 — Módulo Servicios (COMPLETADA y verificada)

- `entities/Servicio.java` (precio `BigDecimal`, `duracionMinutos`, `activo`).
- `repositories/ServicioRepository.java` (búsqueda por nombre).
- `dtos/ServicioRequest.java` (validaciones: precio ≥ 0, duración 1–600) y
  `dtos/ServicioResponse.java`.
- `mappers/ServicioMapper.java`.
- `services/ServicioService.java` (listar con filtro `soloActivos`, obtener,
  crear, actualizar, eliminar).
- `controllers/ServicioController.java`:
  - Cualquier autenticado: listar y ver.
  - Solo ADMINISTRADOR: crear, actualizar, eliminar.
- `GlobalExceptionHandler`: se agregó manejo de `DataIntegrityViolationException`
  (409) para no borrar registros en uso.
- Pruebas: `ServicioServiceTest` (3). Total del proyecto: **8 tests OK**.
- Verificado con la app corriendo:
  - Crear 201, listar 200, ver 200, actualizar 200, eliminar 204, borrado 404.
  - Crear con rol CLIENTE 403; precio negativo 400.

### Fase 7a — Módulo Barberos (COMPLETADA y verificada)

- `entities/Barbero.java` (OneToOne con `usuario`, ManyToMany con `servicio`).
- `repositories/BarberoRepository.java`.
- DTOs: `BarberoRequest` (crea usuario + barbero), `BarberoUpdateRequest`,
  `BarberoResponse` (incluye sus servicios).
- `mappers/BarberoMapper.java`, `services/BarberoService.java`,
  `controllers/BarberoController.java` (solo ADMINISTRADOR gestiona).
- Eliminar = desactivación lógica (conserva historial).
- Verificado: crear 201 (crea cuenta), cliente 403, listar/ver 200, actualizar 200,
  login con la cuenta del barbero → rol BARBERO, correo duplicado 409,
  delete 204 → `activo=false`.
- Pruebas: `BarberoServiceTest` (4). Total del proyecto: **12 tests OK**.

### Fase 7b — Disponibilidad (COMPLETADA y verificada)

- `entities/DisponibilidadBarbero.java` (bloques semanales TRABAJO/DESCANSO).
  Nota: `dia_semana` es TINYINT; se mapea con `@JdbcTypeCode(SqlTypes.TINYINT)`.
- `repositories/DisponibilidadBarberoRepository.java`.
- DTOs `DisponibilidadRequest`/`DisponibilidadResponse` (dia 1-7, tipo validado).
- `mappers/DisponibilidadMapper.java`, `services/DisponibilidadService.java`
  (valida hora fin > hora inicio), `controllers/DisponibilidadController.java`.
- `SolicitudInvalidaException` (400) agregada al manejador global.
- Verificado: crear 201, cliente 403, hora invertida 400, tipo inválido 400,
  listar 200, barbero inexistente 404, actualizar 200, eliminar 204, borrado 404.
- Pruebas: `DisponibilidadServiceTest` (3). Total del proyecto: **15 tests OK**.

### Fase 7c — Citas (COMPLETADA y verificada)

- `entities/Cita.java` y `entities/CitaServicio.java` (+ `CitaServicioId`,
  clave compuesta con `@MapsId`).
- `repositories/CitaRepository.java`; se agregó `findByUsuarioId` a los
  repositorios de barbero y cliente.
- DTOs `CitaRequest` (permite `clienteId` o `nuevoCliente`), `CitaResponse`
  (con total y servicios aplicados) y `CambioEstadoRequest`.
- `mappers/CitaMapper.java`, `services/CitaService.java`,
  `controllers/CitaController.java`.
- `AccesoDenegadoException` (403) agregada al manejador global.
- Reglas implementadas: copia de precio/duración, prevención de solapamientos,
  respeto de descansos, horario flexible (exige bloque TRABAJO sólo si existe),
  transiciones de estado válidas y permisos por rol (cliente solo cancela lo suyo;
  barbero crea/ve lo suyo; administrador gestiona todo).
- Verificado con la app: crear 201 (dur 50, total 40000), solapamiento 400,
  descanso 400, fuera de horario 400, estados válidos 200 / inválido 400,
  cliente crea y cancela lo suyo, intento de confirmar 403, barbero crea a su
  nombre 201.
- Pruebas: `CitaServiceTest` (4). Total del proyecto: **19 tests OK**.

### Fase 8/9 — Frontend React + Vite + Tailwind (COMPLETADA y verificada)

- Proyecto en `frontend/` (React 19, Vite 7, Tailwind 4, React Router 7, Axios).
- Proxy de Vite `/api` → `http://localhost:8080` (evita CORS en desarrollo).
- `src/api/client.js`: instancia Axios con token JWT y manejo de 401.
- `src/context/AuthContext.jsx`: sesión en localStorage (login/registro/logout).
- `src/routes/ProtectedRoute.jsx`: protege rutas y valida rol.
- `src/components/Layout.jsx` (navegación por rol) y `Mensaje.jsx`.
- Páginas: Login, Dashboard, Clientes, Servicios, Barberos, Citas y
  Disponibilidad, con identidad visual azul oscuro + acento dorado.
- Verificado con ambos servidores: `vite build` OK; `:5173` sirve la app y el
  proxy responde `/api/health` y exige token en `/api/servicios` (401).

### Nota de entorno

- Trabajar dentro de OneDrive ralentizó mucho el arranque (una vez ~297 s por
  sincronización de `target/`). Se recomienda **pausar OneDrive** durante
  compilaciones o excluir `backend/target/` y `frontend/node_modules/`.

### Módulo Pagos (COMPLETADO y verificado)

- `entities/Pago.java` (OneToOne con `cita`, `id_cita` único), `PagoRepository`.
- DTOs `PagoRequest`/`PagoResponse`, `mappers/PagoMapper.java`,
  `services/PagoService.java`, `controllers/PagoController.java`.
- Reglas: solo citas `COMPLETADA`; una cita admite un único pago; el monto por
  defecto es el total de la cita; barbero (su cita) y administrador registran;
  solo el administrador anula.
- Frontend: `pages/Pagos.jsx` + enlace en el menú (ADMINISTRADOR/BARBERO).
- Verificado: pago antes de completar 400, registrar 201 (monto 30000),
  segundo pago 400, rol cliente 403, listar/ver 200, anular → ANULADO,
  anular de nuevo 400.
- Pruebas: `PagoServiceTest` (4). Total del proyecto: **23 tests OK**.

### Módulos Historial y Reportes (COMPLETADOS y verificados)

- Historial: `HistorialService` + `HistorialController`
  (`GET /api/historial`, `/api/historial/cliente/{id}`, `/api/historial/barbero/{id}`).
  Reutiliza las citas `COMPLETADA` (no duplica información). El administrador ve
  todo; barbero y cliente solo lo suyo.
- Reportes (solo administrador): `ReporteService` + `ReporteController`
  (`/api/reportes/resumen`, `/servicios-populares`, `/ingresos`).
  Repositorios ampliados con consultas de conteo y sumas.
- Frontend: `pages/Historial.jsx` (todos los roles) y `pages/Reportes.jsx`
  (administrador), con enlaces en el menú.
- Verificado: resumen (citas, hoy, ingresos, totales), servicios populares,
  ingresos del mes; `403` para cliente en reportes; historial propio/por
  cliente/por barbero `200`; cliente intentando historial ajeno `403`.
- Tests: 23 en verde (no se agregaron tests unitarios nuevos para estos
  servicios; se validaron por integración).

### Módulo Perfil "Mi perfil" (COMPLETADO y verificado)

- Migración `V4__foto_perfil_usuario.sql`: agrega `foto_perfil` a `usuario`
  (foto para todos los roles; se unificó y el módulo de barberos usa la del usuario).
- `services/AlmacenamientoService.java`: guarda imágenes (JPG/PNG/WEBP, máx 2 MB)
  con nombre aleatorio en `backend/uploads/perfiles/` (ignorado por Git).
- `config/WebConfig.java`: sirve `/uploads/**` desde el disco; `SecurityConfig`
  permite `GET /uploads/**` (público).
- DTOs `PerfilResponse`, `PerfilRequest`, `CambioContrasenaRequest`,
  `PerfilActualizadoResponse`; `PerfilService` + `PerfilController`:
  - `GET /api/perfil`, `PUT /api/perfil` (valida correo único y devuelve token
    nuevo; sincroniza la ficha de cliente si existe), `PATCH /api/perfil/password`
    (verifica la contraseña actual) y `POST /api/perfil/foto` (multipart).
- Frontend: `pages/Perfil.jsx` (todos los roles), enlace "Mi perfil" en el menú
  y avatar en la cabecera; `AuthContext` refresca sesión/token; proxy `/uploads`
  en Vite.
- `GlobalExceptionHandler`: manejo de `MultipartException` y
  `MaxUploadSizeExceededException` (400).
- Verificado: GET/PUT perfil, correo duplicado 409, contraseña incorrecta 400 /
  correcta 204 / login nuevo 200, subir foto 200 (URL servida sin token 200),
  archivo no-imagen 400, sin archivo 400.
- Pruebas: `PerfilServiceTest` (4). Total del proyecto: **27 tests OK**.

### Estado del alcance

Todos los módulos del proyecto están implementados: autenticación, usuarios y
roles, clientes, barberos, servicios, citas, disponibilidad, pagos, historial,
reportes y perfil de usuario. Backend y frontend conectados.

### Próximos pasos posibles

- Pruebas unitarias adicionales para Historial y Reportes.
- Calendario visual de citas (react-big-calendar o FullCalendar).
- Despliegue (empaquetar backend y servir el frontend desde un solo origen).
