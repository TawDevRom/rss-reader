package com.example.newsaggregator.server.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "news_sources")
public class NewsSource {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 140)
    private String name;

    @Column(name = "feed_url", nullable = false, unique = true, length = 2048)
    private String feedUrl;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "last_fetched_at")
    private Instant lastFetchedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    protected NewsSource() {}
    public NewsSource(String name, String feedUrl) { this.name = name; this.feedUrl = feedUrl; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getFeedUrl() { return feedUrl; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Instant getLastFetchedAt() { return lastFetchedAt; }
    public void setLastFetchedAt(Instant lastFetchedAt) { this.lastFetchedAt = lastFetchedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
