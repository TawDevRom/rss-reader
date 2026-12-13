package com.example.newsaggregator.server.controller;

import com.example.newsaggregator.core.dto.ArticleDto;
import com.example.newsaggregator.server.service.NewsService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/news")
public class NewsController {
    private final NewsService newsService;
    public NewsController(NewsService newsService) { this.newsService = newsService; }

    @GetMapping
    public List<ArticleDto> list(
            @RequestParam(name = "query", required = false) String query,
            @RequestParam(name = "sourceId", required = false) Long sourceId,
            @RequestParam(name = "unreadOnly", defaultValue = "false") boolean unreadOnly,
            @RequestParam(name = "limit", defaultValue = "100") int limit) {
        return newsService.getNews(query, sourceId, unreadOnly, limit);
    }

    @PatchMapping("/{id}/read")
    public void markRead(@PathVariable("id") Long id) { newsService.markRead(id); }

    @GetMapping("/top")
    public List<ArticleDto> top() { return newsService.getTopTen(); }

    @GetMapping("/recently-read")
    public List<Long> recentlyRead() { return newsService.getRecentlyReadIds(); }
}
