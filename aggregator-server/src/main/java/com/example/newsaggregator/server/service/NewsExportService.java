package com.example.newsaggregator.server.service;

import com.example.newsaggregator.core.dto.ArticleDto;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

@Service
public class NewsExportService {
    private final NewsService newsService;
    public NewsExportService(NewsService newsService) { this.newsService = newsService; }

    /** Создаёт CSV-файл на диске; вызывается асинхронно из REST-контроллера. */
    public Path exportCsv() throws IOException {
        Path file = Files.createTempFile("news-aggregator-", ".csv");
        StringBuilder csv = new StringBuilder("\uFEFFid;title;source;publishedAt;link;read\r\n");
        for (ArticleDto article : newsService.allForExport()) {
            csv.append(article.id()).append(';')
                    .append(escape(article.title())).append(';')
                    .append(escape(article.sourceName())).append(';')
                    .append(article.publishedAt() == null ? Instant.EPOCH : article.publishedAt()).append(';')
                    .append(escape(article.link())).append(';')
                    .append(article.read()).append("\r\n");
        }
        Files.writeString(file, csv, StandardCharsets.UTF_8);
        return file;
    }

    private String escape(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"").replace("\r", " ").replace("\n", " ") + "\"";
    }
}
