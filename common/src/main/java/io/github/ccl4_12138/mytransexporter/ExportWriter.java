package io.github.ccl4_12138.mytransexporter;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Locale;

public final class ExportWriter {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private ExportWriter() { }

    public static Path write(Path directory, ExportSnapshot snapshot, ExportFormat format) throws IOException {
        String content = serialize(snapshot, format);
        Files.createDirectories(directory);
        Path file = Files.createTempFile(directory, snapshot.kind() + "_translations_"
                + format.name().toLowerCase(Locale.ROOT) + "_", "." + format.extension());
        try {
            Files.writeString(file, content, StandardCharsets.UTF_8);
        } catch (IOException failure) {
            try { Files.deleteIfExists(file); } catch (IOException cleanup) { failure.addSuppressed(cleanup); }
            throw failure;
        }
        return file.toAbsolutePath().normalize();
    }

    public static String serialize(ExportSnapshot snapshot, ExportFormat format) {
        return switch (format) {
            case JSON -> {
                JsonObject root = GSON.toJsonTree(snapshot).getAsJsonObject();
                root.addProperty("schemaVersion", 2);
                root.addProperty("exportTime", Instant.now().toString());
                root.addProperty("totalEntries", snapshot.entries().size());
                yield GSON.toJson(root);
            }
            case LANG -> {
                JsonObject root = new JsonObject();
                // Never turn a guessed display name into a resource-pack translation.
                for (ExportEntry entry : snapshot.entries()) {
                    if (entry.hasTranslation()) root.addProperty(entry.translationKey(), entry.translatedName());
                }
                yield GSON.toJson(root);
            }
            case CSV -> {
                StringBuilder csv = new StringBuilder("ID,Translation Key,Translated Name,Display Name,Has Translation\r\n");
                for (ExportEntry entry : snapshot.entries()) {
                    csv.append(escapeCsv(entry.id())).append(',')
                            .append(escapeCsv(entry.translationKey())).append(',')
                            .append(escapeCsv(entry.translatedName())).append(',')
                            .append(escapeCsv(entry.displayName())).append(',')
                            .append(entry.hasTranslation()).append("\r\n");
                }
                yield csv.toString();
            }
        };
    }

    static String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
