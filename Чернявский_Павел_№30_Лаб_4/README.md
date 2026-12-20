# Лабораторная работа №4. Вариант 30 — «Игровой сервер с аккаунтами игроков» (PlayVerse)

REST-сервис на Java 17 + Spring Boot 3.4.4 с базой данных PostgreSQL. Реализован игровой сервер с учётом игровых миров, персонажей и игровых сессий, автоначислением опыта и ролевой моделью (Гость, Игрок, Модератор, Администратор).

## Структура папки

- `pom.xml` — Maven-проект (зависимости: Spring Web, Validation, Data JPA, Actuator, Springdoc OpenAPI/Swagger UI, PostgreSQL, jBCrypt).
- `src/main/java/ru/student/variant30/playverse/` — исходный код приложения (контроллеры, сервисы, сущности, репозитории, DTO, исключения, безопасность).
- `src/main/resources/schema.sql` — идемпотентная схема БД PostgreSQL (7 таблиц, `CREATE TABLE IF NOT EXISTS`).
- `src/main/resources/data.sql` — стартовые данные (`ON CONFLICT DO NOTHING`, включая администратора).
- `src/main/resources/application.properties` — настройки подключения к БД, инициализация SQL, actuator.
- `Dockerfile` — многоэтапная сборка для Railway (multi-stage Docker).
- `.dockerignore` — исключения для сборки образа.
- `render.yaml` — альтернативный конфиг для Render (на Railway не используется).
- `openapi.yaml` — спецификация всех эндпоинтов, кодов ошибок и схем данных (OpenAPI 3.0).
- `20 - 14 - Игровой сервер с аккаунтами игроков.docx` — ТЗ лабораторной работы.
- `ТРПО - Лабораторные работы().docx` — задание лабораторной работы.

В папке **нет** сгенерированного кода и папок вида `generated/`. Весь код написан вручную под ТЗ.

## Технологии

- Java 17
- Spring Boot 3.4.4 (Spring Web, Spring Data JPA, Spring Validation, Actuator)
- PostgreSQL 18 (через JDBC-драйвер)
- jBCrypt (хэширование паролей)
- Maven
- Docker (многоэтапная сборка), Railway, Springdoc OpenAPI (Swagger UI)

## База данных

Перед запуском создайте пользователя и базу в PostgreSQL:

```sql
CREATE USER playverse WITH PASSWORD 'playverse' SUPERUSER;
CREATE DATABASE playverse OWNER playverse;
```

Подключение задаётся в `application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/playverse
spring.datasource.username=playverse
spring.datasource.password=playverse
```

При старте выполняются `schema.sql` (создание таблиц) и `data.sql` (заполнение справочников и тестовыми данными). `spring.jpa.hibernate.ddl-auto=none` — структура не пересоздаётся Hibernate.

Тестовые аккаунты (пароли указаны для проверки):

| Email | Роль | Пароль |
|-------|------|--------|
| admin@playverse.example | ADMIN | Admin123! |
| mod@playverse.example | MODERATOR | Mod123! |
| player1@playverse.example | USER | Player123! |
| player2@playverse.example | USER | Player123! |

## Запуск

Из папки `Чернявский_Павел_№30_Лаб_4`:

```bash
mvn spring-boot:run
```

Приложение стартует на `http://localhost:8080`. Базовый путь API — `/api/v1`.

Сборка:
```bash
mvn clean package
```

## API (базовый путь /api/v1)

Все ответы имеют вид `{ "data": ... }` при успехе и `{ "error": { "code", "message", "details" } }` при ошибке. Защищённые методы требуют заголовок `X-User-Id` (UUID авторизованной учётной записи).

### Аутентификация (доступно Гостю)
- `POST /api/v1/auth/register` — регистрация (`email`, `password`, `fullName`). Ответ 201: `{ accountId, email }`.
- `POST /api/v1/auth/confirm-email` — подтверждение email (`email`). Ответ 200: `{ emailConfirmed: true }`.
- `POST /api/v1/auth/login` — вход (`email`, `password`). Требует подтверждённого email и не заблокированной учётки. Возвращает `id`, `email`, `fullName`, `role`.
- `POST /api/v1/auth/password-reset` — сброс пароля (`email`, `newPassword`).
- `POST /api/v1/auth/logout` — выход (заголовок `X-User-Id`).
- `GET /api/v1/account` — профиль своей учётной записи (заголовок `X-User-Id`).

### Справочники статусов
- `GET /api/v1/statuses/worlds` — все (без заголовка).
- `GET /api/v1/statuses/characters` — нужна авторизация.
- `GET /api/v1/statuses/sessions` — нужна авторизация.

### Игровые миры
- `GET /api/v1/worlds` — список миров с `onlinePlayersCount` (все).
- `GET /api/v1/worlds/{id}` — один мир.
- `POST /api/v1/worlds` — создать мир (ADMIN). Тело: `name`, `region`, `capacity`, `accessType` (FREE/PREMIUM), `expMultiplier`, `statusCode`.
- `PATCH /api/v1/worlds/{id}` — редактировать мир (ADMIN).
- `PATCH /api/v1/worlds/{id}/status` — сменить статус мира (MODERATOR/ADMIN). Тело: `{ "statusCode": "MAINTENANCE" }`.
- `DELETE /api/v1/worlds/{id}` — удалить мир (ADMIN). 409, если в мире есть персонажи.

### Персонажи
- `GET /api/v1/characters?worldId=&statusCode=` — список (Игрок — свои, MODERATOR/ADMIN — все).
- `GET /api/v1/characters/{id}` — один персонаж.
- `POST /api/v1/characters` — создать персонажа (USER). Тело: `worldId`, `nickname`, `className`.
- `PATCH /api/v1/characters/{id}` — редактировать/заблокировать (MODERATOR/ADMIN).
- `DELETE /api/v1/characters/{id}` — удалить (USER свой, ADMIN любой). 409, если есть активная сессия.

### Игровые сессии
- `POST /api/v1/sessions` — начать сессию (USER). Тело: `characterId`.
- `POST /api/v1/sessions/{id}/finish` — завершить сессию (USER). Начисляет `earnedExp = round(minutes × expMultiplier)`, обновляет опыт и уровень (`level = 1 + floor(exp/1000)`).
- `GET /api/v1/sessions` — список (USER — свои, MODERATOR/ADMIN — все).
- `GET /api/v1/sessions/{id}` — одна сессия.
- `PATCH /api/v1/sessions/{id}` — прервать сессию / скорректировать опыт (MODERATOR/ADMIN).
- `DELETE /api/v1/sessions/{id}` — удалить сессию (ADMIN).

### Управление учётными записями
- `GET /api/v1/users` — список игроков (MODERATOR/ADMIN).
- `GET /api/v1/users/{id}` — один игрок (MODERATOR/ADMIN).
- `PATCH /api/v1/users/{id}` — смена `fullName` / блокировка (MODERATOR/ADMIN).
- `GET /api/v1/moderators` — список модераторов (ADMIN).
- `GET /api/v1/moderators/{id}` — один модератор (ADMIN).
- `POST /api/v1/moderators` — создать модератора (ADMIN). Тело: `email`, `password`, `fullName`.
- `PATCH /api/v1/moderators/{id}` — редактировать/заблокировать модератора (ADMIN).

## Проверка в Postman

Ниже готовые запросы. Базовый URL: `http://localhost:8080/api/v1`. Все запросы с телом — заголовок `Content-Type: application/json`.

### 1. Регистрация нового игрока
```
POST /auth/register
Body:
{
  "email": "tester@playverse.example",
  "password": "Tester123!",
  "fullName": "Tester One"
}
```
Ожидаемый ответ: `201 Created`, `{ "data": { "accountId": "...", "email": "tester@playverse.example" } }`.

### 2. Подтверждение email
```
POST /auth/confirm-email
Body:
{
  "email": "tester@playverse.example"
}
```
Ожидаемый ответ: `200 OK`, `{ "data": { "emailConfirmed": true } }`.

### 3. Вход (получить X-User-Id)
```
POST /auth/login
Body:
{
  "email": "tester@playverse.example",
  "password": "Tester123!"
}
```
Ожидаемый ответ: `200 OK`, `{ "data": { "id": "...", "email": "...", "fullName": "...", "role": "USER" } }`.  
Скопируйте `id` из ответа — он понадобится для заголовка `X-User-Id` в дальнейших запросах.

### 4. Список миров (публичный, без заголовка)
```
GET /worlds
```
Ожидаемый ответ: `200 OK`, массив миров с полем `onlinePlayersCount`.

### 5. Создание персонажа (нужен X-User-Id)
```
POST /characters
Headers: X-User-Id: <id из логина>
Body:
{
  "worldId": "11111111-1111-4111-8111-111111111101",
  "nickname": "TestHero",
  "className": "Маг"
}
```
Ожидаемый ответ: `201 Created`, персонаж с `level: 1`, `experience: 0`, `statusCode: "ACTIVE"`.

### 6. Начало сессии
```
POST /sessions
Headers: X-User-Id: <id>, Content-Type: application/json
Body:
{
  "characterId": "<id персонажа из п.5>"
}
```
Ожидаемый ответ: `201 Created`, активная сессия (`statusCode: "ACTIVE"`).

### 7. Завершение сессии с начислением опыта
```
POST /sessions/<id сессии из п.6>/finish
Headers: X-User-Id: <id>
```
Ожидаемый ответ: `200 OK`, `{ "data": { "durationMinutes": N, "earnedExp": N, "level": N } }`.

### 8. Модератор: смена статуса мира
```
PATCH /worlds/11111111-1111-4111-8111-111111111103/status
Headers: X-User-Id: <id модератора>, Content-Type: application/json
Body:
{
  "statusCode": "ACTIVE"
}
```
(Войти как `mod@playverse.example` / `Mod123!`.)

### 9. Администратор: создание нового мира
```
POST /worlds
Headers: X-User-Id: <id администратора>, Content-Type: application/json
Body:
{
  "name": "Новый мир",
  "region": "RU",
  "capacity": 100,
  "accessType": "FREE",
  "expMultiplier": 1.0,
  "statusCode": "ACTIVE"
}
```
(Войти как `admin@playverse.example` / `Admin123!`.)

## Проверка кодов ошибок

Попробуйте следующие сценарии для проверки обработки ошибок:
- Повторная регистрация с тем же email → `409 EMAIL_ALREADY_EXISTS`.
- Вход с неверным паролем → `401 INVALID_CREDENTIALS`.
- Вход без подтверждения email → `403 EMAIL_NOT_CONFIRMED`.
- Защищённый запрос без заголовка `X-User-Id` → `401 UNAUTHORIZED`.
- Игрок пытается сменить статус мира → `403 FORBIDDEN`.
- Удаление мира, в котором есть персонажи → `409 CONFLICT`.
- Слабый пароль (без цифры или короче 8 символов) → `400 VALIDATION_ERROR`.

## Учётные данные администратора (для отчёта по ЛР4)

Администратор создаётся автоматически из `data.sql`:

| Email | Роль | Пароль |
|-------|------|--------|
| admin@playverse.example | ADMIN | Admin123! |

Логин/пароль зафиксированы в `data.sql` и применяются при каждом старте (идемпотентно через `ON CONFLICT DO NOTHING`).

## Деплой на Railway (Docker)

Проект развёрнут на Railway.com: https://variant30-java-production.up.railway.app
(API: https://variant30-java-production.up.railway.app/api/v1).
Railway собирает Docker-образ
(Dockerfile), запускает контейнер и предоставляет публичный URL.
Платформа задаёт порт в `PORT`, приложение слушает его
(по умолчанию 8080). Для базы используется PostgreSQL в Railway;
в переменных окружения сервиса заданы `SPRING_DATASOURCE_URL`
(JDBC URL), `SPRING_DATASOURCE_USERNAME` и `SPRING_DATASOURCE_PASSWORD`.

### Переменные окружения

- `PORT` — порт контейнера (Railway задаёт сам).
- `SPRING_DATASOURCE_URL` — JDBC-URL базы PostgreSQL.
- `SPRING_DATASOURCE_USERNAME` — пользователь БД.
- `SPRING_DATASOURCE_PASSWORD` — пароль БД.
- `SPRING_DATASOURCE_DRIVER_CLASS_NAME` — `org.postgresql.Driver`.

### Health-check
Добавлен `spring-boot-starter-actuator`. Эндпоинт health доступен без авторизации:

```
GET /actuator/health
```

Настроено в `application.properties`:
- `management.endpoints.web.exposure.include=health`
- `management.endpoint.health.show-details=always`

Railway использует `/actuator/health` как health-check.

### Локальная сборка и запуск через Docker
```bash
# из папки Чернявский_Павел_№30_Лаб_4
docker build -t playverse .
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/playverse \
  -e SPRING_DATASOURCE_USERNAME=playverse \
  -e SPRING_DATASOURCE_PASSWORD=playverse \
  playverse
```

Приложение стартует на `http://localhost:8080`. Базовый путь API — `/api/v1`.

### render.yaml (альтернатива для Render)

Файл `render.yaml` содержит конфигурацию для Render (веб-сервис
`playverse` и база `playverse-db`, health-check `/actuator/health`).
Для Railway он не используется: развёртывание выполняется через
Dockerfile и переменные окружения Railway.

## Swagger UI (интерактивная документация)

Добавлен `springdoc-openapi-starter-webmvc-ui` 2.8.14 (совместим с
Spring Boot 3.4.4; версии 2.8.15+ ломаются на 3.4.4 из-за ошибки в
Spring Framework). Класс `OpenApiConfig` задаёт заголовок и серверы
(Railway + localhost).

Открыть в браузере:
- интерактивная документация: `/swagger-ui/index.html`;
- спецификация JSON: `/v3/api-docs`;
- спецификация YAML: `/v3/api-docs.yaml`.

Публичный адрес на Railway:
https://variant30-java-production.up.railway.app/swagger-ui/index.html

Подробная статическая спецификация — `openapi.yaml`
(OpenAPI 3.0.3, сервер Railway).

## Запуск тестов

```bash
mvn test
```

## Примечание по отчёту

В отчёт по лабораторной работе вставьте ссылку на публичный репозиторий с этим проектом (GitHub/GitLab) и скриншоты ответов Postman для ключевых сценариев (регистрация, вход, создание персонажа, начало/завершение сессии, смена статуса мира модератором).
