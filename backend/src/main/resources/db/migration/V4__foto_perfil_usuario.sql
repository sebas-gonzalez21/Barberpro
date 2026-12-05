-- =========================================================
-- BARBERPRO - V4: Foto de perfil en usuario
-- Agrega la foto de perfil a TODOS los roles en la tabla usuario.
-- A partir de aqui la foto se guarda aqui (se deja de usar la de barbero).
-- =========================================================

ALTER TABLE usuario
    ADD COLUMN foto_perfil VARCHAR(255) NULL AFTER telefono;
