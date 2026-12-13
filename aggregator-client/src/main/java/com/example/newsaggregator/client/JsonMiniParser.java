package com.example.newsaggregator.client;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Небольшой разборщик плоских JSON-объектов для DTO REST API без сторонней библиотеки. */
final class JsonMiniParser {
    private static final Pattern FIELD = Pattern.compile(
            "\"([^\"]+)\"\\s*:\\s*(null|true|false|-?\\d+|\"(?:\\\\.|[^\"\\\\])*\")");

    private JsonMiniParser() {}

    static List<ArticleView> readArticles(String json) {
        List<ArticleView> result = new ArrayList<>();
        for (String object : extractObjects(json)) {
            result.add(new ArticleView(
                    parseLong(read(object, "id")),
                    read(object, "title"),
                    read(object, "description"),
                    read(object, "link"),
                    read(object, "imageUrl"),
                    read(object, "sourceName"),
                    read(object, "publishedAt"),
                    Boolean.parseBoolean(read(object, "read")),
                    false));
        }
        return result;
    }

    private static List<String> extractObjects(String json) {
        List<String> objects = new ArrayList<>();
        boolean inString = false;
        boolean escaped = false;
        int depth = 0;
        int start = -1;
        for (int i = 0; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (inString) {
                if (escaped) escaped = false;
                else if (ch == '\\') escaped = true;
                else if (ch == '"') inString = false;
                continue;
            }
            if (ch == '"') inString = true;
            else if (ch == '{') {
                if (depth++ == 0) start = i;
            } else if (ch == '}' && depth > 0 && --depth == 0 && start >= 0) {
                objects.add(json.substring(start, i + 1));
                start = -1;
            }
        }
        return objects;
    }

    private static String read(String object, String key) {
        Matcher matcher = FIELD.matcher(object);
        while (matcher.find()) {
            if (matcher.group(1).equals(key)) {
                String value = matcher.group(2);
                if (value.equals("null")) return "";
                return value.startsWith("\"")
                        ? unescape(value.substring(1, value.length() - 1)) : value;
            }
        }
        return "";
    }

    private static String unescape(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch != '\\' || i + 1 >= value.length()) {
                result.append(ch);
                continue;
            }
            char escaped = value.charAt(++i);
            switch (escaped) {
                case '"' -> result.append('"');
                case '\\' -> result.append('\\');
                case '/' -> result.append('/');
                case 'n' -> result.append('\n');
                case 'r' -> result.append('\r');
                case 't' -> result.append('\t');
                case 'b' -> result.append('\b');
                case 'f' -> result.append('\f');
                case 'u' -> {
                    if (i + 4 < value.length()) {
                        try {
                            result.append((char) Integer.parseInt(value.substring(i + 1, i + 5), 16));
                            i += 4;
                        } catch (NumberFormatException exception) {
                            result.append('u');
                        }
                    } else result.append('u');
                }
                default -> result.append(escaped);
            }
        }
        return result.toString();
    }

    private static Long parseLong(String value) {
        try { return Long.parseLong(value); }
        catch (NumberFormatException exception) { return null; }
    }
}
