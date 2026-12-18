package dev.voidstudio.nexo.dictionary;

import dev.voidstudio.nexo.csv.CsvFormatException;
import dev.voidstudio.nexo.csv.CsvRecordReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Reads the standard 18-column REDCap Data Dictionary export format. */
public final class RedcapDictionaryReader {
    private static final Pattern VARIABLE = Pattern.compile("[A-Za-z][A-Za-z0-9_]*");

    public RedcapDictionary read(Path path) throws IOException {
        LinkedHashMap<String, List<String>> fields = new LinkedHashMap<>();
        try (BufferedReader source = Files.newBufferedReader(path, StandardCharsets.UTF_8);
             CsvRecordReader csv = new CsvRecordReader(source)) {
            List<String> header = csv.nextRecord();
            if (header == null) throw new IOException("empty dictionary");
            String firstHeader = header.get(0).replace("\uFEFF", "").trim();
            boolean longHeaders = firstHeader.equalsIgnoreCase("Variable / Field Name");
            boolean apiHeaders = firstHeader.equalsIgnoreCase("field_name");
            if ((!longHeaders && !apiHeaders)
                    || header.size() != 18
                    || !header.get(1).trim().equalsIgnoreCase(longHeaders ? "Form Name" : "form_name")
                    || !header.get(3).trim().equalsIgnoreCase(longHeaders ? "Field Type" : "field_type")) {
                throw new IOException("unexpected REDCap dictionary header");
            }
            List<String> row;
            while ((row = csv.nextRecord()) != null) {
                long line = csv.recordStartLine();
                if (row.size() != 18) throw new IOException("invalid dictionary row width at line " + line);
                String name = row.get(0).trim();
                if (!VARIABLE.matcher(name).matches()) throw new IOException("invalid field variable at line " + line);
                String key = name.toLowerCase(Locale.ROOT);
                if (fields.keySet().stream().anyMatch(existing -> existing.toLowerCase(Locale.ROOT).equals(key))) {
                    throw new IOException("duplicate field variable at line " + line);
                }
                fields.put(name, List.copyOf(row));
            }
        } catch (CsvFormatException exception) {
            throw new IOException("malformed CSV at line " + exception.line());
        }
        if (fields.isEmpty()) throw new IOException("dictionary has no field rows");
        return new RedcapDictionary(fields);
    }
}
