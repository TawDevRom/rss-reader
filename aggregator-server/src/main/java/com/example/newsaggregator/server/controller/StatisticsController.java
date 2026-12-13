package com.example.newsaggregator.server.controller;

import com.example.newsaggregator.server.service.NewsService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    private final NewsService newsService;
    public StatisticsController(NewsService newsService) { this.newsService = newsService; }
    @GetMapping("/by-source") public Map<String, Long> bySource() { return newsService.countsBySource(); }
    @GetMapping("/sources") public List<String> sources() { return newsService.getSourceNamesSorted(); }
}
