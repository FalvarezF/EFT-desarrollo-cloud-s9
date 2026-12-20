CREATE DATABASE IF NOT EXISTS venta_eventos;

USE venta_eventos;

-- =====================================
-- TABLA DE EVENTOS
-- =====================================

CREATE TABLE IF NOT EXISTS events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    event_date DATETIME NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_event_price CHECK (price >= 0)
);

-- =====================================
-- TABLA DE COMPRAS
-- =====================================

CREATE TABLE IF NOT EXISTS purchases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    purchase_code VARCHAR(36) NOT NULL UNIQUE,
    user_id VARCHAR(100) NOT NULL,
    event_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    total DECIMAL(10,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_purchase_event
        FOREIGN KEY (event_id)
        REFERENCES events(id),

    CONSTRAINT chk_purchase_quantity
        CHECK (quantity > 0),

    CONSTRAINT chk_purchase_price
        CHECK (unit_price >= 0 AND total >= 0)
);

-- =====================================
-- EVENTOS DE PRUEBA
-- =====================================

INSERT INTO events (name, event_date, price, description)
VALUES
(
    'Concierto Rock 2027',
    '2027-03-15 20:00:00',
    25000,
    'Concierto de música rock'
),
(
    'Festival de Música 2027',
    '2027-04-20 18:00:00',
    35000,
    'Festival de música en vivo'
),
(
    'Evento de Tecnología 2027',
    '2027-05-10 09:00:00',
    15000,
    'Encuentro de tecnología e innovación'
);

-- =====================================
-- CONSULTAS DE VALIDACIÓN
-- =====================================

SELECT * FROM events;

SELECT * FROM purchases;