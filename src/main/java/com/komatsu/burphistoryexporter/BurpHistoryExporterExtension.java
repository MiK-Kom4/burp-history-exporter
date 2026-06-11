package com.komatsu.burphistoryexporter;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.handler.TimingData;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;

import javax.swing.JFileChooser;
import javax.swing.JMenuItem;
import java.awt.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class BurpHistoryExporterExtension implements BurpExtension, ContextMenuItemsProvider {
    private MontoyaApi api;

    @Override
    public void initialize(MontoyaApi api) {
        this.api = api;
        api.extension().setName("HTTP History Exporter");
        api.userInterface().registerContextMenuItemsProvider(this);
        api.logging().logToOutput("HTTP History Exporter loaded");
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        List<HttpRequestResponse> items = event.selectedRequestResponses();
        if (items.isEmpty()) {
            return List.of();
        }

        JMenuItem jsonl = new JMenuItem("Export selected HTTP history as JSONL");
        jsonl.addActionListener(ignored -> export(items, ExportFormat.JSONL));

        JMenuItem csv = new JMenuItem("Export selected HTTP history as CSV");
        csv.addActionListener(ignored -> export(items, ExportFormat.CSV));

        return List.of(jsonl, csv);
    }

    private void export(List<HttpRequestResponse> selected, ExportFormat format) {
        List<HistoryItem> items = new ArrayList<>();
        for (int index = 0; index < selected.size(); index++) {
            HttpRequestResponse item = selected.get(index);
            try {
                items.add(toHistoryItem(item, index));
            } catch (RuntimeException exception) {
                api.logging().logToError("Failed to export item " + index + ": " + exception.getMessage());
            }
        }

        String content = format == ExportFormat.JSONL
                ? HistoryExporter.toJsonl(items)
                : HistoryExporter.toCsv(items);

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(HistoryExporter.filename(format, Clock.systemUTC())));
        int result = chooser.showSaveDialog(null);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try {
            Files.writeString(chooser.getSelectedFile().toPath(), content, StandardCharsets.UTF_8);
            api.logging().logToOutput("Exported " + items.size() + " HTTP history items to " + chooser.getSelectedFile());
        } catch (IOException exception) {
            api.logging().logToError("Failed to write export file: " + exception.getMessage());
        }
    }

    private HistoryItem toHistoryItem(HttpRequestResponse item, int index) {
        HttpRequest request = item.request();
        HttpResponse response = item.response();
        String url = request.url();

        return new HistoryItem(
                String.valueOf(index + 1),
                request.method(),
                url,
                request.httpService().host(),
                request.pathWithoutQuery(),
                request.query(),
                response == null ? null : (int) response.statusCode(),
                roundtripTimeMillis(item.timingData()),
                request.toString(),
                response == null ? null : response.toString()
        );
    }

    private static Long roundtripTimeMillis(Optional<TimingData> timingData) {
        if (timingData.isEmpty()) {
            return null;
        }

        Duration duration = timingData.get().timeBetweenRequestSentAndStartOfResponse();
        return duration == null ? null : duration.toMillis();
    }
}
