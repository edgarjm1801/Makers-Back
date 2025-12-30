# Sistema de Gestión de Préstamos Bancarios

## 📋 Descripción

Sistema fullstack para la gestión de préstamos bancarios que permite a los clientes solicitar préstamos y a los administradores aprobar o rechazar dichas solicitudes.

## 🏗️ Arquitectura

El proyecto implementa **Arquitectura Hexagonal** (Ports & Adapters) con las siguientes capas:

- **Domain**: Modelos de dominio y puertos
- **Application**: Casos de uso y DTOs
- **Infrastructure**: Adaptadores (Persistencia, Web, Seguridad)

## 🚀 Tecnologías Utilizadas

### Backend
- **Spring Boot 4.0.1** (Java 21)
- **Spring Data JPA** - Persistencia
- **Spring Security** - Autenticación y autorización
- **JWT (jjwt 0.12.5)** - Tokens de autenticación
- **Ehcache 3.10.8** - Sistema de caché
- **PostgreSQL** - Base de datos
- **Lombok** - Reducción de código boilerplate
- **Hibernate Validator** - Validación de datos
- **JUnit 5 & Mockito** - Testing

### DevOps
- **Docker & Docker Compose** - Contenedorización de PostgreSQL
- **Maven** - Gestión de dependencias

## 📁 Estructura del Proyecto

```
src/main/java/com/banco/prestamos/
├── domain/
│   ├── model/              # Modelos de dominio (User, Loan)
│   └── port/
│       └── out/            # Puertos de salida (Repositories)
├── application/
│   ├── dto/                # DTOs para requests/responses
│   └── service/            # Casos de uso (AuthService, LoanService)
├── infrastructure/
│   ├── persistence/
│   │   ├── entity/         # Entidades JPA
│   │   ├── repository/     # Repositorios JPA
│   │   ├── mapper/         # Mappers entre entidades y dominio
│   │   └── adapter/        # Adaptadores de persistencia
│   ├── security/           # Configuración JWT y Security
│   └── web/
│       ├── controller/     # Controladores REST
│       └── exception/      # Manejador global de excepciones
└── PrestamosApplication.java
```

## 🔧 Configuración e Instalación

### Prerequisitos
- Java 21+
- Maven 3.8+
- Docker & Docker Compose

### 1. Levantar PostgreSQL con Docker

```bash
docker-compose up -d
```

### 2. Compilar el proyecto

```bash
mvn clean install
```

### 3. Ejecutar la aplicación

```bash
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

## 🔐 Seguridad

### Autenticación JWT

El sistema utiliza JWT para autenticación stateless:

1. **Registro/Login**: El cliente obtiene un token JWT
2. **Requests protegidos**: Se envía el token en el header `Authorization: Bearer {token}`
3. **Validación**: El filtro JWT valida el token en cada petición

### Roles y Permisos

- **CLIENTE**: Puede solicitar préstamos y ver sus propios préstamos
- **ADMINISTRADOR**: Puede ver todos los préstamos y aprobar/rechazar solicitudes

## 📡 API Endpoints

### Autenticación

| Método | Endpoint | Descripción | Público |
|--------|----------|-------------|---------|
| POST | `/api/auth/register` | Registrar nuevo usuario | ✅ |
| POST | `/api/auth/login` | Iniciar sesión | ✅ |

**Ejemplo de registro:**
```json
POST /api/auth/register
{
  "username": "cliente1",
  "password": "password123",
  "email": "cliente1@example.com",
  "fullName": "Cliente Uno"
}
```

**Ejemplo de login:**
```json
POST /api/auth/login
{
  "username": "cliente1",
  "password": "password123"
}
```

### Préstamos (Cliente)

| Método | Endpoint | Descripción | Rol |
|--------|----------|-------------|-----|
| POST | `/api/loans` | Solicitar préstamo | CLIENTE |
| GET | `/api/loans/my-loans` | Ver mis préstamos | CLIENTE |

**Ejemplo de solicitud de préstamo:**
```json
POST /api/loans
Authorization: Bearer {token}
{
  "amount": 10000.00,
  "termMonths": 12
}
```

### Préstamos (Administrador)

| Método | Endpoint | Descripción | Rol |
|--------|----------|-------------|-----|
| GET | `/api/loans/admin/all` | Ver todos los préstamos | ADMINISTRADOR |
| GET | `/api/loans/admin/pending` | Ver préstamos pendientes | ADMINISTRADOR |
| GET | `/api/loans/admin/{id}` | Ver préstamo específico | ADMINISTRADOR |
| PUT | `/api/loans/admin/{id}/decision` | Aprobar/Rechazar préstamo | ADMINISTRADOR |

**Ejemplo de decisión sobre préstamo:**
```json
PUT /api/loans/admin/1/decision
Authorization: Bearer {token}
{
  "approved": true
}
```

```json
PUT /api/loans/admin/2/decision
Authorization: Bearer {token}
{
  "approved": false,
  "rejectionReason": "Ingresos insuficientes"
}
```

## 🔄 Caché

El sistema implementa caché con Ehcache para optimizar consultas:

- **Cache "loans"**: Almacena consultas de préstamos (TTL: 10 minutos)
- **Cache "users"**: Almacena usuarios (TTL: 30 minutos)

Las operaciones de escritura (crear, aprobar, rechazar) invalidan automáticamente el caché.

## 🧪 Testing

Ejecutar tests unitarios:

```bash
mvn test
```

Los tests incluyen:
- ✅ Solicitud de préstamo exitosa
- ✅ Usuario no encontrado
- ✅ Aprobación de préstamo
- ✅ Rechazo de préstamo con razón
- ✅ Préstamo ya procesado
- ✅ Préstamo no encontrado

## 📊 Modelo de Datos

### Usuario (users)
- `id` (PK)
- `username` (unique)
- `password` (encrypted)
- `email` (unique)
- `full_name`
- `role` (CLIENTE, ADMINISTRADOR)
- `created_at`
- `updated_at`

### Préstamo (loans)
- `id` (PK)
- `user_id` (FK)
- `amount`
- `term_months`
- `status` (PENDIENTE, APROBADO, RECHAZADO)
- `rejection_reason`
- `request_date`
- `decision_date`
- `approved_by` (FK a users)

## 🔨 Crear Usuario Administrador

Para crear un usuario administrador, primero debes registrar un usuario normalmente, luego actualizar su rol en la base de datos:

```sql
UPDATE users SET role = 'ADMINISTRADOR' WHERE username = 'admin';
```

## 📝 Notas de Desarrollo

### Validaciones Implementadas
- ✅ Username: mínimo 3 caracteres
- ✅ Password: mínimo 6 caracteres
- ✅ Email: formato válido
- ✅ Monto préstamo: mínimo 1000
- ✅ Plazo: mínimo 1 mes

### Transaccionalidad
- Todas las operaciones de escritura son transaccionales (`@Transactional`)
- Las consultas están marcadas como `readOnly = true` para optimización

## 🚧 Mejoras Futuras

- [ ] Frontend en Angular
- [ ] Notificaciones por email
- [ ] Paginación en listados
- [ ] Filtros avanzados
- [ ] Dashboard con estadísticas
- [ ] Exportación a PDF/Excel
- [ ] Auditoría completa de operaciones

## 📮 Colección de Postman

El proyecto incluye una colección de Postman completa con todos los endpoints:

- Archivo: `Prestamos-API.postman_collection.json`
- Incluye: Autenticación, Préstamos Cliente, Préstamos Admin
- Los tokens se guardan automáticamente en variables de entorno

**Importar en Postman:**
1. Abrir Postman
2. Click en "Import"
3. Seleccionar el archivo `Prestamos-API.postman_collection.json`

## 📊 Scripts SQL

El proyecto incluye scripts SQL útiles en `database-scripts.sql`:
- Limpiar base de datos
- Crear usuarios manualmente
- Cambiar roles
- Consultas de diagnóstico

## 👨‍💻 Autor

Sistema desarrollado como prueba técnica para posición de Desarrollador Fullstack.

---

**Fecha de desarrollo**: Diciembre 2025

