package com.example.newsaggregator.core.rss;

import java.time.Instant;

public record ParsedNewsItem(
        String guid,
        String title,
        String description,
        String link,
        String imageUrl,
        Instant publishedAt
) {}
