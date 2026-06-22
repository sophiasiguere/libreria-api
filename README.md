# Librería API - Sistema de Gestión de Biblioteca

Sistema de microservicios para gestión de biblioteca. Dos servicios independientes que se comunican mediante REST HTTP y eventos Kafka.

## Servicios

### Library API (Java/Spring Boot)
- CRUD de libros, usuarios
- Autenticación JWT
- Gestión de roles (ADMIN, USER)
- Persistencia en MySQL

### Loan Service (Go)
- Gestión de préstamos
- Validación de disponibilidad
- Eventos asincronicos via Kafka
- Persistencia en PostgreSQL

## Inicio Rápido

```bash
# Levantar servicios
docker-compose up -d

# Health checks
curl http://localhost:8080/actuator/health
curl http://localhost:8081/health

# Kafka UI
open http://localhost:8888
```

## Endpoints Principales

### Autenticación
```bash
POST /auth/register
POST /auth/login
```

### Libros
```bash
GET /libros
POST /libros
PUT /libros/:id
DELETE /libros/:id
```

### Préstamos
```bash
POST /api/v1/loans
GET /api/v1/loans/:id
POST /api/v1/loans/:id/return
GET /api/v1/users/:userId/loans
```

## Arquitectura

- **Separación de responsabilidades**: Cada servicio maneja su dominio
- **Bases de datos independientes**: MySQL (Library), PostgreSQL (Loans)
- **Comunicación asincrónica**: Kafka para eventos
- **Resiliencia**: Reintentos automáticos y Dead Letter Queue

## Tecnologías

- **Java**: Spring Boot 3+, JPA/Hibernate, MySQL
- **Go**: Gin, GORM, PostgreSQL
- **Mensajería**: Kafka
- **Infraestructura**: Docker, Docker Compose

## Estructura del Proyecto

```
services/
  library-api/          # Servicio principal (Java)
    library-dao/        # Capa de datos
    library-svc/        # Lógica de negocio
    library-web/        # Capa web (controllers)
    
  loan-service/         # Servicio de préstamos (Go)
    cmd/server/         # Punto de entrada
    internal/
      app/              # Handlers, services, models
      db/               # PostgreSQL
      kafka/            # Producer/Consumer
```

## Testing

```bash
# Library API
cd services/library-api
mvn test

# Loan Service
cd services/loan-service
make test
```

## Variables de Entorno

Ver rama `setup/environment-files` para configuración de desarrollo.

```bash
git checkout setup/environment-files
```

## Errores Comunes

**Conexión rechazada**: Verificar que docker-compose está activo
```bash
docker-compose ps
```

**Puerto en uso**: Cambiar puertos en docker-compose.yml

**Base de datos no responde**: Verificar logs
```bash
docker-compose logs postgres
docker-compose logs mysql
```
