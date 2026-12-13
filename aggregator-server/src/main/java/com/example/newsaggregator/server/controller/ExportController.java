package com.example.newsaggregator.server.controller;

import com.example.newsaggregator.server.service.NewsExportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/news")
public class ExportController {
    private final NewsExportService exportService;
    public ExportController(NewsExportService exportService) { this.exportService = exportService; }

    /** Асинхронная генерация и чтение CSV-файла. */
    @GetMapping(value = "/export.csv", produces = "text/csv")
    public CompletableFuture<ResponseEntity<byte[]>> export() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path file = exportService.exportCsv();
                byte[] bytes = Files.readAllBytes(file);
                Files.deleteIfExists(file);
                return ResponseEntity.ok()
                        .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"news.csv\"")
                        .body(bytes);
            } catch (Exception exception) {
                throw new IllegalStateException("Не удалось экспортировать новости", exception);
            }
        });
    }
}
