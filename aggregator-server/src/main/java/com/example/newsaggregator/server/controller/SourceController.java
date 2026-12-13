package com.example.newsaggregator.server.controller;

import com.example.newsaggregator.core.dto.SourceDto;
import com.example.newsaggregator.core.validation.CreateSourceRequest;
import com.example.newsaggregator.server.service.SourceService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sources")
public class SourceController {
    private final SourceService sourceService;
    public SourceController(SourceService sourceService) { this.sourceService = sourceService; }

    @GetMapping public List<SourceDto> list() { return sourceService.getAll(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SourceDto create(@RequestBody CreateSourceRequest request) { return sourceService.create(request); }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) { sourceService.delete(id); }
}
