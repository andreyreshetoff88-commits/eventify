# Eventify

Проект для управления событиями с использованием Spring Boot и PostgreSQL.

## Стек технологий

- **Java 21**
- **Spring Boot 3.4.1**
- **Spring Security** + JWT
- **Spring Data JPA** (Hibernate)
- **PostgreSQL** (через Docker)
- **Flyway** (миграции БД)
- **Maven** (сборка)
- **Lombok**
- **Swagger/OpenAPI** (документация API)
- **Docker / Docker Compose** (контейнеризация)

## API документация

После запуска приложения Swagger UI доступен по адресу:

http://localhost:8080/swagger-ui.html

## Быстрый старт

### Требования

- Docker Desktop
- Порт 8080 и 5432 свободны

### Запуск

1. Клонировать репозиторий:

```bash
git clone <your-repo-url>
cd eventify-template
```

2. Запустить все сервисы:

```bash
docker-compose up -d
```

3. Проверить работу:

Swagger UI: http://localhost:8080/swagger-ui.html

API: http://localhost:8080

## Остановка

```bash
docker-compose down
```

## Полная очистка (с удалением БД)

```bash
docker-compose down -v
```
## Администратор

| Поле | Значение |
|------|----------|
| Email | `admin@example.com` |
| Пароль | `admin` |

## Тестирование

```bash
mvn test -Dtest="*Test"
```

## Структура проекта
```
eventify-template/
├── domain/                 # Сущности, репозитории, сервисы (интерфейсы)
├── persistence/            # Реализация репозиториев, миграции Flyway
├── web/                    # Контроллеры, DTO, мапперы, Security
├── docker-compose.yml      # Docker Compose конфигурация
├── Dockerfile              # Docker образ бэкенда
└── README.md
```

## Основные эндпоинты

| Метод | Путь | Описание | Доступ |
|-------|------|----------|--------|
| POST | `/auth/register` | Регистрация | Все |
| POST | `/auth/login` | Вход | Все |
| GET | `/events` | Список мероприятий | USER/ADMIN |
| GET | `/events/{id}` | Мероприятие по ID | USER/ADMIN |
| POST | `/bookings` | Создать бронирование | USER |
| GET | `/bookings` | Мои бронирования | USER |
| GET | `/bookings/{id}` | Бронирование по ID | USER (свой) |
| PUT | `/bookings/{id}` | Обновить бронирование | USER (свой) |
| DELETE | `/bookings/{id}` | Отменить бронирование | USER (свой) |
| GET | `/user/notifications` | Настройки уведомлений | USER |
| PUT | `/user/notifications` | Обновить настройки | USER |
| DELETE | `/user/notifications` | Сбросить настройки | USER |
| POST | `/admin/events` | Создать мероприятие | ADMIN |
| PUT | `/admin/events/{id}` | Обновить мероприятие | ADMIN |
| DELETE | `/admin/events/{id}` | Удалить мероприятие | ADMIN |
| GET | `/admin/bookings` | Все бронирования | ADMIN |
| PUT | `/admin/bookings/{id}/confirm` | Подтвердить бронь | ADMIN |
| DELETE | `/admin/bookings/{id}` | Удалить бронь | ADMIN |


## Запуск базы данных (отдельно)

Если нужно запустить только PostgreSQL:

```bash
docker-compose up -d postgres
```

Параметры подключения:

Хост: localhost

Порт: 5432

База данных: eventify_db

Пользователь: postgres

Пароль: postgres

## Подключение к БД через psql:

```bash
docker exec -it eventify-postgres psql -U postgres -d eventify_db
```

## Просмотр логов БД:

```bash
docker-compose logs postgres
```


---

## 🔄 Что нужно сделать:

1. **Скопировать** содержимое выше
2. **Заменить** старый `README.md` в корне проекта
3. **Закоммитить**:
```bash
git add README.md
git commit -m "docs: update README with full project documentation"
git push origin feature/openapi-compliance