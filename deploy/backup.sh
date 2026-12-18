#!/usr/bin/env bash
# ============================================================
# web-shop 数据库备份脚本（在服务器上运行，可由 cron 每日调用）
# 用法：bash deploy/backup.sh
# 输出：项目根目录 backups/web_shop-<时间戳>.sql.gz，保留 7 天
# ============================================================
set -euo pipefail

APP_DIR="$(cd "$(dirname "$0")/.." && pwd)"
BACKUP_DIR="${1:-$APP_DIR/backups}"
KEEP_DAYS=7
STAMP="$(date +%Y%m%d-%H%M%S)"
OUT="$BACKUP_DIR/web_shop-$STAMP.sql.gz"

mkdir -p "$BACKUP_DIR"

# 读取 .env 里的数据库口令
set -a
. "$APP_DIR/.env"
set +a

# 通过容器内 mysqldump 导出整库（--single-transaction 不锁表）
docker exec -e MYSQL_PWD="$MYSQL_ROOT_PASSWORD" web-shop-db \
    mysqldump -uroot --single-transaction --routines --databases "$DB_NAME" \
    | gzip > "$OUT"

echo "[$(date '+%F %T')] backup ok -> $OUT ($(du -h "$OUT" | cut -f1))"

# 清理超过保留期的旧备份
find "$BACKUP_DIR" -name 'web_shop-*.sql.gz' -mtime +"$KEEP_DAYS" -delete
