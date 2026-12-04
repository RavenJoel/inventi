#!/bin/bash
# Respaldo diario de la base de datos de InvenTI.
# Guarda un archivo comprimido por día en un disco DISTINTO al del servidor y conserva los últimos 30.
# Programarlo con cron:   30 2 * * *  /opt/inventi/respaldo.sh
set -euo pipefail
DESTINO="${DESTINO:-/Volumes/Respaldos/inventi}"   # disco externo o unidad de red
USUARIO="${USUARIO:-inventi_respaldo}"             # usuario con permisos de solo lectura y LOCK TABLES
mkdir -p "$DESTINO"
ARCHIVO="$DESTINO/inventi-$(date +%Y%m%d-%H%M).sql.gz"
export MYSQL_PWD="${MYSQL_PWD:?Define la variable MYSQL_PWD con la contraseña del usuario de respaldo}"
mysqldump --single-transaction --routines --triggers -u "$USUARIO" inventi | gzip > "$ARCHIVO"
find "$DESTINO" -name 'inventi-*.sql.gz' -mtime +30 -delete
echo "Respaldo creado: $ARCHIVO"
