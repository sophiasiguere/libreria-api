#!/bin/bash

# Script para crear los topics de Kafka
# Uso: ./scripts/create-kafka-topics.sh

set -e

KAFKA_CONTAINER="kafka"
BROKER="kafka:29092"

echo "🔄 Creando topics de Kafka..."

# Topic: loan.created
echo "  → Creando topic 'loan.created'..."
docker exec $KAFKA_CONTAINER kafka-topics \
  --create \
  --bootstrap-server $BROKER \
  --topic loan.created \
  --partitions 3 \
  --replication-factor 1 \
  --if-not-exists

# Topic: loan.returned
echo "  → Creando topic 'loan.returned'..."
docker exec $KAFKA_CONTAINER kafka-topics \
  --create \
  --bootstrap-server $BROKER \
  --topic loan.returned \
  --partitions 3 \
  --replication-factor 1 \
  --if-not-exists

# Topic: book.availability.updated
echo "  → Creando topic 'book.availability.updated'..."
docker exec $KAFKA_CONTAINER kafka-topics \
  --create \
  --bootstrap-server $BROKER \
  --topic book.availability.updated \
  --partitions 3 \
  --replication-factor 1 \
  --if-not-exists

echo ""
echo "✅ Topics creados exitosamente!"
echo ""
echo "📋 Topics existentes:"
docker exec $KAFKA_CONTAINER kafka-topics \
  --list \
  --bootstrap-server $BROKER
