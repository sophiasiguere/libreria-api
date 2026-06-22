FROM golang:1.22-alpine AS builder

WORKDIR /build

ENV GOTOOLCHAIN=auto

# Copiar go.mod y go.sum (si existe)
COPY go.mod go.sum* ./

# Copiar el resto del código
COPY . .

# Generar go.sum si no existe
RUN go mod tidy

# Compilar (forzar rebuild)
RUN go clean -cache && CGO_ENABLED=0 GOOS=linux go build -a -installsuffix cgo -o /build/loan-service ./cmd/server

FROM alpine:latest

RUN apk --no-cache add ca-certificates

WORKDIR /app

COPY --from=builder /build/loan-service .

HEALTHCHECK --interval=30s --timeout=5s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8081/health || exit 1

EXPOSE 8081

CMD ["./loan-service"]
