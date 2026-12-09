package io.github.ccl4_12138.mytransexporter;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExportWriterTest {
    @TempDir Path directory;

    private ExportSnapshot snapshot() {
        return new ExportSnapshot("structure", "zh_cn", "minecraft:overworld", "explorerscompass", List.of(
                new ExportEntry("test:missing", "structure.test.missing", "structure.test.missing", "Missing", false),
                new ExportEntry("test:known", "structure.test.known", "古城", "古城", true)));
    }

    @Test void jsonKeepsMissingTranslationsAndDisplayNamesDistinct() {
        var json = JsonParser.parseString(ExportWriter.serialize(snapshot(), ExportFormat.JSON)).getAsJsonObject();
        assertEquals(2, json.get("totalEntries").getAsInt());
        var entries = json.getAsJsonArray("entries");
        assertEquals("test:known", entries.get(0).getAsJsonObject().get("id").getAsString());
        var missing = entries.get(1).getAsJsonObject();
        assertFalse(missing.get("hasTranslation").getAsBoolean());
        assertEquals("Missing", missing.get("displayName").getAsString());
        assertEquals("structure.test.missing", missing.get("translatedName").getAsString());
    }

    @Test void languageExportContainsOnlyRealRawTranslations() {
        var entry = new ExportEntry("test:a", "biome.test.a", "ForestHills", "Forest Hills", true);
        var entries = new ArrayList<>(snapshot().entries());
        entries.add(entry);
        var data = new ExportSnapshot("biome", "en_us", "minecraft:overworld", "naturescompass", entries);
        var lang = JsonParser.parseString(ExportWriter.serialize(data, ExportFormat.LANG)).getAsJsonObject();
        assertFalse(lang.has("structure.test.missing"));
        assertEquals("ForestHills", lang.get("biome.test.a").getAsString());
        assertEquals("古城", lang.get("structure.test.known").getAsString());
    }

    @Test void repeatedAndMixedExportsNeverOverwrite() throws Exception {
        Path first = ExportWriter.write(directory, snapshot(), ExportFormat.JSON);
        String original = Files.readString(first);
        for (int i = 0; i < 25; i++) {
            Path next = ExportWriter.write(directory, snapshot(), i % 2 == 0 ? ExportFormat.JSON : ExportFormat.LANG);
            assertNotEquals(first, next);
        }
        assertEquals(original, Files.readString(first));
        try (var files = Files.list(directory)) { assertEquals(26, files.count()); }
    }

    @Test void filesUseUtf8AndCreateMissingDirectories() throws Exception {
        Path file = ExportWriter.write(directory.resolve("nested"), snapshot(), ExportFormat.JSON);
        String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
        assertTrue(content.contains("古城"));
        assertTrue(file.isAbsolute());
    }

    @Test void csvQuotesCrLfCommaAndQuote() {
        var entry = new ExportEntry("test:a", "biome.test.a", "名称,\"一\"\r第二行\n第三行", "名称", true);
        var data = new ExportSnapshot("biome", "zh_cn", "minecraft:overworld", "naturescompass", List.of(entry));
        String csv = ExportWriter.serialize(data, ExportFormat.CSV);
        assertTrue(csv.contains("\"名称,\"\"一\"\"\r第二行\n第三行\""));
        assertEquals("\"a\rb\"", ExportWriter.escapeCsv("a\rb"));
        assertTrue(csv.endsWith("\r\n"));
    }

    @Test void snapshotOwnsAnImmutableSortedCopy() {
        var entries = new ArrayList<>(snapshot().entries());
        var data = new ExportSnapshot("biome", "zh_cn", "minecraft:overworld", "test", entries);
        entries.clear();
        assertEquals(2, data.entries().size());
        assertThrows(UnsupportedOperationException.class, () -> data.entries().clear());
    }
}
