.PHONY: help build run test clean install-deps docker-up docker-down kafka-topics

help:
	@echo "Loan Service - Makefile commands"
	@echo ""
	@echo "Development:"
	@echo "  make install-deps    Install Go dependencies"
	@echo "  make run             Run the service locally"
	@echo "  make test            Run tests"
	@echo "  make test-coverage   Run tests with coverage"
	@echo ""
	@echo "Docker:"
	@echo "  make build           Build Docker image"
	@echo "  make docker-up       Start all services (docker-compose up -d)"
	@echo "  make docker-down     Stop all services (docker-compose down)"
	@echo "  make logs            View service logs"
	@echo ""
	@echo "Kafka:"
	@echo "  make kafka-topics    Create Kafka topics"
	@echo "  make kafka-list      List Kafka topics"
	@echo ""
	@echo "Code Quality:"
	@echo "  make lint            Run Go linter"
	@echo "  make fmt             Format code"
	@echo "  make vet             Run go vet"

install-deps:
	go mod download
	go mod tidy

run:
	go run ./cmd/server

test:
	go test -v ./...

test-coverage:
	go test -v -coverprofile=coverage.out ./...
	go tool cover -html=coverage.out

build:
	docker build -t biblioteca/loan-service:latest .

docker-up:
	cd ../.. && docker-compose up -d

docker-down:
	cd ../.. && docker-compose down

logs:
	cd ../.. && docker-compose logs -f loan-service

kafka-topics:
	docker exec kafka kafka-topics --create \
		--bootstrap-server kafka:29092 \
		--topic loan.created \
		--partitions 3 \
		--replication-factor 1 || true
	docker exec kafka kafka-topics --create \
		--bootstrap-server kafka:29092 \
		--topic loan.returned \
		--partitions 3 \
		--replication-factor 1 || true
	docker exec kafka kafka-topics --create \
		--bootstrap-server kafka:29092 \
		--topic book.availability.updated \
		--partitions 3 \
		--replication-factor 1 || true

kafka-list:
	docker exec kafka kafka-topics --list --bootstrap-server kafka:29092

lint:
	golangci-lint run ./...

fmt:
	go fmt ./...

vet:
	go vet ./...
