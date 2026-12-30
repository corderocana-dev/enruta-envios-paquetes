-- Envíos. "status" guarda el estado actual; el recorrido completo está en status_history
CREATE TABLE shipments (
    id                     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    -- Código público para el cliente: no se expone el id, que permitiría adivinar otros envíos
    tracking_code          VARCHAR(20)   NOT NULL,
    sender_name            VARCHAR(120)  NOT NULL,
    recipient_name         VARCHAR(120)  NOT NULL,
    recipient_phone        VARCHAR(20),
    delivery_address       VARCHAR(255)  NOT NULL,
    postal_code            VARCHAR(10)   NOT NULL,
    city                   VARCHAR(100)  NOT NULL,
    -- NUMERIC guarda decimales exactos, a diferencia de FLOAT
    weight_kg              NUMERIC(6, 2) NOT NULL,
    service_type           VARCHAR(20)   NOT NULL,
    status                 VARCHAR(20)   NOT NULL,
    -- Vacío hasta que el administrador asigna un repartidor
    courier_id             BIGINT        REFERENCES users (id),
    -- Permite saber qué envíos van con retraso
    expected_delivery_date DATE          NOT NULL,
    created_at             TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT uq_shipments_tracking_code UNIQUE (tracking_code),
    CONSTRAINT chk_shipments_weight CHECK (weight_kg > 0),
    CONSTRAINT chk_shipments_service_type CHECK (service_type IN ('ESTANDAR', 'URGENTE')),
    CONSTRAINT chk_shipments_status CHECK (status IN
        ('REGISTRADO', 'RECOGIDO', 'EN_TRANSITO', 'EN_REPARTO', 'ENTREGADO', 'INCIDENCIA'))
);

-- Índices para las búsquedas habituales: envíos de un repartidor y envíos por estado
CREATE INDEX idx_shipments_courier_id ON shipments (courier_id);
CREATE INDEX idx_shipments_status ON shipments (status);

-- Una fila por cada cambio de estado
CREATE TABLE status_history (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    shipment_id   BIGINT       NOT NULL REFERENCES shipments (id),
    status        VARCHAR(20)  NOT NULL,
    incident_type VARCHAR(30),
    comment       VARCHAR(500),
    -- Quién hizo el cambio; vacío si fue automático
    changed_by_id BIGINT       REFERENCES users (id),
    changed_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_history_status CHECK (status IN
        ('REGISTRADO', 'RECOGIDO', 'EN_TRANSITO', 'EN_REPARTO', 'ENTREGADO', 'INCIDENCIA')),
    CONSTRAINT chk_history_incident_type CHECK (incident_type IN ('AUSENTE', 'DIRECCION_ERRONEA', 'DANADO')),
    -- El motivo es obligatorio en una incidencia y no tiene sentido en otro estado
    CONSTRAINT chk_history_incident_reason CHECK ((status = 'INCIDENCIA') = (incident_type IS NOT NULL))
);

CREATE INDEX idx_history_shipment ON status_history (shipment_id, changed_at);
