#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/warehouse-management"

read -rp "MySQL username [admin]: " WAREHOUSE_DB_USER
WAREHOUSE_DB_USER="${WAREHOUSE_DB_USER:-admin}"

read -rsp "MySQL password: " WAREHOUSE_DB_PASSWORD
echo

export WAREHOUSE_DB_USER
export WAREHOUSE_DB_PASSWORD

echo "Starting Warehouse Management System..."
echo "Backend: http://localhost:8080"

./mvnw spring-boot:run
