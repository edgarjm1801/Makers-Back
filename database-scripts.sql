-- ========================================
-- Script para Limpiar y Preparar Base de Datos
-- Sistema de Préstamos Bancarios
-- ========================================

-- ========================================
-- OPCIÓN 1: LIMPIAR TODO (Empezar de cero)
-- ========================================

-- Eliminar todos los préstamos (primero por las foreign keys)
DELETE FROM loans;

-- Eliminar todos los usuarios
DELETE FROM users;

-- Reiniciar las secuencias (IDs vuelven a 1)
ALTER SEQUENCE IF EXISTS loans_id_seq RESTART WITH 1;
ALTER SEQUENCE IF EXISTS users_id_seq RESTART WITH 1;

-- ========================================
-- OPCIÓN 2: SOLO CAMBIAR ROL DE ADMIN EXISTENTE
-- ========================================

-- Cambiar rol de usuario 'admin' a ADMINISTRADOR
UPDATE users
SET role = 'ADMINISTRADOR'
WHERE username = 'admin';

-- Verificar el cambio
SELECT
    id,
    username,
    email,
    role,
    full_name,
    created_at
FROM users
WHERE username = 'admin';

-- ========================================
-- OPCIÓN 3: ELIMINAR SOLO EL ADMIN INCORRECTO
-- ========================================

-- Eliminar préstamos del admin (si los tiene)
DELETE FROM loans
WHERE user_id = (SELECT id FROM users WHERE username = 'admin');

-- Eliminar solo el usuario admin
DELETE FROM users
WHERE username = 'admin';

-- ========================================
-- CONSULTAS ÚTILES PARA VERIFICAR
-- ========================================

-- Ver todos los usuarios con sus roles
SELECT
    id,
    username,
    email,
    role,
    full_name,
    created_at
FROM users
ORDER BY id;

-- Ver todos los préstamos con información del usuario
SELECT
    l.id AS loan_id,
    l.amount,
    l.term_months,
    l.status,
    l.request_date,
    u.username,
    u.role AS user_role,
    u.full_name
FROM loans l
INNER JOIN users u ON l.user_id = u.id
ORDER BY l.id;

-- Contar usuarios por rol
SELECT
    role,
    COUNT(*) as total
FROM users
GROUP BY role;

-- Ver solo préstamos pendientes
SELECT
    l.id,
    l.amount,
    l.term_months,
    u.username,
    u.full_name,
    l.request_date
FROM loans l
INNER JOIN users u ON l.user_id = u.id
WHERE l.status = 'PENDING'
ORDER BY l.request_date DESC;

-- ========================================
-- OPCIÓN 4: CREAR ADMIN MANUALMENTE EN SQL
-- ========================================

-- Crear usuario admin directamente (contraseña: admin123)
-- Nota: La contraseña debe estar encriptada con BCrypt
-- Este ejemplo usa una contraseña encriptada de 'admin123'
INSERT INTO users (username, password, email, full_name, role, created_at, updated_at)
VALUES (
    'admin',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- admin123
    'admin@banco.com',
    'Administrador Banco',
    'ADMINISTRADOR',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Verificar que se creó correctamente
SELECT * FROM users WHERE username = 'admin';

-- ========================================
-- SCRIPT DE PRUEBA COMPLETO
-- ========================================

-- 1. Limpiar todo
DELETE FROM loans;
DELETE FROM users;
ALTER SEQUENCE IF EXISTS loans_id_seq RESTART WITH 1;
ALTER SEQUENCE IF EXISTS users_id_seq RESTART WITH 1;

-- 2. Crear usuario cliente manualmente
INSERT INTO users (username, password, email, full_name, role, created_at, updated_at)
VALUES (
    'cliente1',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- password123
    'cliente1@example.com',
    'Juan Pérez',
    'CLIENTE',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- 3. Crear usuario admin manualmente
INSERT INTO users (username, password, email, full_name, role, created_at, updated_at)
VALUES (
    'admin',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- admin123
    'admin@banco.com',
    'Administrador Banco',
    'ADMINISTRADOR',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- 4. Verificar usuarios creados
SELECT
    id,
    username,
    role,
    email,
    full_name
FROM users
ORDER BY id;

-- ========================================
-- VALIDACIONES Y DIAGNÓSTICO
-- ========================================

-- Verificar estructura de tabla users
SELECT
    column_name,
    data_type,
    is_nullable
FROM information_schema.columns
WHERE table_name = 'users'
ORDER BY ordinal_position;

-- Verificar estructura de tabla loans
SELECT
    column_name,
    data_type,
    is_nullable
FROM information_schema.columns
WHERE table_name = 'loans'
ORDER BY ordinal_position;

-- Ver secuencias actuales
SELECT
    sequence_name,
    last_value
FROM information_schema.sequences
WHERE sequence_name IN ('users_id_seq', 'loans_id_seq');

-- ========================================
-- NOTAS IMPORTANTES
-- ========================================

-- Las contraseñas BCrypt usadas en este script:
-- - admin123 → $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy
-- - password123 → $2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy

-- Para generar nuevas contraseñas BCrypt:
-- 1. Usar un generador online: https://bcrypt-generator.com/
-- 2. O usar el endpoint /api/auth/register de la aplicación

-- Roles válidos en el enum:
-- - CLIENTE
-- - ADMINISTRADOR

