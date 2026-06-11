# Burp HTTP History Exporter

Export selected Burp Suite Proxy HTTP history items as JSONL or CSV.

This is the Burp Suite version of the Caido HTTP History Range Export plugin.

## Features

- Adds context menu items for selected Proxy HTTP history rows
- Exports selected request/response pairs as JSONL
- Exports selected request/response pairs as CSV
- Includes method, URL, host, path, query, status code, roundtrip time, raw request, and raw response
- Handles missing responses without failing the entire export

## Build

This project requires Java 17+ and Gradle. The build targets Java 17 bytecode,
but it can run with a newer local JDK such as Java 21.

On macOS with Homebrew:

```bash
brew install openjdk gradle
```

```bash
gradle shadowJar
```

If you want to add a Gradle wrapper after installing Gradle locally:

```bash
gradle wrapper
./gradlew shadowJar
```

The extension JAR is created at:

```text
build/libs/burp-history-exporter-0.1.0.jar
```

## Install in Burp Suite

1. Open Burp Suite.
2. Go to `Extensions`.
3. Click `Add`.
4. Set extension type to `Java`.
5. Select `build/libs/burp-history-exporter-0.1.0.jar`.
6. Confirm the extension loads without errors.

## Usage

1. Capture traffic in `Proxy > HTTP history`.
2. Select one or more rows.
3. Right-click the selected rows.
4. Choose one of:
   - `Export selected HTTP history as JSONL`
   - `Export selected HTTP history as CSV`
5. Choose a save location in the file dialog.

## Warning

Exported files may contain secrets such as cookies, authorization headers, CSRF
tokens, session tokens, API keys, email addresses, and other personal data.

- Do not commit exported files to Git or public repositories.
- Remove unnecessary secrets before attaching an export to a bug bounty report.
- Review and redact credentials before sending exported data to an AI service.

Automatic masking is not included in this version.
