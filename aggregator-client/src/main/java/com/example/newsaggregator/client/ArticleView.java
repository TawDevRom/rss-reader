package com.example.newsaggregator.client;

public record ArticleView(Long id, String title, String description, String link,
                          String imageUrl, String sourceName, String publishedAt,
                          boolean read, boolean groupHeader) {
    static ArticleView group(String sourceName) {
        return new ArticleView(null, sourceName, "", "", "", sourceName, "", false, true);
    }
}
