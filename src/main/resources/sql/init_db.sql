-- Crear la base de datos si no existe
CREATE DATABASE IF NOT EXISTS bank_system;
    USE bank_system;

    -- Tabla de tarjetas de débito
CREATE TABLE IF NOT EXISTS tarjetas_debito (
                                               id_tarjeta BIGINT AUTO_INCREMENT PRIMARY KEY,
                                               user_id BIGINT NOT NULL,
                                               card_number VARCHAR(16) NOT NULL UNIQUE,
    masked_number VARCHAR(19) NOT NULL, -- Formato **** **** **** 1234
    card_holder_name VARCHAR(255) NOT NULL,
    expiration_date DATE NOT NULL,
    cvv VARCHAR(4) NOT NULL,
    available_balance DECIMAL(15, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL DEFAULT 'COP',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, INACTIVE, BLOCKED, EXPIRED
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL
    );

-- Tabla de transacciones
CREATE TABLE IF NOT EXISTS transacciones (
                                             id_transaccion BIGINT AUTO_INCREMENT PRIMARY KEY,
                                             id_tarjeta BIGINT NOT NULL,
                                             tipo_transaccion VARCHAR(50) NOT NULL, -- PURCHASE, REFUND, etc.
    monto DECIMAL(15, 2) NOT NULL,
    comercio VARCHAR(255) NOT NULL,
    concepto VARCHAR(500),
    fecha_hora DATETIME NOT NULL,
    estado VARCHAR(50) NOT NULL, -- COMPLETED, PENDING, FAILED
    FOREIGN KEY (id_tarjeta) REFERENCES tarjetas_debito(id_tarjeta)
    );

-- Insertar datos de ejemplo en tarjetas_debito
INSERT INTO tarjetas_debito (user_id, card_number, masked_number, card_holder_name, expiration_date, cvv, available_balance, currency, status, created_at, updated_at) VALUES
                                                                                                                                                                           (1, '1111222233334444', '**** **** **** 4444', 'Juan Perez', '2028-12-31', '123', 1000.00, 'COP', 'ACTIVE', NOW(), NOW()),
                                                                                                                                                                           (1, '5555666677778888', '**** **** **** 8888', 'Juan Perez', '2027-06-30', '456', 500.50, 'COP', 'ACTIVE', NOW(), NOW()),
                                                                                                                                                                           (1, '9999000011112222', '**** **** **** 2222', 'Juan Perez', '2024-01-01', '789', 200.00, 'COP', 'EXPIRED', NOW(), NOW()), -- Tarjeta expirada para pruebas
                                                                                                                                                                           (2, '3333444455556666', '**** **** **** 6666', 'Maria Lopez', '2029-10-20', '012', 1500.00, 'COP', 'ACTIVE', NOW(), NOW());
