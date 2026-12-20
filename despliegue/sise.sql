CREATE DATABASE IF NOT EXISTS sise CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sise;
CREATE TABLE IF NOT EXISTS usuario (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(255) NOT NULL,
  password VARCHAR(255) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_usuario_username UNIQUE (username)
);
CREATE TABLE IF NOT EXISTS aprendiz (
  idapr BIGINT NOT NULL,
  nombre VARCHAR(255) NOT NULL,
  apellido VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL,
  PRIMARY KEY (idapr)
);
INSERT IGNORE INTO aprendiz VALUES
 (1,'Ana','Gomez','ana.gomez@ejemplo.com'),
 (2,'Luis','Perez','luis.perez@ejemplo.com'),
 (3,'Maria','Paez','maria.paez@ejemplo.com');
