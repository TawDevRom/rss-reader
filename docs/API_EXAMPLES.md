# Примеры API

Получить новости:

```http
GET /api/news?limit=50
```

Поиск:

```http
GET /api/news?query=science&unreadOnly=true
```

Добавить RSS-источник:

```http
POST /api/sources
Content-Type: application/json

{
  "name": "Example News",
  "feedUrl": "https://example.org/rss.xml"
}
```

Запустить загрузку:

```http
POST /api/feeds/refresh
```

Отметить статью прочитанной:

```http
PATCH /api/news/12/read
```

Экспорт:

```http
GET /api/news/export.csv
```
