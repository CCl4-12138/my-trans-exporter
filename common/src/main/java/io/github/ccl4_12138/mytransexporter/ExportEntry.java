package io.github.ccl4_12138.mytransexporter;

/** Raw language value and actual compass display value are deliberately separate. */
public record ExportEntry(String id, String translationKey, String translatedName,
                          String displayName, boolean hasTranslation) { }
