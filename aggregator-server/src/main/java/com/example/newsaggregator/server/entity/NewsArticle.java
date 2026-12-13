package com.example.newsaggregator.server.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "news_articles", indexes = {
        @Index(name = "idx_articles_published_at", columnList = "published_at"),
        @Index(name = "idx_articles_source_id", columnList = "source_id")
})
public class NewsArticle {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 512)
    private String guid;

    @Column(nullable = false, length = 700)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 2048)
    private String link;

    @Column(name = "image_url", length = 2048)
    private String imageUrl;

    @Column(name = "published_at", nullable = false)
    private Instant publishedAt;

    @Column(name = "is_read", nullable = false)
    private boolean read;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id", nullable = false)
    private NewsSource source;

    protected NewsArticle() {}

    public NewsArticle(String guid, String title, String description, String link,
                       String imageUrl, Instant publishedAt, NewsSource source) {
        this.guid = guid;
        this.title = title;
        this.description = description;
        this.link = link;
        this.imageUrl = imageUrl;
        this.publishedAt = publishedAt == null ? Instant.now() : publishedAt;
        this.source = source;
    }

    public Long getId() { return id; }
    public String getGuid() { return guid; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getLink() { return link; }
    public String getImageUrl() { return imageUrl; }
    public Instant getPublishedAt() { return publishedAt; }
    public boolean isRead() { return read; }
    public void setRead(boolean read) { this.read = read; }
    public NewsSource getSource() { return source; }
}
