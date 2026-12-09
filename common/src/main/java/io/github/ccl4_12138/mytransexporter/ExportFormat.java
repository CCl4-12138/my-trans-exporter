package io.github.ccl4_12138.mytransexporter;

public enum ExportFormat {
    JSON("json"), CSV("csv"), LANG("json");
    private final String extension;
    ExportFormat(String extension) { this.extension = extension; }
    public String extension() { return extension; }
}
