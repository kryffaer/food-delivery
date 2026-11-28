#!/bin/sh
set -eu

cd /home/kiseleva
umask 077
if [ ! -s .env ]; then
    db_password=$(od -An -N32 -tx1 /dev/urandom | tr -d '[:space:]')
    printf 'FOOD_DELIVERY_IMAGE=food-delivery-apps:kiseleva\nFOOD_DELIVERY_DB_PASSWORD=%s\n' "$db_password" > .env
fi

compose() {
    docker compose --parallel 1 -p kiseleva-food-delivery -f docker-compose.yml -f compose.server.yml "$@"
}

compose config --quiet
docker image inspect food-delivery-apps:kiseleva >/dev/null
compose pull --policy missing identity-db redis kafka app-secrets gateway
compose up -d --no-build --wait --wait-timeout 600
compose ps
