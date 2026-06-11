package com.komatsu.burphistoryexporter;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HistoryExporterTest {
    private final HistoryItem item = new HistoryItem(
            "1",
            "POST",
            "https://example.com/path?q=hello",
            "example.com",
            "/path",
            "q=hello",
            200,
            120L,
            "POST /path?q=hello HTTP/1.1\r\nX-Name: \"test\"\r\n\r\nbody",
            "HTTP/1.1 200 OK\r\n\r\nhello"
    );

    @Test
    void createsTimestampedFilename() {
        Clock clock = Clock.fixed(Instant.parse("2026-06-04T10:30:12.123Z"), ZoneOffset.UTC);

        assertEquals("burp-http-history-2026-06-04T10-30-12.123Z.jsonl", HistoryExporter.filename(ExportFormat.JSONL, clock));
    }

    @Test
    void writesJsonl() {
        String jsonl = HistoryExporter.toJsonl(List.of(item));

        assertTrue(jsonl.startsWith("{\"id\":\"1\",\"method\":\"POST\""));
        assertTrue(jsonl.contains("\"requestRaw\":\"POST /path?q=hello HTTP/1.1\\r\\nX-Name: \\\"test\\\""));
        assertTrue(jsonl.endsWith("}\n"));
    }

    @Test
    void writesCsvWithQuotedCells() {
        String csv = HistoryExporter.toCsv(List.of(item));

        assertTrue(csv.startsWith("\"id\",\"method\",\"url\""));
        assertTrue(csv.contains("X-Name: \"\"test\"\""));
        assertTrue(csv.contains("\r\n\r\nbody"));
    }

    @Test
    void writesMissingOptionalValuesAsEmptyCsvCells() {
        HistoryItem missing = new HistoryItem("1", "GET", "https://example.com/", "example.com", "/", "", null, null, "GET / HTTP/1.1", null);

        String csv = HistoryExporter.toCsv(List.of(missing));

        assertTrue(csv.contains("\"\",\"\",\"GET / HTTP/1.1\",\"\""));
    }
}

