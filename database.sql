CREATE DATABASE IF NOT EXISTS barberia_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE barberia_db;

CREATE TABLE IF NOT EXISTS barberos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

INSERT INTO barberos (nombre, usuario, password)
VALUES ('Barbero Admin', 'admin', '1234');

CREATE TABLE IF NOT EXISTS clientes (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20),
    email VARCHAR(100),
    observaciones TEXT
);

CREATE TABLE IF NOT EXISTS servicios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    precio_base DECIMAL(10,2) NOT NULL
);

INSERT INTO servicios (nombre, precio_base) VALUES
('Corte de cabello', 500.00),
('Barba', 400.00),
('Corte + Barba', 800.00);

CREATE TABLE IF NOT EXISTS citas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    cliente_id INT NOT NULL,
    barbero_id INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PROGRAMADA',
    observaciones TEXT,
    CONSTRAINT fk_citas_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_citas_barbero FOREIGN KEY (barbero_id) REFERENCES barberos(id)
);

CREATE TABLE IF NOT EXISTS servicios_realizados (
    id INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    hora TIME NOT NULL,
    cliente_id INT NOT NULL,
    barbero_id INT NOT NULL,
    servicio_id INT NOT NULL,
    valor_cobrado DECIMAL(10,2) NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'REALIZADO',
    observaciones TEXT,
    cita_id INT NULL,
    CONSTRAINT fk_sr_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_sr_barbero FOREIGN KEY (barbero_id) REFERENCES barberos(id),
    CONSTRAINT fk_sr_servicio FOREIGN KEY (servicio_id) REFERENCES servicios(id),
    CONSTRAINT fk_sr_cita FOREIGN KEY (cita_id) REFERENCES citas(id)
);
