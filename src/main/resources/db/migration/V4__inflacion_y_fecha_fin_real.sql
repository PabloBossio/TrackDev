ALTER TABLE proyecto ADD COLUMN fecha_fin_real DATE;

CREATE TABLE indice_inflacion (
    id                            BIGSERIAL PRIMARY KEY,
    anio                          INTEGER       NOT NULL,
    mes                           INTEGER       NOT NULL CHECK (mes BETWEEN 1 AND 12),
    porcentaje_inflacion_mensual  NUMERIC(6,2)  NOT NULL,
    created_at                    TIMESTAMP     NOT NULL DEFAULT now(),
    updated_at                    TIMESTAMP     NOT NULL DEFAULT now(),
    CONSTRAINT uq_indice_inflacion_anio_mes UNIQUE (anio, mes)
);