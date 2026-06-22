# Loan Service

Servicio independiente de gestión de préstamos de libros. Implementado en Go.

## Características

- API REST con Gin
- Base de datos PostgreSQL con GORM
- Integración con Kafka para eventos
- Validación contra Library API
- Logging estructurado con Zap
- Manejo de errores idiomático

## Inicio Rápido

```bash
# Variables de entorno
cp .env.example .env

# Instalar dependencias
make install-deps

# Ejecutar
make run
```

## API Endpoints

### Health Check
```bash
GET /health
```

### Crear Préstamo
```bash
POST /api/v1/loans
Body: { "user_id": "123", "book_id": "456" }
```

### Obtener Préstamo
```bash
GET /api/v1/loans/:id
```

### Devolver Préstamo
```bash
POST /api/v1/loans/:id/return
```

### Préstamos de Usuario
```bash
GET /api/v1/users/:userId/loans
GET /api/v1/users/:userId/loans/history
```

## Eventos Kafka

### Topics
- `loan.created`: Cuando se crea un préstamo
- `loan.returned`: Cuando se devuelve un préstamo
- `book.availability.updated`: Cambios en disponibilidad
- `loan.created.dlq`: Dead Letter Queue

## Estructura

```
cmd/server/           # Punto de entrada
internal/
  app/
    handlers/         # HTTP handlers
    services/         # Lógica de negocio
    models/           # Domain models
    errors/           # Tipos de error
  db/                 # PostgreSQL + GORM
  kafka/              # Producer/Consumer
  httpclient/         # Cliente HTTP
  config/             # Configuración
tests/
  unit/               # Tests unitarios
```

## Configuración

Variables importantes:
- `DB_HOST`: Host PostgreSQL
- `DB_PORT`: Puerto PostgreSQL
- `KAFKA_BROKER`: Broker Kafka
- `LIBRARY_API_URL`: URL del servicio Library
- `API_PORT`: Puerto del servicio
- `LOG_LEVEL`: Nivel de logging

## Testing

```bash
make test
make test-coverage
```

## Docker

```bash
make build
docker run -p 8081:8081 loan-service
```

## Manejo de Errores

Errores como valores (idiomático de Go):
- ErrBookNotFound (404)
- ErrInsufficientCopies (400)
- ErrLoanNotFound (404)
- ErrInvalidLoanStatus (400)
- ErrDatabaseError (500)
