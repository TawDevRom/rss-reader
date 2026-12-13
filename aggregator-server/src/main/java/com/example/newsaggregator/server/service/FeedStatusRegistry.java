package com.example.newsaggregator.server.service;

import org.springframework.stereotype.Component;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class FeedStatusRegistry {
    private final Map<String, Instant> lastSuccessByUrl = new ConcurrentHashMap<>();
    public void success(String url) { lastSuccessByUrl.put(url, Instant.now()); }
    public Map<String, Instant> snapshot() { return Map.copyOf(lastSuccessByUrl); }
}
