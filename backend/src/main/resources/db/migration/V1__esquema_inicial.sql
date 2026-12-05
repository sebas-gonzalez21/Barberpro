-- =========================================================
-- BARBERPRO - V1: Esquema inicial
-- Crea todas las tablas del modelo de datos.
-- Orden de creacion: primero las tablas sin dependencias.
-- =========================================================

-- ---------- Roles ----------
CREATE TABLE rol (
    id_rol       INT NOT NULL AUTO_INCREMENT,
    nombre_rol   VARCHAR(30) NOT NULL,
    PRIMARY KEY (id_rol),
    CONSTRAINT uk_rol_nombre UNIQUE (nombre_rol)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Usuarios (cuentas de acceso) ----------
CREATE TABLE usuario (
    id_usuario       INT NOT NULL AUTO_INCREMENT,
    nombre_completo  VARCHAR(100) NOT NULL,
    correo           VARCHAR(100) NOT NULL,
    contrasena       VARCHAR(255) NOT NULL,
    telefono         VARCHAR(20) NULL,
    id_rol           INT NOT NULL,
    fecha_registro   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    activo           TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_usuario),
    CONSTRAINT uk_usuario_correo UNIQUE (correo),
    CONSTRAINT fk_usuario_rol FOREIGN KEY (id_rol) REFERENCES rol (id_rol)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Clientes ----------
-- id_usuario es opcional: permite clientes sin cuenta (creados en una cita).
CREATE TABLE cliente (
    id_cliente        INT NOT NULL AUTO_INCREMENT,
    id_usuario        INT NULL,
    nombre_completo   VARCHAR(100) NOT NULL,
    telefono          VARCHAR(20) NULL,
    correo            VARCHAR(100) NULL,
    fecha_nacimiento  DATE NULL,
    notas             TEXT NULL,
    fecha_registro    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_cliente),
    CONSTRAINT uk_cliente_usuario UNIQUE (id_usuario),
    CONSTRAINT fk_cliente_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Barberos ----------
CREATE TABLE barbero (
    id_barbero    INT NOT NULL AUTO_INCREMENT,
    id_usuario    INT NOT NULL,
    especialidad  VARCHAR(100) NULL,
    foto_perfil   VARCHAR(255) NULL,
    activo        TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_barbero),
    CONSTRAINT uk_barbero_usuario UNIQUE (id_usuario),
    CONSTRAINT fk_barbero_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id_usuario)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Servicios ----------
CREATE TABLE servicio (
    id_servicio       INT NOT NULL AUTO_INCREMENT,
    nombre            VARCHAR(100) NOT NULL,
    descripcion       TEXT NULL,
    precio            DECIMAL(10, 2) NOT NULL,
    duracion_minutos  INT NOT NULL,
    activo            TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_servicio),
    CONSTRAINT chk_servicio_precio CHECK (precio >= 0),
    CONSTRAINT chk_servicio_duracion CHECK (duracion_minutos > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Servicios que puede realizar cada barbero (N:M) ----------
CREATE TABLE barbero_servicio (
    id_barbero   INT NOT NULL,
    id_servicio  INT NOT NULL,
    PRIMARY KEY (id_barbero, id_servicio),
    CONSTRAINT fk_barbero_servicio_barbero FOREIGN KEY (id_barbero) REFERENCES barbero (id_barbero),
    CONSTRAINT fk_barbero_servicio_servicio FOREIGN KEY (id_servicio) REFERENCES servicio (id_servicio)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Disponibilidad: horarios de trabajo y descansos ----------
-- dia_semana usa el estandar ISO: 1=lunes ... 7=domingo.
CREATE TABLE disponibilidad_barbero (
    id_disponibilidad  INT NOT NULL AUTO_INCREMENT,
    id_barbero         INT NOT NULL,
    dia_semana         TINYINT NOT NULL,
    hora_inicio        TIME NOT NULL,
    hora_fin           TIME NOT NULL,
    tipo               VARCHAR(10) NOT NULL,
    activo             TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (id_disponibilidad),
    CONSTRAINT fk_disponibilidad_barbero FOREIGN KEY (id_barbero) REFERENCES barbero (id_barbero),
    CONSTRAINT chk_disponibilidad_dia CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT chk_disponibilidad_horas CHECK (hora_fin > hora_inicio),
    CONSTRAINT chk_disponibilidad_tipo CHECK (tipo IN ('TRABAJO', 'DESCANSO'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Citas ----------
CREATE TABLE cita (
    id_cita                 INT NOT NULL AUTO_INCREMENT,
    id_cliente              INT NOT NULL,
    id_barbero              INT NOT NULL,
    fecha                   DATE NOT NULL,
    hora                    TIME NOT NULL,
    duracion_total_minutos  INT NOT NULL,
    estado                  VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    observaciones           TEXT NULL,
    fecha_creacion          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_cita),
    CONSTRAINT fk_cita_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
    CONSTRAINT fk_cita_barbero FOREIGN KEY (id_barbero) REFERENCES barbero (id_barbero),
    CONSTRAINT chk_cita_estado CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'COMPLETADA', 'CANCELADA')),
    CONSTRAINT chk_cita_duracion CHECK (duracion_total_minutos > 0),
    INDEX idx_cita_barbero_fecha (id_barbero, fecha),
    INDEX idx_cita_cliente_fecha (id_cliente, fecha)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Servicios de cada cita con valores aplicados (N:M) ----------
-- Se guarda copia del precio y la duracion al momento de crear la cita.
CREATE TABLE cita_servicio (
    id_cita             INT NOT NULL,
    id_servicio         INT NOT NULL,
    precio_aplicado     DECIMAL(10, 2) NOT NULL,
    duracion_aplicada   INT NOT NULL,
    PRIMARY KEY (id_cita, id_servicio),
    CONSTRAINT fk_cita_servicio_cita FOREIGN KEY (id_cita) REFERENCES cita (id_cita),
    CONSTRAINT fk_cita_servicio_servicio FOREIGN KEY (id_servicio) REFERENCES servicio (id_servicio),
    CONSTRAINT chk_cita_servicio_precio CHECK (precio_aplicado >= 0),
    CONSTRAINT chk_cita_servicio_duracion CHECK (duracion_aplicada > 0)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;

-- ---------- Pagos ----------
-- Una cita tiene como maximo un pago (id_cita UNIQUE).
CREATE TABLE pago (
    id_pago      INT NOT NULL AUTO_INCREMENT,
    id_cita      INT NOT NULL,
    monto        DECIMAL(10, 2) NOT NULL,
    metodo_pago  VARCHAR(30) NOT NULL,
    estado       VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_pago   DATETIME NULL,
    PRIMARY KEY (id_pago),
    CONSTRAINT uk_pago_cita UNIQUE (id_cita),
    CONSTRAINT fk_pago_cita FOREIGN KEY (id_cita) REFERENCES cita (id_cita),
    CONSTRAINT chk_pago_monto CHECK (monto >= 0),
    CONSTRAINT chk_pago_estado CHECK (estado IN ('PENDIENTE', 'PAGADO', 'ANULADO'))
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci;
