package com.komatsu.burphistoryexporter;

import java.time.Clock;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

final class HistoryExporter {
    private static final List<String> CSV_COLUMNS = List.of(
            "id",
            "method",
            "url",
            "host",
            "path",
            "query",
            "statusCode",
            "roundtripTime",
            "requestRaw",
            "responseRaw"
    );

    private HistoryExporter() {
    }

    static String filename(ExportFormat format, Clock clock) {
        String timestamp = DateTimeFormatter.ISO_INSTANT.format(clock.instant()).replace(":", "-");
        return "burp-http-history-" + timestamp + "." + format.extension();
    }

    static String toJsonl(List<HistoryItem> items) {
        StringBuilder builder = new StringBuilder();
        for (HistoryItem item : items) {
            builder.append(toJson(item)).append('\n');
        }
        return builder.toString();
    }

    static String toCsv(List<HistoryItem> items) {
        StringBuilder builder = new StringBuilder();
        builder.append(csvRow(CSV_COLUMNS)).append("\r\n");
        for (HistoryItem item : items) {
            builder.append(csvRow(Arrays.asList(
                    item.id(),
                    item.method(),
                    item.url(),
                    item.host(),
                    item.path(),
                    item.query(),
                    item.statusCode(),
                    item.roundtripTime(),
                    item.requestRaw(),
                    item.responseRaw()
            ))).append("\r\n");
        }
        return builder.toString();
    }

    private static String csvRow(List<?> values) {
        return values.stream()
                .map(HistoryExporter::quoteCsv)
                .reduce((left, right) -> left + "," + right)
                .orElse("");
    }

    private static String quoteCsv(Object value) {
        return "\"" + stringValue(value).replace("\"", "\"\"") + "\"";
    }

    private static String toJson(HistoryItem item) {
        return "{"
                + jsonPair("id", item.id()) + ","
                + jsonPair("method", item.method()) + ","
                + jsonPair("url", item.url()) + ","
                + jsonPair("host", item.host()) + ","
                + jsonPair("path", item.path()) + ","
                + jsonPair("query", item.query()) + ","
                + jsonPair("statusCode", item.statusCode()) + ","
                + jsonPair("roundtripTime", item.roundtripTime()) + ","
                + jsonPair("requestRaw", item.requestRaw()) + ","
                + jsonPair("responseRaw", item.responseRaw())
                + "}";
    }

    private static String jsonPair(String key, Object value) {
        return "\"" + escapeJson(key) + "\":" + jsonValue(value);
    }

    private static String jsonValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        }
        return "\"" + escapeJson(value.toString()) + "\"";
    }

    private static String escapeJson(String value) {
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            switch (character) {
                case '"' -> builder.append("\\\"");
                case '\\' -> builder.append("\\\\");
                case '\b' -> builder.append("\\b");
                case '\f' -> builder.append("\\f");
                case '\n' -> builder.append("\\n");
                case '\r' -> builder.append("\\r");
                case '\t' -> builder.append("\\t");
                default -> {
                    if (character < 0x20) {
                        builder.append(String.format("\\u%04x", (int) character));
                    } else {
                        builder.append(character);
                    }
                }
            }
        }
        return builder.toString();
    }

    private static String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }
}
