-- Usuarios que inician sesión: administradores y repartidores
CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name     VARCHAR(120) NOT NULL,
    email         VARCHAR(255) NOT NULL,
    -- Nunca se guarda la contraseña, solo su hash
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    -- Un repartidor que se va se desactiva; así no se pierde su historial
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'REPARTIDOR'))
);

-- Email único sin distinguir mayúsculas: Ana@x.com y ana@x.com son la misma cuenta
CREATE UNIQUE INDEX uq_users_email ON users (lower(email));
