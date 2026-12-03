-- Esquema del clon de Cinemex. MySQL 8+.
-- No se usa DROP DATABASE: la base externa ya existe y conserva sus permisos.
CREATE DATABASE IF NOT EXISTS cinemex CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cinemex;

CREATE TABLE generos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE peliculas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    api_id INT NOT NULL UNIQUE,
    titulo VARCHAR(200) NOT NULL,
    sinopsis TEXT,
    duracion INT NOT NULL DEFAULT 90,
    genero VARCHAR(80),
    director VARCHAR(120),
    clasificacion VARCHAR(10) NOT NULL,
    estatus VARCHAR(20) NOT NULL DEFAULT 'EN_CARTELERA',
    poster_path VARCHAR(255),
    fecha_importacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_estatus_pelicula CHECK (estatus IN ('EN_CARTELERA', 'PROXIMAMENTE', 'RETIRADA'))
);

CREATE TABLE cines (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(150) NOT NULL,
    direccion VARCHAR(250),
    ciudad VARCHAR(100) NOT NULL
);

CREATE TABLE salas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cine_id INT NOT NULL,
    numero INT NOT NULL,
    tipo VARCHAR(20) NOT NULL,
    filas INT NOT NULL,
    columnas INT NOT NULL,
    UNIQUE KEY uq_sala_cine_numero (cine_id, numero),
    CONSTRAINT chk_tipo_sala CHECK (tipo IN ('TRADICIONAL', 'VIP', 'PLATINO', 'MACRO_XE')),
    CONSTRAINT fk_sala_cine FOREIGN KEY (cine_id) REFERENCES cines(id) ON DELETE CASCADE
);

CREATE TABLE asientos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sala_id INT NOT NULL,
    fila CHAR(1) NOT NULL,
    numero INT NOT NULL,
    UNIQUE KEY uq_asiento (sala_id, fila, numero),
    CONSTRAINT fk_asiento_sala FOREIGN KEY (sala_id) REFERENCES salas(id) ON DELETE CASCADE
);

CREATE TABLE usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    correo VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'CLIENTE',
    fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rol CHECK (rol IN ('CLIENTE', 'ADMINISTRADOR'))
);

CREATE TABLE funciones (
    id INT AUTO_INCREMENT PRIMARY KEY,
    pelicula_id INT NOT NULL,
    sala_id INT NOT NULL,
    fecha_hora DATETIME NOT NULL,
    idioma VARCHAR(20) NOT NULL,
    formato VARCHAR(15) NOT NULL,
    precio_base DECIMAL(10,2) NOT NULL,
    INDEX idx_funcion_busqueda (pelicula_id, sala_id, fecha_hora),
    CONSTRAINT chk_idioma CHECK (idioma IN ('DOBLADA', 'SUBTITULADA')),
    CONSTRAINT chk_formato CHECK (formato IN ('DOS_D', 'TRES_D')),
    CONSTRAINT fk_funcion_pelicula FOREIGN KEY (pelicula_id) REFERENCES peliculas(id),
    CONSTRAINT fk_funcion_sala FOREIGN KEY (sala_id) REFERENCES salas(id)
);

CREATE TABLE compras (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cliente_id INT NOT NULL,
    funcion_id INT NOT NULL,
    estatus VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total DECIMAL(10,2) NOT NULL DEFAULT 0,
    CONSTRAINT chk_estatus_compra CHECK (estatus IN ('PENDIENTE', 'CONFIRMADA', 'CANCELADA')),
    CONSTRAINT fk_compra_cliente FOREIGN KEY (cliente_id) REFERENCES usuarios(id),
    CONSTRAINT fk_compra_funcion FOREIGN KEY (funcion_id) REFERENCES funciones(id)
);

CREATE TABLE pagos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    compra_id INT NOT NULL UNIQUE,
    monto DECIMAL(10,2) NOT NULL,
    metodo_pago VARCHAR(25) NOT NULL,
    ultimos4 CHAR(4) NOT NULL,
    estatus VARCHAR(15) NOT NULL,
    fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_metodo_pago CHECK (metodo_pago IN ('TARJETA_CREDITO', 'TARJETA_DEBITO')),
    CONSTRAINT chk_estatus_pago CHECK (estatus IN ('PENDIENTE', 'APROBADO', 'RECHAZADO')),
    CONSTRAINT fk_pago_compra FOREIGN KEY (compra_id) REFERENCES compras(id) ON DELETE CASCADE
);

CREATE TABLE boletos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    compra_id INT NOT NULL,
    funcion_id INT NOT NULL,
    asiento_id INT NOT NULL,
    tipo_boleto VARCHAR(20) NOT NULL,
    precio DECIMAL(10,2) NOT NULL,
    codigo VARCHAR(40) NOT NULL UNIQUE,
    UNIQUE KEY uq_boleto_asiento_funcion (funcion_id, asiento_id),
    CONSTRAINT chk_tipo_boleto CHECK (tipo_boleto IN ('ADULTO', 'NINO', 'ADULTO_MAYOR')),
    CONSTRAINT fk_boleto_compra FOREIGN KEY (compra_id) REFERENCES compras(id) ON DELETE CASCADE,
    CONSTRAINT fk_boleto_funcion FOREIGN KEY (funcion_id) REFERENCES funciones(id),
    CONSTRAINT fk_boleto_asiento FOREIGN KEY (asiento_id) REFERENCES asientos(id)
);
