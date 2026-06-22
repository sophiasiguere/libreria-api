#!/bin/bash

# Script para testing de la API del Loan Service
# Uso: ./scripts/test-api.sh

BASE_URL="http://localhost:8081"

echo "🧪 Testing Loan Service API"
echo ""

# 1. Health check
echo "1️⃣  Health Check"
curl -s -X GET "$BASE_URL/health" | jq .
echo ""

# 2. Crear préstamo
echo "2️⃣  Crear Préstamo"
LOAN_RESPONSE=$(curl -s -X POST "$BASE_URL/api/v1/loans" \
  -H "Content-Type: application/json" \
  -d '{
    "user_id": "user123",
    "book_id": "book456"
  }')
echo "$LOAN_RESPONSE" | jq .
LOAN_ID=$(echo "$LOAN_RESPONSE" | jq -r '.id')
echo "📌 Loan ID: $LOAN_ID"
echo ""

# 3. Obtener préstamo
echo "3️⃣  Obtener Préstamo"
curl -s -X GET "$BASE_URL/api/v1/loans/$LOAN_ID" | jq .
echo ""

# 4. Listar préstamos activos del usuario
echo "4️⃣  Listar Préstamos Activos"
curl -s -X GET "$BASE_URL/api/v1/users/user123/loans" | jq .
echo ""

# 5. Devolver préstamo
echo "5️⃣  Devolver Préstamo"
curl -s -X POST "$BASE_URL/api/v1/loans/$LOAN_ID/return" | jq .
echo ""

# 6. Histórico de préstamos
echo "6️⃣  Histórico de Préstamos"
curl -s -X GET "$BASE_URL/api/v1/users/user123/loans/history" | jq .
echo ""

echo "✅ Testing completado!"
