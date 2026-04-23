# Analysts Train Platform

Тренажёр для аналитиков данных — REST API на Java + Javalin без Spring. Пользователи проходят задания трёх типов: тест с выбором ответа, поиск ошибок и открытый вопрос. За каждую попытку начисляются баллы, прогресс сохраняется по каждому тренажёру.

## Стек

- Java 21
- Javalin 6.3.0 — лёгкий HTTP-сервер
- PostgreSQL 16
- JOOQ 3.19 — SQL DSL
- Liquibase 4.29 — миграции БД
- JJWT 0.12 — JWT-аутентификация
- HikariCP — пул соединений
- Maven + Docker

## Быстрый старт

Самый простой способ — через Docker Compose, который поднимает и базу, и приложение:

```bash
docker-compose up --build
```

Сервис будет доступен на `http://localhost:8080`.

## Swagger UI

После запуска через Docker Compose интерактивная документация API доступна по адресу:

```
http://localhost:8080/swagger
```

Спецификация OpenAPI (JSON) — `http://localhost:8080/openapi`.

Для тестирования защищённых эндпоинтов нажмите **Authorize** в Swagger UI и введите JWT-токен, полученный при регистрации или входе.

## Локальный запуск

Если хочется запускать приложение отдельно от контейнера:

```bash
# 1. Поднять только базу данных
docker-compose up postgres

# 2. Собрать и запустить
mvn package -DskipTests
java -jar target/train-platform.jar
```

Переменные окружения (см. `.env.example`): `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `PORT`.

## API

### Аутентификация

| Метод | URL | Описание |
|-------|-----|----------|
| POST | `/api/auth/register` | Регистрация нового пользователя |
| POST | `/api/auth/login` | Вход, возвращает JWT-токен |

### Тренажёры

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/api/trainers` | Список всех тренажёров |
| GET | `/api/trainers/{id}` | Тренажёр со списком заданий |

### Задания (требуют `Authorization: Bearer <token>`)

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/api/tasks/{id}` | Получить задание |
| POST | `/api/tasks/{id}/submit` | Отправить ответ |

### Личный кабинет (требуют `Authorization: Bearer <token>`)

| Метод | URL | Описание |
|-------|-----|----------|
| GET | `/api/users/me` | Профиль и суммарная статистика |
| GET | `/api/users/me/progress` | Прогресс по каждому тренажёру |
| GET | `/api/users/me/attempts` | История всех попыток |

### Проверка состояния

```
GET /health  →  {"status":"ok"}
```

## Примеры запросов

```bash
# Регистрация
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"analyst1","email":"analyst1@example.com","password":"secret123"}'

# Вход
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"analyst1@example.com","password":"secret123"}'

# Ответ на тестовое задание
curl -X POST http://localhost:8080/api/tasks/b1000000-0000-0000-0000-000000000001/submit \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"selectedOptionIds":[1]}'

# Ответ на задание поиска ошибок
curl -X POST http://localhost:8080/api/tasks/b2000000-0000-0000-0000-000000000001/submit \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"identifiedErrorIds":[1,4]}'

# Открытый ответ
curl -X POST http://localhost:8080/api/tasks/b3000000-0000-0000-0000-000000000001/submit \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"answerText":"Для анализа оттока клиентов я бы начал с определения метрики оттока..."}'
```

## Начисление баллов

| Тип задания | Логика |
|-------------|--------|
| `TEST` — один ответ | 100% за верный, 0 за неверный |
| `TEST` — несколько ответов | Пропорционально числу верно выбранных вариантов |
| `ERROR_FINDING` | Пропорционально числу найденных ошибок |
| `OPEN` | 100% при ≥ 10 словах, 50% при < 10 словах |

## Архитектура

```
controller/  — HTTP-обработчики (Javalin)
service/     — бизнес-логика
repository/  — доступ к данным (JOOQ DSL)
model/       — сущности
dto/         — объекты запросов и ответов
config/      — конфигурация (env vars, HikariCP, Jackson)
security/    — JWT
exception/   — AppException + глобальная обработка ошибок
```

Миграции запускаются автоматически при старте через Liquibase. Changeset'ы хранятся в `src/main/resources/db/changelog/changes/`.
