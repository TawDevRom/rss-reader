package com.example.newsaggregator.core.rss;

import org.junit.jupiter.api.Test;
import java.net.URI;
import static org.junit.jupiter.api.Assertions.*;

class RssParserTest {
    @Test
    void parsesBasicRssItem() {
        String xml = """
                <rss><channel><item>
                  <title><![CDATA[Example headline]]></title>
                  <link>https://example.org/news/1</link>
                  <guid>item-1</guid>
                  <description><![CDATA[Short <b>summary</b>]]></description>
                  <pubDate>Wed, 10 Dec 2025 12:00:00 GMT</pubDate>
                </item></channel></rss>
                """;
        var parsed = new RssParser().parse(xml, URI.create("https://example.org/rss"));
        assertEquals(1, parsed.size());
        assertEquals("Example headline", parsed.getFirst().title());
        assertEquals("item-1", parsed.getFirst().guid());
        assertEquals("Short summary", parsed.getFirst().description());
    }
}
