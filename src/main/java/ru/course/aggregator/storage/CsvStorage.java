package ru.course.aggregator.storage;

import ru.course.aggregator.model.AggregatedRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringJoiner;

public class CsvStorage implements Storage {

    private static final String HEADER =
            "source,externalId,title,value,unit,description,fetchedAt,metadata";

    @Override
    public void write(
            Path file,
            List<AggregatedRecord> records,
            boolean append
    ) throws IOException {

        Path parent = file.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        boolean existing = append
                && Files.exists(file)
                && Files.size(file) > 0;

        List<String> lines = new ArrayList<>();

        if (!existing) {
            lines.add(HEADER);
        }

        for (AggregatedRecord r : records) {
            lines.add(
                    String.join(
                            ",",
                            q(r.source()),
                            q(r.externalId()),
                            q(r.title()),
                            q(r.value()),
                            q(r.unit()),
                            q(r.description()),
                            q(r.fetchedAt().toString()),
                            q(metadata(r.metadata()))
                    )
            );
        }

        if (existing) {
            Files.write(
                    file,
                    lines,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.APPEND
            );
        } else {
            Files.write(
                    file,
                    lines,
                    StandardCharsets.UTF_8
            );
        }
    }

    @Override
    public List<AggregatedRecord> read(Path file) throws IOException {

        List<String> lines = Files.readAllLines(
                file,
                StandardCharsets.UTF_8
        );

        List<AggregatedRecord> out = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {

            List<String> c = parse(lines.get(i));

            if (c.size() != 8) {
                continue;
            }

            out.add(
                    new AggregatedRecord(
                            c.get(0),
                            c.get(1),
                            c.get(2),
                            c.get(3),
                            c.get(4),
                            c.get(5),
                            Instant.parse(c.get(6)),
                            parseMetadata(c.get(7))
                    )
            );
        }

        return out;
    }

    private String q(String s) {

        return "\""
                + (s == null ? "" : s).replace("\"", "\"\"")
                + "\"";
    }

    private String metadata(Map<String, String> m) {

        StringJoiner j = new StringJoiner(";");

        m.forEach((k, v) -> j.add(k + "=" + v));

        return j.toString();
    }

    private Map<String, String> parseMetadata(String s) {

        Map<String, String> m = new LinkedHashMap<>();

        for (String p : s.split(";")) {

            int x = p.indexOf('=');

            if (x > 0) {
                m.put(
                        p.substring(0, x),
                        p.substring(x + 1)
                );
            }
        }

        return m;
    }

    private List<String> parse(String line) {

        List<String> out = new ArrayList<>();
        StringBuilder b = new StringBuilder();

        boolean quoted = false;

        for (int i = 0; i < line.length(); i++) {

            char ch = line.charAt(i);

            if (ch == '"') {

                if (quoted
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    b.append('"');
                    i++;

                } else {
                    quoted = !quoted;
                }

            } else if (ch == ',' && !quoted) {

                out.add(b.toString());
                b.setLength(0);

            } else {
                b.append(ch);
            }
        }

        out.add(b.toString());

        return out;
    }
}