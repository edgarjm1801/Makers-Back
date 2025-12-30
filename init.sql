-- Script de inicialización de la base de datos
-- Crear usuario administrador por defecto (password: admin123)

-- Nota: Este script es opcional. Los usuarios se pueden crear mediante el endpoint /api/auth/register
-- Para hacer un usuario administrador, usar este UPDATE después de registrarlo

-- Ejemplo para crear admin después de registrarse:
-- UPDATE users SET role = 'ADMINISTRADOR' WHERE username = 'admin';

-- Verificar tablas creadas
SELECT table_name
FROM information_schema.tables
WHERE table_schema = 'public';

