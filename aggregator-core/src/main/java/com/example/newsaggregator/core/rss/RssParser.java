package com.example.newsaggregator.core.rss;

import com.example.newsaggregator.core.exception.FeedParsingException;

import java.net.URI;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Учебный RSS/Atom-парсер на регулярных выражениях (требование варианта 6).
 * Для произвольных XML-документов в промышленной системе предпочтительнее XML-парсер.
 */
public final class RssParser {
    private static final Pattern ITEM_PATTERN = Pattern.compile(
            "(?is)<(item|entry)\\b[^>]*>(.*?)</\\1\\s*>");
    private static final Pattern IMAGE_PATTERN = Pattern.compile(
            "(?is)<img\\b[^>]*?src\\s*=\\s*['\\\"]([^'\\\"]+)['\\\"]");
    private static final Pattern URL_ATTRIBUTE_PATTERN = Pattern.compile(
            "(?is)\\burl\\s*=\\s*['\\\"]([^'\\\"]+)['\\\"]");
    private static final Pattern HREF_ATTRIBUTE_PATTERN = Pattern.compile(
            "(?is)\\bhref\\s*=\\s*['\\\"]([^'\\\"]+)['\\\"]");
    private static final Pattern HTML_TAG_PATTERN = Pattern.compile("(?is)<[^>]+>");

    public List<ParsedNewsItem> parse(String xml, URI feedUri) {
        if (xml == null || xml.isBlank()) {
            throw new FeedParsingException("RSS-лента пуста: " + feedUri);
        }
        List<ParsedNewsItem> result = new ArrayList<>();
        Matcher itemMatcher = ITEM_PATTERN.matcher(xml);
        while (itemMatcher.find()) {
            String block = itemMatcher.group(2);
            String title = clean(extract(block, "title"));
            String link = clean(extract(block, "link"));
            if (link.isBlank()) link = extractAttribute(block, "link", HREF_ATTRIBUTE_PATTERN);
            String descriptionRaw = firstNonBlank(
                    extract(block, "encoded"),
                    extract(block, "description"),
                    extract(block, "summary"),
                    extract(block, "content"));
            String description = clean(descriptionRaw);
            String guid = clean(firstNonBlank(extract(block, "guid"), extract(block, "id"), link));
            String imageUrl = firstNonBlank(
                    extractAttribute(block, "enclosure", URL_ATTRIBUTE_PATTERN),
                    extractAttribute(block, "content", URL_ATTRIBUTE_PATTERN),
                    extractImage(descriptionRaw));
            String dateRaw = firstNonBlank(extract(block, "pubDate"), extract(block, "published"),
                    extract(block, "updated"), extract(block, "date"));
            Instant publishedAt = parseDate(clean(dateRaw));
            if (title.isBlank() || link.isBlank()) continue;
            result.add(new ParsedNewsItem(
                    guid.isBlank() ? link : guid,
                    title,
                    description,
                    link,
                    imageUrl,
                    publishedAt == null ? Instant.now() : publishedAt));
        }
        return result;
    }

    private String extract(String block, String tag) {
        Pattern pattern = Pattern.compile("(?is)<(?:[\\w.-]+:)?" + Pattern.quote(tag)
                + "\\b[^>]*>(.*?)</(?:[\\w.-]+:)?" + Pattern.quote(tag) + "\\s*>");
        Matcher matcher = pattern.matcher(block);
        return matcher.find() ? matcher.group(1) : "";
    }

    private String extractAttribute(String block, String tag, Pattern attributePattern) {
        Pattern tagPattern = Pattern.compile("(?is)<(?:[\\w.-]+:)?" + Pattern.quote(tag) + "\\b([^>]*)/?>");
        Matcher tagMatcher = tagPattern.matcher(block);
        if (!tagMatcher.find()) return "";
        Matcher attributeMatcher = attributePattern.matcher(tagMatcher.group(1));
        return attributeMatcher.find() ? decode(attributeMatcher.group(1)) : "";
    }

    private String extractImage(String html) {
        Matcher matcher = IMAGE_PATTERN.matcher(html == null ? "" : html);
        return matcher.find() ? decode(matcher.group(1)) : "";
    }

    private String clean(String value) {
        if (value == null) return "";
        String decoded = decode(value.replaceAll("(?is)^<!\\[CDATA\\[(.*?)\\]\\]>$", "$1"));
        return HTML_TAG_PATTERN.matcher(decoded).replaceAll(" ").replaceAll("\\s+", " ").trim();
    }

    private String decode(String value) {
        if (value == null) return "";
        return value.replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&#39;", "'");
    }

    private String firstNonBlank(String... values) {
        for (String value : values) if (value != null && !value.isBlank()) return value;
        return "";
    }

    private Instant parseDate(String value) {
        if (value == null || value.isBlank()) return null;
        try { return Instant.parse(value); } catch (DateTimeParseException ignored) {}
        try { return OffsetDateTime.parse(value).toInstant(); } catch (DateTimeParseException ignored) {}
        try { return ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant(); }
        catch (DateTimeParseException ignored) {}
        try {
            return ZonedDateTime.parse(value, DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH)).toInstant();
        } catch (DateTimeParseException ignored) {
            return null;
        }
    }
}
