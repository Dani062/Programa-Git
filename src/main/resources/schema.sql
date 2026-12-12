-- ============================================================
-- SISE Pro - Esquema de la base de datos
-- Se ejecuta al iniciar la aplicación (spring.sql.init.mode=always).
-- Es seguro ejecutarlo varias veces: solo crea lo que no existe.
-- ============================================================

CREATE TABLE IF NOT EXISTS aprendiz (
    idapr     BIGINT       NOT NULL,
    nombre    VARCHAR(255) NOT NULL,
    apellido  VARCHAR(255) NOT NULL,
    email     VARCHAR(255) NOT NULL,
    PRIMARY KEY (idapr)
);

CREATE TABLE IF NOT EXISTS usuario (
    id        BIGINT       NOT NULL AUTO_INCREMENT,
    username  VARCHAR(255) NOT NULL,
    -- Guarda el hash BCrypt (60 caracteres), nunca la contraseña en claro
    password  VARCHAR(255) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_username UNIQUE (username)
);
