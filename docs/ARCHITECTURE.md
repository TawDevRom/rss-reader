# Архитектура агрегатора

## Поток данных

```text
RSS / Atom источники
       |
       v
FeedFetcher (HTTP I/O)
       |
       v
RssParser (Regex)
       |
       v
FeedAggregatorService -- CompletableFuture / ExecutorService
       |
       v
NewsService --> NewsArticleRepository --> PostgreSQL
       |
       v
REST API (Spring Boot)
       |
       v
JavaFX-клиент (HttpClient.sendAsync)
```

## Слои

- **core** — не зависит от Spring и JavaFX; содержит DTO, RSS-модели, регулярный парсер, исключения и отражательную валидацию.
- **server/entity** — JPA-сущности источника и статьи.
- **server/repository** — Spring Data интерфейсы доступа к PostgreSQL.
- **server/service** — импорт RSS, дедупликация, поиск, отметка прочтения, статистика и экспорт.
- **server/controller** — REST API.
- **client** — JavaFX FXML-интерфейс, HTTP-запросы выполняются асинхронно, чтобы не блокировать UI thread.

## Конкурентные сценарии

1. RSS-источники загружаются параллельно в `FeedAggregatorService`.
2. `FeedRefreshScheduler` периодически инициирует обновление в фоне.
3. `ExportController` формирует CSV через `CompletableFuture.supplyAsync`.
4. JavaFX-клиент использует `HttpClient.sendAsync` и обновляет элементы интерфейса через `Platform.runLater`.
