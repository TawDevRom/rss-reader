package com.example.newsaggregator.core.dto;

import java.time.Instant;

public record ArticleDto(
        Long id,
        String title,
        String description,
        String link,
        String imageUrl,
        String sourceName,
        String sourceUrl,
        Instant publishedAt,
        boolean read
) {}
