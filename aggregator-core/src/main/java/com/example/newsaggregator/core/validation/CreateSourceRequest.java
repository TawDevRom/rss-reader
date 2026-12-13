package com.example.newsaggregator.core.validation;

public class CreateSourceRequest {
    @NotBlankValue(message = "Укажите название источника")
    private String name;

    @NotBlankValue(message = "Укажите URL RSS-ленты")
    private String feedUrl;

    public CreateSourceRequest() {}
    public CreateSourceRequest(String name, String feedUrl) { this.name = name; this.feedUrl = feedUrl; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFeedUrl() { return feedUrl; }
    public void setFeedUrl(String feedUrl) { this.feedUrl = feedUrl; }
}
