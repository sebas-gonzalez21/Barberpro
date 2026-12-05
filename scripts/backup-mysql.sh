#!/bin/bash
# =========================================================
# BARBERPRO - Script de backup automático de MySQL
# =========================================================
# Ejecutar diariamente vía cron: 0 3 * * * /path/to/backup-mysql.sh
# Requiere: mysqldump, gzip, find

set -euo pipefail

# Configuración (ajustar según el entorno)
BACKUP_DIR="/backups/barberpro"
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-3306}"
DB_USER="${DB_USER:-barberpro_app}"
DB_PASSWORD="${DB_PASSWORD:-}"
DB_NAME="${DB_NAME:-barberpro}"
RETENTION_DAYS="${RETENTION_DAYS:-7}"

# Crear directorio de backups
mkdir -p "$BACKUP_DIR"

# Nombre del archivo con fecha y hora
DATE=$(date +%Y%m%d_%H%M%S)
BACKUP_FILE="$BACKUP_DIR/barberpro_$DATE.sql"

echo "[$(date '+%Y-%m-%d %H:%M:%S')] Iniciando backup de $DB_NAME..."

# Ejecutar mysqldump con transacción consistente (InnoDB)
mysqldump \
    -h "$DB_HOST" \
    -P "$DB_PORT" \
    -u "$DB_USER" \
    -p"$DB_PASSWORD" \
    --single-transaction \
    --routines \
    --triggers \
    --events \
    "$DB_NAME" > "$BACKUP_FILE"

# Comprimir el backup
gzip -f "$BACKUP_FILE"

echo "[$(date '+%Y-%m-%d %H:%M:%S')] Backup completado: $BACKUP_FILE.gz"

# Eliminar backups antiguos (más de RETENTION_DAYS días)
find "$BACKUP_DIR" -name "barberpro_*.sql.gz" -mtime +$RETENTION_DAYS -delete

echo "[$(date '+%Y-%m-%d %H:%M:%S')] Limpieza de backups antiguos completada."
