package dev.voidstudio.nexo;

import dev.voidstudio.nexo.csv.CsvRecordReader;
import dev.voidstudio.nexo.dictionary.RedcapDictionaryReader;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class NexoTest {
    public static void main(String[] args) throws Exception {
        detectsRemovedAndChangedFieldsWithoutIncludingMetadataValues();
        acceptsApiHeaderAliasesAndFlagsIdentifierReplacement();
        acceptsQuotedCommasAndNewlines();
        rejectsMalformedDictionary();
    }

    private static void acceptsApiHeaderAliasesAndFlagsIdentifierReplacement() throws Exception {
        Path file = Files.createTempFile("nexo-api-", ".csv");
        try {
            String csv = dictionary(row("record_id", "Records", "text", "Record ID", ""))
                    .replace("Variable / Field Name", "field_name")
                    .replace("Form Name", "form_name")
                    .replace("Field Type", "field_type");
            Files.writeString(file, csv);
            var baseline = new RedcapDictionaryReader().read(file);
            Files.writeString(file, dictionary(row("study_id", "Records", "text", "Study ID", "")));
            var proposed = new RedcapDictionaryReader().read(file);
            assert baseline.compare(proposed).stream().anyMatch(f -> f.code().equals("RECORD_ID_CHANGED"));
        } finally { Files.deleteIfExists(file); }
    }

    private static void detectsRemovedAndChangedFieldsWithoutIncludingMetadataValues() throws Exception {
        Path before = Files.createTempFile("nexo-before-", ".csv");
        Path after = Files.createTempFile("nexo-after-", ".csv");
        try {
            Files.writeString(before, dictionary(row("record_id", "Records", "text", "Record ID", ""), row("status", "Records", "radio", "Old label", "0, No | 1, Yes")));
            Files.writeString(after, dictionary(row("record_id", "Records", "text", "Record ID", ""), row("status", "Records", "dropdown", "New label", "0, No | 1, Yes"), row("new_field", "Records", "text", "New field", "")));
            var findings = new RedcapDictionaryReader().read(before).compare(new RedcapDictionaryReader().read(after));
            assert findings.stream().anyMatch(f -> f.code().equals("FIELD_TYPE_CHANGED") && f.severity().equals("review"));
            assert findings.stream().anyMatch(f -> f.code().equals("FIELD_LABEL_CHANGED"));
            assert findings.stream().anyMatch(f -> f.code().equals("FIELD_ADDED") && f.severity().equals("info"));
            assert !findings.toString().contains("Old label") && !findings.toString().contains("New label");

            Files.writeString(after, dictionary(row("record_id", "Records", "text", "Record ID", "")));
            findings = new RedcapDictionaryReader().read(before).compare(new RedcapDictionaryReader().read(after));
            assert findings.stream().anyMatch(f -> f.code().equals("FIELD_REMOVED") && f.severity().equals("blocker"));
        } finally { Files.deleteIfExists(before); Files.deleteIfExists(after); }
    }

    private static void acceptsQuotedCommasAndNewlines() throws Exception {
        try (CsvRecordReader csv = new CsvRecordReader(new StringReader("a,b\n\"one, two\",\"line one\nline two\"\n"))) {
            assert csv.nextRecord().equals(List.of("a", "b"));
            assert csv.nextRecord().equals(List.of("one, two", "line one\nline two"));
            assert csv.nextRecord() == null;
        }
    }

    private static void rejectsMalformedDictionary() throws Exception {
        Path file = Files.createTempFile("nexo-bad-", ".csv");
        try {
            Files.writeString(file, "not a REDCap dictionary\n");
            try { new RedcapDictionaryReader().read(file); throw new AssertionError("expected invalid header"); }
            catch (java.io.IOException expected) { assert !expected.getMessage().contains("not a REDCap"); }
        } finally { Files.deleteIfExists(file); }
    }

    private static String dictionary(String... rows) {
        List<String> all = new ArrayList<>();
        all.add("Variable / Field Name,Form Name,Section Header,Field Type,Field Label,\"Choices, Calculations, OR Slider Labels\",Field Note,\"Text Validation Type OR Show Slider Number\",Text Validation Min,Text Validation Max,Identifier?,\"Branching Logic (Show field only if...) \",Field Required?,\" Custom Alignment\",\" Question Number (surveys only)\",Matrix Group Name,\" Matrix Ranking?\",Field Annotation");
        all.addAll(List.of(rows));
        return String.join("\n", all) + "\n";
    }

    private static String row(String name, String form, String type, String label, String choices) {
        String[] values = {name, form, "", type, label, choices, "", "", "", "", "", "", "", "", "", "", "", ""};
        for (int i = 0; i < values.length; i++) values[i] = "\"" + values[i].replace("\"", "\"\"") + "\"";
        return String.join(",", values);
    }
}
