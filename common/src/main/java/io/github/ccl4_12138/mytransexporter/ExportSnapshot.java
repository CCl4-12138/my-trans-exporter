package io.github.ccl4_12138.mytransexporter;

import java.util.Comparator;
import java.util.List;

public record ExportSnapshot(String kind, String language, String dimension,
                             String nameSource, List<ExportEntry> entries) {
    public ExportSnapshot {
        entries = entries.stream().sorted(Comparator.comparing(ExportEntry::id)).toList();
    }
}
