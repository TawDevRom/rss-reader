package com.example.newsaggregator.server.service;

import com.example.newsaggregator.core.exception.FeedParsingException;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Component
public class FeedFetcher {
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public String fetch(String feedUrl) {
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(feedUrl))
                    .timeout(Duration.ofSeconds(15))
                    .header("User-Agent", "StudentNewsAggregator/1.0 (+RSS reader)")
                    .header("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*")
                    .GET().build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new FeedParsingException("Источник вернул HTTP " + response.statusCode());
            }
            if (response.body().length() > 2_000_000) {
                throw new FeedParsingException("RSS-лента превышает допустимый размер 2 МБ");
            }
            return response.body();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new FeedParsingException("Загрузка RSS была прервана", exception);
        } catch (IOException | IllegalArgumentException exception) {
            throw new FeedParsingException("Не удалось загрузить RSS: " + exception.getMessage(), exception);
        }
    }
}
