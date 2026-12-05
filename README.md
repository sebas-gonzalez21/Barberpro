# BARBERPRO

Aplicación web para administrar una barbería: clientes, barberos, servicios,
citas, pagos, historial y reportes.

- **Contexto académico:** Proyecto formativo — Tecnólogo en Análisis y Desarrollo
  de Software (ADSO), SENA. Ficha **3229209**.
- **Tipo:** Aplicación web con frontend y backend separados.

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| Frontend | React 19, Vite 7, Tailwind CSS 4, React Router 7, Axios |
| Backend | Java 25, Spring Boot 4.1.1 (Web, Data JPA, Security, Validation) |
| Seguridad | JWT, BCrypt |
| Base de datos | MySQL 8.0 + Flyway |
| Build backend | Maven Wrapper (`mvnw`, no requiere instalar Maven) |

## Entorno de desarrollo (Windows nativo)

| Herramienta | Versión detectada |
|---|---|
| Windows | 11 Pro Education (64 bits) |
| Node.js | 24.21.0 |
| npm | 11.19.0 |
| JDK | Temurin 25.0.4 LTS |
| MySQL Server | 8.0.46 (servicio `MySQL80`, puerto 3306) |
| Git | 2.56.0 |

## Estructura del proyecto

```
Barberpro/
├── backend/          # API REST Spring Boot
├── frontend/         # Aplicación React + Vite
├── docs/             # Documentación del proyecto
├── README.md
├── PROJECT_CONTEXT.md
└── .gitignore
```

## Estado

En construcción. Sigue el desarrollo por fases documentado en `PROJECT_CONTEXT.md`.

## Cómo ejecutar el proyecto

Requisitos (ya instalados en este equipo): JDK 25, Node.js 24, MySQL 8.0
(servicio `MySQL80`). No hace falta instalar Maven (se usa `mvnw`).

### 1. Base de datos

Debe existir la base `barberpro` (Flyway crea las tablas automáticamente).
Las credenciales van en `backend/src/main/resources/application-local.yml`
(archivo ignorado por Git).

### 2. Backend (API REST)

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

Queda en `http://localhost:8080`. Prueba rápida: `GET http://localhost:8080/api/health`.
Usuario administrador inicial: **admin@barberpro.com / admin123**.

### 3. Frontend (React + Vite)

En otra terminal:

```powershell
cd frontend
npm install   # solo la primera vez
npm run dev
```

Abre `http://localhost:5173`. Vite redirige `/api` al backend (sin CORS).

### Pruebas del backend

```powershell
cd backend
.\mvnw.cmd test
```

> Nota: al trabajar dentro de OneDrive, las compilaciones pueden ir lentas.
> Se recomienda pausar OneDrive o excluir `backend/target/` y
> `frontend/node_modules/`.

## Crear el primer administrador

La migración `V2__datos_iniciales.sql` solo crea los roles (`ADMINISTRADOR`,
`BARBERO`, `CLIENTE`), pero **no crea ningún usuario administrador**. Para
poder administrar el sistema es necesario crear manualmente el primer usuario
con rol `ADMINISTRADOR`.

### Paso 1: Generar el hash de la contraseña

Usa BCrypt para generar el hash de la contraseña que quieras usar. Puedes usar
cualquier herramienta BCrypt (por ejemplo, en Spring Boot con
`BCryptPasswordEncoder`, o en línea en sitios como
https://www.dailycred.com/article/article-bcrypt-password-hash-generator).

Ejemplo de hash BCrypt (ejemplo, **no usar en producción**):

```
$2a$10$N8qB8u5v6w7x8y9z0A1B2C3D4E5F6G7H8I9J0K1L2M3N4O5P6Q
```

### Paso 2: Insertar el administrador en la base de datos

Ejecuta el siguiente SQL en tu base de datos `barberpro`, reemplazando
`<BCrypt_Hash>` por el hash generado en el paso anterior:

```sql
INSERT INTO usuario (nombre_completo, correo, contrasena, telefono, id_rol, activo)
VALUES (
  'Administrador',
  'admin@barberpro.com',
  '<BCrypt_Hash>',
  '+55 11 99999-9999',
  (SELECT id_rol FROM rol WHERE nombre_rol = 'ADMINISTRADOR'),
  1
);
```

> **Importante:** Nunca almacenes contraseñas en texto plano. Siempre usa el hash
> BCrypt generado con un costo de trabajo adecuado (al menos 10 rondas).

## Variables de entorno de producción

Las siguientes variables de entorno deben configurarse en el entorno de
producción antes de arrancar la aplicación:

| Variable | Descripción | Ejemplo |
|---|---|---|
| `DB_URL` | URL de conexión a MySQL | `jdbc:mysql://db.barberpro.com:3306/barberpro?useSSL=true&serverTimezone=UTC` |
| `DB_USER` | Usuario de la base de datos | `barberpro_app` |
| `DB_PASSWORD` | Contraseña de la base de datos | (secreto) |
| `JWT_SECRET` | Clave secreta para firmar JWT (mínimo 64 caracteres) | (secreto, generar aleatoriamente) |
| `CORS_ALLOWED_ORIGINS` | Orígenes permitidos para CORS | `https://barberpro.com,https://www.barberpro.com` |
| `SSL_KEYSTORE_PASSWORD` | Contraseña del almacén de claves SSL | (secreto) |

> **Nota:** Nunca subas estas variables a un repositorio de código. Úsalas
> únicamente en el entorno de ejecución (variables de entorno del servidor,
> archivo `.env` fuera del repositorio, o gestor de secretos como AWS Secrets
> Manager, Azure Key Vault, etc.).

