-- Cabecera: una visita es un día que el cliente reserva para conocer propiedades
CREATE TABLE visitas (
    id             BIGSERIAL PRIMARY KEY,
    id_cliente     VARCHAR(36)  NOT NULL,
    fecha          DATE         NOT NULL,
    estado         VARCHAR(20)  NOT NULL,
    fecha_registro TIMESTAMP    NOT NULL DEFAULT now()
);

-- Detalle: cada propiedad que se visitará ese día y a qué hora
CREATE TABLE detalle_visitas (
    id               BIGSERIAL PRIMARY KEY,
    visita_id        BIGINT       NOT NULL REFERENCES visitas (id),
    id_propiedad     BIGINT       NOT NULL,
    nombre_propiedad VARCHAR(100) NOT NULL,
    direccion        VARCHAR(200),
    id_vendedor      VARCHAR(36),
    hora             TIME         NOT NULL
);

CREATE INDEX idx_visitas_cliente ON visitas (id_cliente);
CREATE INDEX idx_detalle_visitas_vendedor ON detalle_visitas (id_vendedor);
