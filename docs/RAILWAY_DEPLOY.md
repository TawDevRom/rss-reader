# Развёртывание News Aggregator на Railway

Документ описывает фактическую конфигурацию проекта из корня репозитория. JavaFX-клиент остаётся настольным приложением; на Railway публикуется только Spring Boot API.

## 1. Подготовить GitHub-репозиторий

1. Создайте новый репозиторий GitHub.
2. Загрузите в него всё содержимое папки `news-aggregator-project`, включая корневые `pom.xml`, `Dockerfile`, `railway.toml`, папки `aggregator-core` и `aggregator-server`.
3. Не загружайте пароли, `.env` или локальные файлы IDE.
4. В Railway создайте проект и выберите Deploy from GitHub Repo.
5. Для сервиса приложения оставьте Root Directory пустым (корень репозитория). Dockerfile находится в корне и собирает серверный модуль из многомодульного Maven-проекта.

## 2. Добавить PostgreSQL

На рабочем пространстве Railway добавьте PostgreSQL через New → Database → PostgreSQL. Назовите сервис `Postgres` (или запомните его фактическое имя). Railway предоставляет `PGHOST`, `PGPORT`, `PGUSER`, `PGPASSWORD`, `PGDATABASE` и `DATABASE_URL`.

## 3. Настроить переменные сервиса приложения

В сервисе Spring Boot → Variables добавьте следующие переменные (если сервис БД назван `Postgres`):

```text
SPRING_DATASOURCE_URL=jdbc:postgresql://${{Postgres.PGHOST}}:${{Postgres.PGPORT}}/${{Postgres.PGDATABASE}}
SPRING_DATASOURCE_USERNAME=${{Postgres.PGUSER}}
SPRING_DATASOURCE_PASSWORD=${{Postgres.PGPASSWORD}}
APP_REFRESH_INITIAL_DELAY_MS=60000
APP_REFRESH_INTERVAL_MS=300000
```

Если вы назвали сервис базы иначе, замените `Postgres` на его фактическое имя в выражениях-ссылках. Не задавайте пароль в исходном коде и не публикуйте его в репозитории. `PORT` Railway назначает автоматически; приложение читает его через `server.port: ${PORT:8080}`.

В `application.yml` также предусмотрен резервный вариант со стандартными переменными `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER` и `PGPASSWORD`.

## 4. Настройки сборки и healthcheck

Корневой `railway.toml` уже содержит:

```toml
[build]
builder = "DOCKERFILE"
dockerfilePath = "Dockerfile"

[deploy]
healthcheckPath = "/actuator/health/readiness"
healthcheckTimeout = 120
restartPolicyType = "ON_FAILURE"
restartPolicyMaxRetries = 5
```

Readiness endpoint настроен в Spring Boot Actuator и включает состояние готовности и проверку подключения к БД. Основной endpoint `/actuator/health` также должен возвращать `{"status":"UP"}` при исправной работе приложения и БД.

## 5. Выпустить публичный домен и проверить

1. Дождитесь статуса успешного Deployment.
2. В Settings → Networking создайте публичный домен для сервиса приложения.
3. Откройте в браузере `https://ВАШ-ДОМЕН/actuator/health`.
4. Убедитесь, что ответ содержит `"status":"UP"`.
5. Дополнительно проверьте `https://ВАШ-ДОМЕН/api/sources` и `https://ВАШ-ДОМЕН/api/news`.
6. Вставьте фактический домен в презентацию и отчёт.

**Поле для ссылки после публикации:** `https://________________.up.railway.app/actuator/health`

## 6. Важные замечания

- Настоящий публичный URL нельзя сформировать локально: его выдаёт Railway после создания сервиса и домена.
- Конфигурационные файлы подготовлены, но статус `UP` подтверждается только после реального деплоя и проверки по выданному домену.
- Приложение учебное и не содержит аутентификации. Не используйте публичный экземпляр для хранения приватных данных; публичные API-маршруты позволяют добавлять и удалять RSS-источники.
- Локальная конфигурация Docker Compose использует PostgreSQL 16 (`postgres:16-alpine`). При создании Railway database проверьте major version PostgreSQL и выберите 16, если требуется строгое соответствие заданию.

## Официальная документация

- Railway: [Deploy services](https://docs.railway.com/services)
- Railway: [Dockerfiles](https://docs.railway.com/builds/dockerfiles)
- Railway: [Config as Code](https://docs.railway.com/config-as-code)
- Railway: [PostgreSQL](https://docs.railway.com/databases/postgresql)
