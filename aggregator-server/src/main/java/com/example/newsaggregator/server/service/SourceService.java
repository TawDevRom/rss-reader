package com.example.newsaggregator.server.service;

import com.example.newsaggregator.core.dto.SourceDto;
import com.example.newsaggregator.core.exception.NewsValidationException;
import com.example.newsaggregator.core.validation.CreateSourceRequest;
import com.example.newsaggregator.core.validation.ReflectiveValidator;
import com.example.newsaggregator.server.entity.NewsSource;
import com.example.newsaggregator.server.exception.NewsNotFoundException;
import com.example.newsaggregator.server.repository.NewsSourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Instant;
import java.util.List;

@Service
public class SourceService {
    private final NewsSourceRepository repository;

    public SourceService(NewsSourceRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<SourceDto> getAll() {
        return repository.findAllByOrderByNameAsc().stream().map(this::toDto).toList();
    }

    @Transactional
    public SourceDto create(CreateSourceRequest request) {
        ReflectiveValidator.validate(request);
        String name = request.getName().trim();
        String url = request.getFeedUrl().trim();
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException exception) {
            throw new NewsValidationException("Некорректный URL RSS-ленты");
        }
        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))
                || uri.getHost() == null) {
            throw new NewsValidationException("Для RSS-ленты нужен корректный HTTP или HTTPS URL");
        }
        if (name.length() > 140 || url.length() > 2048) {
            throw new NewsValidationException("Название или URL слишком длинные");
        }
        if (repository.existsByFeedUrl(url)) {
            throw new NewsValidationException("Этот RSS-источник уже добавлен");
        }
        return toDto(repository.save(new NewsSource(name, url)));
    }

    @Transactional
    public void delete(Long id) {
        NewsSource source = repository.findById(id)
                .orElseThrow(() -> new NewsNotFoundException("Источник с ID " + id + " не найден"));
        repository.delete(source);
    }

    @Transactional
    public void updateLastFetched(Long id) {
        repository.findById(id).ifPresent(source -> {
            source.setLastFetchedAt(Instant.now());
            repository.save(source);
        });
    }

    private SourceDto toDto(NewsSource source) {
        return new SourceDto(source.getId(), source.getName(), source.getFeedUrl(),
                source.isEnabled(), source.getLastFetchedAt());
    }
}
