-- Datos iniciales

-- Empleados de prueba (password: Empleado123! encriptado con BCrypt)
INSERT INTO employees (employee_number, full_name, birth_date, phone_number, password_hash, role)
VALUES
    ('EMP-001', 'Carlos Mendoza López', '1993-05-14', '5512345678', '$2a$10$QSpwGpVGTgRllPGjj1llHeJO7q0t8ZkGTyvDZ4MwT8.yUNNySMni.', 'EMPLOYEE'),
    ('EMP-002', 'Laura Sánchez Rivera', '1996-11-22', '5598765432', '$2a$10$QSpwGpVGTgRllPGjj1llHeJO7q0t8ZkGTyvDZ4MwT8.yUNNySMni.', 'EMPLOYEE')
ON CONFLICT (employee_number) DO NOTHING;

-- Categorías base
INSERT INTO vehicle_categories (name, description)
VALUES
    ('Económico', 'Autos compactos de bajo consumo para ciudad'),
    ('Sedán',     'Autos de 4 puertas con cajuela amplia'),
    ('SUV',       'Camionetas familiares o para viajes largos')
ON CONFLICT (name) DO NOTHING;

-- Vehículos de prueba (disponibles, rentado y con falla mecánica)
INSERT INTO vehicles (plate_number, brand, model, model_year, features, category_id, daily_rate, status, condition_status)
VALUES
    ('ABC-101', 'Nissan',     'March',   2023, 'Manual, 5 pasajeros, A/C, Bluetooth',             (SELECT id FROM vehicle_categories WHERE name = 'Económico'),  550.00, 'AVAILABLE',   'OPTIMAL'),
    ('DEF-202', 'Chevrolet',  'Aveo',    2022, 'Automático, 5 pasajeros, A/C',                    (SELECT id FROM vehicle_categories WHERE name = 'Económico'),  580.00, 'AVAILABLE',   'MINOR_DETAILS'),
    ('GHI-303', 'Volkswagen', 'Jetta',   2024, 'Automático, 5 pasajeros, A/C, Apple CarPlay',     (SELECT id FROM vehicle_categories WHERE name = 'Sedán'),      820.00, 'RENTED',      'OPTIMAL'),
    ('JKL-404', 'Toyota',     'Corolla', 2023, 'Automático, 5 pasajeros, A/C, Cámara de reversa', (SELECT id FROM vehicle_categories WHERE name = 'Sedán'),      850.00, 'AVAILABLE',   'OPTIMAL'),
    ('MNO-505', 'Honda',      'CR-V',    2024, 'Automático, 5 pasajeros, A/C, Cajuela amplia',    (SELECT id FROM vehicle_categories WHERE name = 'SUV'),       1300.00, 'AVAILABLE',   'OPTIMAL'),
    ('PQR-606', 'Mazda',      'CX-5',    2022, 'Automático, 5 pasajeros, A/C (Falla en frenos)',  (SELECT id FROM vehicle_categories WHERE name = 'SUV'),       1250.00, 'UNAVAILABLE', 'MECHANICAL_FAILURE')
ON CONFLICT (plate_number) DO NOTHING;

-- Clientes de prueba
INSERT INTO clients (full_name, address, birth_date, phone_number)
SELECT v.full_name, v.address, v.birth_date, v.phone_number
FROM (
    VALUES
        ('Alejandro Torres Hernández', 'Av. Insurgentes Sur 1450, CDMX', DATE '1990-03-18', '5523456789'),
        ('Mariana Gómez Castillo',     'Calle Reforma 220, CDMX',        DATE '1994-08-09', '5534567890'),
        ('Roberto Díaz Morales',       'Calz. de Tlalpan 890, CDMX',     DATE '1987-12-03', '5545678901')
) AS v(full_name, address, birth_date, phone_number)
WHERE NOT EXISTS (
    SELECT 1 FROM clients c WHERE c.full_name = v.full_name AND c.phone_number = v.phone_number
);

-- Rentas
INSERT INTO rentals (
    client_id, vehicle_id, employee_id,
    start_date, end_date, return_date,
    daily_rate, total_amount, initial_condition, return_condition, status
)
SELECT
    (SELECT id FROM clients WHERE full_name = 'Alejandro Torres Hernández' LIMIT 1),
    (SELECT id FROM vehicles WHERE plate_number = 'ABC-101' LIMIT 1),
    (SELECT id FROM employees WHERE employee_number = 'EMP-001' LIMIT 1),
    CURRENT_DATE - INTERVAL '10 days',
    CURRENT_DATE - INTERVAL '7 days',
    CURRENT_DATE - INTERVAL '7 days',
    550.00, 1650.00, 'OPTIMAL', 'OPTIMAL', 'COMPLETED'
WHERE NOT EXISTS (SELECT 1 FROM rentals);

INSERT INTO rentals (
    client_id, vehicle_id, employee_id,
    start_date, end_date, return_date,
    daily_rate, total_amount, initial_condition, return_condition, status
)
SELECT
    (SELECT id FROM clients WHERE full_name = 'Roberto Díaz Morales' LIMIT 1),
    (SELECT id FROM vehicles WHERE plate_number = 'GHI-303' LIMIT 1),
    (SELECT id FROM employees WHERE employee_number = 'EMP-001' LIMIT 1),
    CURRENT_DATE - INTERVAL '1 day',
    CURRENT_DATE + INTERVAL '3 days',
    NULL,
    820.00, 3280.00, 'OPTIMAL', NULL, 'ACTIVE'
WHERE NOT EXISTS (SELECT 1 FROM rentals WHERE status = 'ACTIVE');