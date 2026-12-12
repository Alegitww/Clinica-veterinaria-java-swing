CREATE DATABASE IF NOT EXISTS clinica_veterinaria
    CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE clinica_veterinaria;

DROP TABLE IF EXISTS consultas;
DROP TABLE IF EXISTS mascotas;
DROP TABLE IF EXISTS duenos;

CREATE TABLE duenos (
    id_dueno INT AUTO_INCREMENT PRIMARY KEY,
    rut VARCHAR(15) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(20) NOT NULL
);

CREATE TABLE mascotas (
    id_mascota INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL,
    especie ENUM('PERRO','GATO') NOT NULL,
    peso DECIMAL(5,2) NOT NULL,
    tamano ENUM('PEQUENO','MEDIANO','GRANDE') NULL,  -- solo Perro
    es_indoor BOOLEAN NOT NULL DEFAULT FALSE,        -- solo Gato
    id_dueno INT NOT NULL,
    CONSTRAINT fk_mascota_dueno
        FOREIGN KEY (id_dueno) REFERENCES duenos(id_dueno)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

CREATE TABLE consultas (
    id_consulta INT AUTO_INCREMENT PRIMARY KEY,
    fecha DATE NOT NULL,
    motivo VARCHAR(150) NOT NULL,
    costo_total DECIMAL(10,2) NOT NULL,
    id_mascota INT NOT NULL,
    CONSTRAINT fk_consulta_mascota
        FOREIGN KEY (id_mascota) REFERENCES mascotas(id_mascota)
        ON DELETE RESTRICT ON UPDATE CASCADE
);

INSERT INTO duenos (rut, nombre, telefono) VALUES
('18.452.310-5', 'Camila Rojas', '+56981234567'),
('19.874.120-K', 'Matías Soto', '+56992345678');

INSERT INTO mascotas (nombre, especie, peso, tamano, es_indoor, id_dueno) VALUES
('Max', 'PERRO', 24.5, 'GRANDE', FALSE, 1),
('Luna', 'GATO', 4.2, NULL, TRUE, 1),
('Rocky', 'PERRO', 8.0, 'PEQUENO', FALSE, 2);

INSERT INTO consultas (fecha, motivo, costo_total, id_mascota) VALUES
('2026-12-10', 'Control anual y vacunas', 32000, 1),
('2026-12-11', 'Revisión general', 22000, 2);
