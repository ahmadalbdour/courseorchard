package com.courseorchard.common;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Reads and writes CSV files (comma-separated values) safely.
 * A field that contains a comma or a quote is written inside quotes: "Java, the basics"
 */
public final class Csv {

    private Csv() {
    }

    public static String join(List<String> fields) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) {
                line.append(',');
            }
            String f = fields.get(i) == null ? "" : fields.get(i);
            if (f.contains(",") || f.contains("\"") || f.contains("\n")) {
                line.append('"').append(f.replace("\"", "\"\"")).append('"');
            } else {
                line.append(f);
            }
        }
        return line.toString();
    }

    public static List<String> split(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (quoted) {
                if (c == '"' && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');           // "" inside quotes is one quote
                    i++;
                } else if (c == '"') {
                    quoted = false;
                } else {
                    current.append(c);
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    /** All data lines of a file (the header line is skipped). A missing file has no lines. */
    public static List<List<String>> read(Path file) {
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            return lines.stream().skip(1).filter(l -> !l.isBlank()).map(Csv::split).toList();
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read " + file, e);
        }
    }

    /**
     * Writes a header and the rows. It writes to a temporary file first and then replaces the
     * old file, so a crash in the middle never leaves a half-written file.
     */
    public static void write(Path file, List<String> header, List<List<String>> rows) {
        List<String> lines = new ArrayList<>();
        lines.add(join(header));
        for (List<String> row : rows) {
            lines.add(join(row));
        }
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Path temp = file.resolveSibling(file.getFileName() + ".tmp");
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot write " + file, e);
        }
    }

    /** Joins numbers with ';' so a list fits in one CSV field: 3;7;9 */
    public static String ids(Collection<? extends Number> ids) {
        return ids.stream().map(String::valueOf).reduce((a, b) -> a + ";" + b).orElse("");
    }

    public static List<Long> parseIds(String text) {
        if (text.isBlank()) {
            return List.of();
        }
        return Arrays.stream(text.split(";")).map(Long::parseLong).toList();
    }
}
