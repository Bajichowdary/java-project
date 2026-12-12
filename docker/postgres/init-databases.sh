#!/bin/sh
set -eu

psql --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" <<SQL
CREATE DATABASE account_db OWNER "$POSTGRES_USER";
CREATE DATABASE transaction_db OWNER "$POSTGRES_USER";
CREATE DATABASE budget_db OWNER "$POSTGRES_USER";
SQL
