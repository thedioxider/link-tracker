# LinkTracker

LinkTracker — Telegram-бот, который отслеживает изменения на веб-страницах (GitHub, StackOverflow и др.) и оперативно информирует пользователя о них.

Полезную для разработки проекта информацию вы можете найти в файле [HELP.md](./HELP.md).

## Архитектура

- **Bot** (порт 8080) — Telegram-бот, взаимодействие с пользователем
- **Scrapper** (порт 8081) — мониторинг ссылок (GitHub, StackOverflow), отправка обновлений боту

Сервисы общаются по REST или gRPC (настраивается через переменную `APP_TRANSPORT`).

### gRPC

При `APP_TRANSPORT=grpc` сервисы используют gRPC вместо REST для межсервисного взаимодействия:

- **Bot** слушает gRPC на порту `9090` (приём обновлений от Scrapper)
- **Scrapper** слушает gRPC на порту `9091` (управление чатами и ссылками)

По умолчанию (`APP_TRANSPORT=rest`) используется REST. В `docker-compose.yaml` настроен gRPC.

## Настройка

Создайте файлы `.env`:

**`.env` (корень проекта):**

```properties
POSTGRES_DB=linktracker
POSTGRES_USER=linktracker
POSTGRES_PASSWORD=linktracker
```

**`bot/.env`:**

```properties
APP_TELEGRAM_TOKEN=<токен от @BotFather>
```

**`scrapper/.env`:**

```properties
GITHUB_TOKEN=<GitHub Personal Access Token>
STACKOVERFLOW_KEY=<StackExchange API key>
STACKOVERFLOW_ACCESS_KEY=<StackExchange access key>
```

## Запуск

```shell
docker compose up --build
```

PostgreSQL запускается автоматически через Docker Compose. Миграции выполняются при старте каждого сервиса (Liquibase).

### Выбор способа работы с БД

Переменная `ACCESS_TYPE` (по умолчанию `SQL`):
- `SQL` — JdbcClient (raw SQL)
- `ORM` — JPA/Hibernate

После запуска всех сервисов вы должны увидеть лог о том, что бот запущен и слушает обновления.

## Сборка и тесты

```shell
# Полная сборка с тестами и проверками качества
./mvnw clean verify

# Форматирование кода
./mvnw spotless:apply
```

Требования: JDK 25, Maven 3.9+, Docker (для Testcontainers в тестах).

## Команды бота

|       Команда       |                   Описание                    |
|---------------------|-----------------------------------------------|
| `/start`            | Зарегистрироваться и начать работу            |
| `/help`             | Показать доступные команды                    |
| `/track`            | Добавить ссылку для отслеживания (диалог)     |
| `/untrack <ссылка>` | Прекратить отслеживание ссылки                |
| `/list [теги]`      | Показать отслеживаемые ссылки (с фильтрацией) |
| `/cancel`           | Отменить текущий диалог                       |
| `/info`             | Информация о проекте                          |

Нераспознанные команды вернут сообщение об ошибке.
