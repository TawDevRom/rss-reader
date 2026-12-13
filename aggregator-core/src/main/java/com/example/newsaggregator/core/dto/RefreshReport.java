package com.example.newsaggregator.core.dto;

import java.time.Instant;

public record RefreshReport(int sourcesChecked, int articlesAdded, int failedSources, Instant completedAt) {}
