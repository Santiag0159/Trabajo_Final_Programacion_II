
/**
 * Author:  Rodri
 * Created: 8 jun. 2026
   La base de datos esta hecha por Nery Lazarini
 */

CREATE DATABASE IF NOT EXISTS sistema_hotel;

USE sistema_hotel;

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre_usuario VARCHAR(50) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL,
    apellido VARCHAR(50) NOT NULL,
    dni VARCHAR(20) UNIQUE NOT NULL,
    email VARCHAR(100),
    telefono VARCHAR(20)
);

CREATE TABLE IF NOT EXISTS habitaciones (
    id_habitacion INT AUTO_INCREMENT PRIMARY KEY,
    numero INT UNIQUE NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    precio DECIMAL(10, 2) NOT NULL
);

CREATE TABLE IF NOT EXISTS reservas (
    id_reserva INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT,
    id_habitacion INT,
    fecha_ingreso DATE NOT NULL,
    fecha_salida DATE,
    estado VARCHAR(20) NOT NULL DEFAULT 'activa',
    FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente),
    FOREIGN KEY (id_habitacion) REFERENCES habitaciones(id_habitacion)
<<<<<<< HEAD
);
=======
);

INSERT IGNORE INTO habitaciones (numero, tipo, precio) VALUES
    (101, 'Simple', 25000),
    (102, 'Simple', 25000),
    (103, 'Doble', 35000),
    (104, 'Doble', 35000),
    (105, 'Suite', 50000);
>>>>>>> ecc70a1b49c1eef7085f5362dc5a3bd02a08e967
