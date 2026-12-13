package com.example.newsaggregator.core.dto;

import java.time.Instant;

public record SourceDto(Long id, String name, String feedUrl, boolean enabled, Instant lastFetchedAt) {}
