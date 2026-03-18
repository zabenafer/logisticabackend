-- Paises
INSERT INTO pais (id, nombre) VALUES ('Argentina');

-- Provincias
INSERT INTO provincia (id, nombre, id_pais) VALUES ('Córdoba', 1);
INSERT INTO provincia (id, nombre, id_pais) VALUES ('Buenos Aires', 1);

-- Localidades
INSERT INTO localidad (id, nombre, id_provincia) VALUES ('Villa Nueva', 1);
INSERT INTO localidad (id, nombre, id_provincia) VALUES ('Río Cuarto', 1);
INSERT INTO localidad (id, nombre, id_provincia) VALUES ('La Plata', 2);

-- Estados de envío
INSERT INTO estado_envio (id, nombre) VALUES ('Pendiente');
INSERT INTO estado_envio (id, nombre) VALUES ('Enviado');
INSERT INTO estado_envio (id, nombre) VALUES ('Entregado');
INSERT INTO estado_envio (id, nombre) VALUES ('Cancelado');
