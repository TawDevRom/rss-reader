# Агрегатор новостей — вариант 6

Учебный интеграционный проект на Java 25. Приложение загружает новости из RSS/Atom-лент, сохраняет их в PostgreSQL, показывает в JavaFX-клиенте, позволяет искать новости, отмечать прочитанные записи, добавлять источники и экспортировать данные в CSV.

## 1. Технологии

- Java 25;
- JavaFX 25.0.2 — настольный интерфейс;
- Spring Boot 3.5.x — REST API и планировщик;
- Spring Data JPA / Hibernate 6 — работа с БД;
- PostgreSQL 16;
- Flyway — миграция схемы;
- Maven — сборка;
- Docker / Docker Compose — локальный запуск серверной части и БД;
- JPMS — дескрипторы модулей `aggregator-core` и `aggregator-client`.

## 2. Архитектура

```text
news-aggregator/
├── aggregator-core/       общие DTO, RSS-парсер, исключения, аннотации
├── aggregator-server/     Spring Boot REST API, JPA, PostgreSQL, Flyway
├── aggregator-client/     JavaFX/FXML-клиент
├── Dockerfile
├── docker-compose.yml
└── railway.toml
```

Сервер и клиент разделены: JavaFX-клиент обращается к Spring Boot по HTTP. В контейнере запускаются только сервер и PostgreSQL; JavaFX-клиент запускается на компьютере пользователя.

## 3. Требования для запуска

- JDK 25 (проверьте командой `java -version`);
- Maven 3.9 или новее;
- Docker Desktop с Docker Compose — для самого простого запуска;
- для JavaFX на Linux нужны графические библиотеки GTK 3.20+.

## 4. Запуск через Docker Compose

Из корневой папки проекта выполните:

```bash
docker compose up --build
```

После успешного старта:

- REST API: `http://localhost:8080`;
- проверка сервера: `http://localhost:8080/actuator/health`;
- список новостей: `http://localhost:8080/api/news`;
- список источников: `http://localhost:8080/api/sources`.

Первый запуск собирает образ и может занять больше времени из-за загрузки Maven-зависимостей и Docker-образов. Для остановки: `docker compose down`. Чтобы удалить также данные БД: `docker compose down -v`.

## 5. Запуск без Docker

Сначала создайте PostgreSQL 16 и базу данных `newsdb`, пользователя `newsuser` и пароль `newspass`. Затем в корне проекта выполните:

```bash
mvn clean package
```

После сборки запустите сервер из корневой папки:

```bash
java -jar aggregator-server/target/news-aggregator-server.jar
```

Параметры БД можно переопределить переменными окружения:

```text
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/newsdb
SPRING_DATASOURCE_USERNAME=newsuser
SPRING_DATASOURCE_PASSWORD=newspass
PORT=8080
```

Flyway автоматически применит SQL-миграцию при старте. Hibernate работает в режиме `validate` и не создаёт/не меняет таблицы самостоятельно.

## 6. Запуск JavaFX-клиента

После сборки всех модулей из корня проекта командой `mvn clean install -DskipTests` и при работающем сервере выполните. FXML и CSS расположены в пакете `com/example/newsaggregator/client`, который открыт для `javafx.fxml` в `module-info.java`; приложение подключает CSS через `Class.getResource()`, поэтому ресурс корректно находится в именованном JPMS-модуле:

```bash
mvn -pl aggregator-client javafx:run
```

По умолчанию клиент обращается к `http://localhost:8080`. Для другого адреса задайте `NEWS_API_URL`, например:

```text
NEWS_API_URL=http://localhost:8080
```

В Windows CMD:

```cmd
set NEWS_API_URL=http://localhost:8080
mvn -pl aggregator-client javafx:run
```

В Windows PowerShell:

```powershell
$env:NEWS_API_URL="http://localhost:8080"
mvn -pl aggregator-client javafx:run
```

## 7. Что умеет приложение

1. Два RSS-источника добавляются при первом запуске: BBC World и Deutsche Welle World.
2. Кнопка «Обновить RSS» загружает все активные ленты параллельно.
3. Новые статьи сохраняются в PostgreSQL; повторные записи отсекаются по GUID.
4. Поиск выполняется по заголовку и описанию.
5. Можно включить фильтр «Только непрочитанные».
6. Можно добавить собственный RSS-источник в нижней панели.
7. «Открыть новость» открывает исходную публикацию в браузере.
8. «Отметить прочитанной» меняет статус записи в БД.
9. «Экспорт CSV» сохраняет список новостей в файл.
10. JavaFX-список группирует карточки по источникам и показывает заголовок, дату, краткое описание и миниатюру, если RSS содержит URL изображения; карточки плавно появляются при отрисовке.

## 8. REST API

| Метод | URL | Назначение |
|---|---|---|
| GET | `/api/news` | список новостей; параметры `query`, `sourceId`, `unreadOnly`, `limit` |
| GET | `/api/news/top` | 10 самых новых публикаций |
| GET | `/api/news/recently-read` | ID последних отмеченных прочитанными новостей |
| PATCH | `/api/news/{id}/read` | отметить новость прочитанной |
| GET | `/api/news/export.csv` | асинхронный экспорт CSV |
| GET | `/api/sources` | список источников |
| POST | `/api/sources` | добавить источник; JSON: `{"name":"Example","feedUrl":"https://example.org/rss.xml"}` |
| DELETE | `/api/sources/{id}` | удалить источник и его записи |
| POST | `/api/feeds/refresh` | ручное обновление всех лент |
| GET | `/api/feeds/status` | время последней успешной загрузки каждой ленты |
| GET | `/api/statistics/by-source` | количество статей по источникам |
| GET | `/actuator/health` | healthcheck приложения и БД |

Пример запроса на добавление RSS:

```bash
curl -X POST http://localhost:8080/api/sources \
  -H "Content-Type: application/json" \
  -d '{"name":"Example News","feedUrl":"https://example.org/rss.xml"}'
```

## 9. Где выполнены требования методички

| Требование | Реализация в проекте |
|---|---|
| Не менее 10 классов | Разделение на DTO, entity, repository, service, controller, config и client-классы |
| 5 разных коллекций `java.util` | `ArrayList`, `HashSet`, `HashMap`, `TreeSet`, `ArrayDeque`, `PriorityQueue`, `ConcurrentHashMap` |
| Не менее 3 сценариев многопоточности/асинхронности | параллельная загрузка RSS через `CompletableFuture`; периодический `@Scheduled` запуск; асинхронный CSV-экспорт; асинхронные HTTP-запросы JavaFX-клиента |
| Stream API: 5+ операций | `filter`, `map`, `distinct`, `sorted`, `limit`, `collect`, `groupingBy`, `counting`, `mapToInt` |
| Собственное исключение | `FeedParsingException`, `NewsValidationException`, `NewsNotFoundException`; централизованный `ApiExceptionHandler` |
| Рефлексия и пользовательская аннотация | `@NotBlankValue` и `ReflectiveValidator` |
| JPMS: не менее двух модулей | `aggregator-core/src/main/java/module-info.java`; `aggregator-client/src/main/java/module-info.java` |
| Работа с файлами | CSV экспорт создаётся через `Files.createTempFile` / `Files.writeString`; клиент сохраняет CSV через `Files.write` |
| Spring Boot REST, Hibernate, PostgreSQL | `controller`, `entity`, `repository`, `application.yml` |
| Dockerfile и Docker Compose | корневые `Dockerfile`, `docker-compose.yml` |
| Flyway | `V1__create_news_tables.sql` |
| Railway | `railway.toml`, порт `PORT`, readiness healthcheck |

## 10. Принцип обновления

`FeedAggregatorService` получает список активных источников, создаёт для каждой ленты задачу в `ExecutorService` и объединяет результаты через `CompletableFuture`. `FeedFetcher` скачивает текст ленты. `RssParser` извлекает элементы RSS/Atom регулярными выражениями. `NewsService` проверяет уникальность GUID и сохраняет статью. Ошибка одного источника не останавливает обработку остальных лент.

RSS-форматы у разных сайтов могут отличаться. В рамках учебного варианта парсер покрывает типичные RSS 2.0 и Atom-поля `item`, `entry`, `title`, `link`, `guid`, `id`, `description`, `summary`, `content`, `pubDate`, `published`, `updated`, `enclosure` и `media:content`. Если сайт изменит формат ленты, может потребоваться доработка регулярных выражений.

## 11. Матрица демонстрации

Для демонстрации преподавателю можно выполнить следующий сценарий:

1. Запустить PostgreSQL и сервер.
2. Открыть `/actuator/health`, показать статус `UP`.
3. Открыть `/api/sources`, показать RSS-источники.
4. Нажать «Обновить RSS» в JavaFX и дождаться результатов.
5. Показать карточки новостей с источником и датой.
6. Найти новость по слову через поле поиска.
7. Отметить одну новость прочитанной и включить фильтр непрочитанных.
8. Добавить ещё один RSS-источник.
9. Экспортировать новости в CSV и открыть файл.
10. Показать в исходном коде `CompletableFuture`, Stream API, коллекции, аннотацию и два `module-info.java`.

## 12. Совместимость HTTP API и CSV

- Для параметров Spring MVC (`query`, `sourceId`, `unreadOnly`, `limit`) заданы явные имена, а Maven Compiler Plugin включает `-parameters`. Это предотвращает HTTP 400 при запросах списка новостей на сборках без метаданных имён параметров.
- CSV записывается в UTF-8 с BOM и переводами строк CRLF; такой файл корректно определяется Microsoft Excel при обычном открытии. Разделитель столбцов — точка с запятой (`;`), подходящая для русской локали Excel.
- Если Excel всё равно отображает данные неверно, импортируйте файл через «Данные → Из текста/CSV» и выберите кодировку UTF-8 (65001) и разделитель «точка с запятой».

## 13. Ограничения учебной версии

- RSS парсится регулярными выражениями, как указано в варианте; такой способ не заменяет полноценный XML-парсер для любых произвольных XML-документов.
- Не все источники публикуют картинки в RSS, поэтому превью отображается только при наличии URL изображения.
- В учебном примере нет пользовательских учётных записей и ролей: этого нет в постановке варианта 6.
- Значения по умолчанию для PostgreSQL предназначены для локальной демонстрации. Перед публичным развёртыванием задайте собственные секреты и ограничьте доступ к API.

## 13. Развёртывание на Railway

Подробная инструкция находится в [`docs/RAILWAY_DEPLOY.md`](docs/RAILWAY_DEPLOY.md). В корне репозитория уже есть `Dockerfile` и `railway.toml`. Для Railway оставьте Root Directory пустым (корень репозитория), подключите репозиторий GitHub и добавьте PostgreSQL как отдельный сервис.

В сервисе приложения задайте переменные подключения к БД через ссылки на переменные сервиса PostgreSQL. Приложение принимает как `SPRING_DATASOURCE_*`, так и стандартные `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`. Railway автоматически задаёт `PORT`. После создания публичного домена проверьте `/actuator/health`: ожидается JSON со статусом `UP`.

**Важно:** конфигурация в репозитории подготовлена, но публичный Railway URL появится только после деплоя в аккаунте владельца. Текущий репозиторий сам по себе ещё не является опубликованным сервисом.

Материалы для сдачи: [`docs/presentation/presentation.html`](docs/presentation/presentation.html), [`docs/presentation/presentation.pdf`](docs/presentation/presentation.pdf), [`docs/RAILWAY_DEPLOY.md`](docs/RAILWAY_DEPLOY.md).
