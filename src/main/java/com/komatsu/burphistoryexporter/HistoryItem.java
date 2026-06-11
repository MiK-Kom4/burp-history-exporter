package com.komatsu.burphistoryexporter;

record HistoryItem(
        String id,
        String method,
        String url,
        String host,
        String path,
        String query,
        Integer statusCode,
        Long roundtripTime,
        String requestRaw,
        String responseRaw
) {
}

