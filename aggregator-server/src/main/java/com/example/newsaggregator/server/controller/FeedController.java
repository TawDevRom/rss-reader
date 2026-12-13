package com.example.newsaggregator.server.controller;

import com.example.newsaggregator.core.dto.RefreshReport;
import com.example.newsaggregator.server.service.FeedAggregatorService;
import org.springframework.web.bind.annotation.*;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/feeds")
public class FeedController {
    private final FeedAggregatorService aggregator;
    public FeedController(FeedAggregatorService aggregator) { this.aggregator = aggregator; }
    @PostMapping("/refresh") public RefreshReport refresh() { return aggregator.refreshAll(); }
    @GetMapping("/status") public Map<String, Instant> status() { return aggregator.getLastSuccessfulLoads(); }
}
