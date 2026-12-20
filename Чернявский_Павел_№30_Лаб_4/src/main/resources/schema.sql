-- PlayVerse database schema (PostgreSQL)
-- Лабораторная работа №4, вариант 30.
-- Идемпотентный запуск: CREATE TABLE IF NOT EXISTS, safe для spring.sql.init.mode=always.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Справочники статусов
CREATE TABLE IF NOT EXISTS world_statuses (
    code        varchar(32)  NOT NULL PRIMARY KEY,
    title       varchar(100) NOT NULL UNIQUE,
    sort_order  smallint     NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS character_statuses (
    code        varchar(32)  NOT NULL PRIMARY KEY,
    title       varchar(100) NOT NULL UNIQUE,
    sort_order  smallint     NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS session_statuses (
    code        varchar(32)  NOT NULL PRIMARY KEY,
    title       varchar(100) NOT NULL UNIQUE,
    sort_order  smallint     NOT NULL UNIQUE
);

-- Игровые миры
CREATE TABLE IF NOT EXISTS game_worlds (
    id            uuid         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    name          varchar(100) NOT NULL UNIQUE,
    region        varchar(50)  NOT NULL,
    capacity      integer      NOT NULL CHECK (capacity > 0),
    access_type   varchar(16)  NOT NULL CHECK (access_type IN ('FREE', 'PREMIUM')),
    exp_multiplier numeric(4,2) NOT NULL CHECK (exp_multiplier > 0),
    status_code   varchar(32)  NOT NULL REFERENCES world_statuses(code),
    created_at    timestamptz  NOT NULL DEFAULT now(),
    updated_at    timestamptz  NOT NULL DEFAULT now()
);

-- Учётные записи
CREATE TABLE IF NOT EXISTS accounts (
    id             uuid         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    email          varchar(320) NOT NULL UNIQUE,
    password_hash  text         NOT NULL,
    full_name      varchar(200) NOT NULL,
    role           varchar(16)  NOT NULL CHECK (role IN ('USER', 'MODERATOR', 'ADMIN')),
    email_confirmed boolean     NOT NULL DEFAULT false,
    is_logged_in   boolean      NOT NULL DEFAULT false,
    is_blocked     boolean      NOT NULL DEFAULT false,
    created_at     timestamptz  NOT NULL DEFAULT now(),
    updated_at     timestamptz  NOT NULL DEFAULT now()
);

-- Персонажи
CREATE TABLE IF NOT EXISTS characters (
    id           uuid         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    user_id      uuid         NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    world_id     uuid         NOT NULL REFERENCES game_worlds(id) ON DELETE RESTRICT,
    nickname     varchar(50)  NOT NULL UNIQUE,
    class_name   varchar(50)  NOT NULL,
    level        integer      NOT NULL DEFAULT 1 CHECK (level >= 1),
    experience   integer      NOT NULL DEFAULT 0 CHECK (experience >= 0),
    status_code  varchar(32)  NOT NULL REFERENCES character_statuses(code),
    created_at   timestamptz  NOT NULL DEFAULT now(),
    updated_at   timestamptz  NOT NULL DEFAULT now()
);

-- Игровые сессии
CREATE TABLE IF NOT EXISTS game_sessions (
    id             uuid         NOT NULL DEFAULT gen_random_uuid() PRIMARY KEY,
    user_id        uuid         NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    character_id   uuid         NOT NULL REFERENCES characters(id) ON DELETE CASCADE,
    world_id       uuid         NOT NULL REFERENCES game_worlds(id) ON DELETE RESTRICT,
    started_at     timestamptz  NOT NULL,
    ended_at       timestamptz,
    duration_minutes integer    CHECK (duration_minutes >= 0),
    earned_exp     integer      CHECK (earned_exp >= 0),
    status_code    varchar(32)  NOT NULL REFERENCES session_statuses(code),
    created_at     timestamptz  NOT NULL DEFAULT now(),
    updated_at     timestamptz  NOT NULL DEFAULT now()
);

-- updated_at поддерживается на уровне приложения (сервис проставляет текущее время при создании/обновлении).
