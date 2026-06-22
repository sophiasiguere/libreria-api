# Library API

Servicio principal de gestión de biblioteca. Implementado en Java/Spring Boot.

## Características

- CRUD de libros y usuarios
- Autenticación JWT
- Gestión de roles (ADMIN, USER)
- Base de datos MySQL con Liquibase
- Integración con Kafka
- OpenAPI/Swagger documentation

## Inicio Rápido

```bash
# Con Docker
docker-compose up -d

# Ver Swagger
open http://localhost:8080/swagger-ui.html
```

## API Endpoints

### Autenticación
```bash
POST /auth/register
Body: { "email": "user@example.com", "password": "pass123" }

POST /auth/login
Body: { "email": "user@example.com", "password": "pass123" }
Response: { "token": "eyJhbGc..." }
```

### Libros (CRUD)
```bash
GET /libros                    # Listar con paginación y filtros
POST /libros                   # Crear (solo ADMIN)
PUT /libros/:id                # Actualizar (solo ADMIN)
DELETE /libros/:id             # Eliminar (solo ADMIN)
GET /libros/:id                # Obtener por ID
GET /libros/isbn/:isbn         # Buscar por ISBN
```

### Usuarios
```bash
GET /usuarios                  # Listar (solo ADMIN)
POST /usuarios                 # Crear usuario (solo ADMIN)
PUT /usuarios/:id              # Actualizar (solo ADMIN)
DELETE /usuarios/:id           # Eliminar (solo ADMIN)
```

### Filtros de Libros
```bash
GET /libros?autor=Cervantes&genero=Novela&disponible=true&page=0&size=10
```

## Arquitectura

Estructura modular en 3 capas:

```
library-web/         # Capa web
  config/            # Configuración (Security, Kafka, etc)
  handle/            # Manejo de excepciones
  rs/                # REST Controllers
  security/          # JWT y autenticación

library-svc/         # Capa de negocio
  svc/               # Servicios e interfaces
  impl/              # Implementaciones
  dto/               # Data Transfer Objects
  mapper/            # Mapeos de entidades
  kafka/             # Consumidores de eventos

library-dao/         # Capa de datos
  repository/        # Repositorios JPA
  model/             # Entidades JPA
```

## Autenticación

Usa JWT con rol based access control:

```bash
# Obtener token
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"admin123"}'

# Usar token
curl http://localhost:8080/libros \
  -H "Authorization: Bearer eyJhbGc..."
```

## Eventos Kafka

Consume eventos de Loan Service:
- `loan.created`: Decrementa copias disponibles
- `loan.returned`: Incrementa copias disponibles

## Base de Datos

MySQL con Liquibase para migraciones:
- Usuarios
- Libros
- Roles
- Prestamos (auditoría)

## Testing

```bash
mvn test
mvn verify
```

## Configuración

Variables principales en `application.yml`:
- `spring.datasource.url`: URL MySQL
- `spring.datasource.username`: Usuario BD
- `spring.datasource.password`: Contraseña BD
- `app.jwt.secret`: Secreto JWT
- `spring.kafka.bootstrap-servers`: Broker Kafka

## Endpoints Internos

```bash
POST /libros/internal/:id/decrease-available
POST /libros/internal/:id/increase-available
```

Usados por Loan Service para actualizar disponibilidad.
