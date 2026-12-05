-- =========================================================
-- BARBERPRO - V2: Datos iniciales
-- Semilla de roles del sistema.
-- El usuario administrador (con contrasena BCrypt) se agregara
-- en la Fase 4, cuando exista la autenticacion con JWT.
-- =========================================================

INSERT INTO rol (nombre_rol) VALUES
    ('ADMINISTRADOR'),
    ('BARBERO'),
    ('CLIENTE');
