package dev.voidstudio.nexo.validation;

import dev.voidstudio.nexo.csv.CsvFormatException;
import dev.voidstudio.nexo.csv.CsvRecordReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Validates the documented research CSV profile without writing to the source file. */
public final class DatasetValidator {
    /** Profile identifier for the rules applied by this validator. */
    public static final String PROFILE_ID = ResearchCsvV1.PROFILE_ID;

    public ValidationReport validate(Path path) throws IOException {
        List<ValidationReport.Issue> issues = new ArrayList<>();
        Set<String> recordKeys = new HashSet<>();
        long recordsScanned = 0;

        try (CsvRecordReader csv = new CsvRecordReader(Files.newBufferedReader(path, StandardCharsets.UTF_8))) {
            List<String> header = csv.nextRecord();
            if (header == null) {
                return new ValidationReport(PROFILE_ID, 0,
                        List.of(new ValidationReport.Issue(1, "EMPTY_FILE")));
            }
            stripUtf8Bom(header);
            List<String> normalized = header.stream().map(ResearchCsvV1::normalizeHeader).toList();
            validateHeader(normalized, issues);
            if (!issues.isEmpty()) {
                return new ValidationReport(PROFILE_ID, 0, issues);
            }

            int recordKeyIndex = normalized.indexOf("record_key");
            int subjectKeyIndex = normalized.indexOf("subject_key");
            int observedAtIndex = normalized.indexOf("observed_at");
            int conceptCodeIndex = normalized.indexOf("concept_code");
            int valueIndex = normalized.indexOf("value");
            List<String> row;
            try {
                while ((row = csv.nextRecord()) != null) {
                    recordsScanned++;
                    long line = csv.recordStartLine();
                    if (row.size() != header.size()) {
                        issues.add(new ValidationReport.Issue(line, "COLUMN_COUNT_MISMATCH"));
                        continue;
                    }
                    validateRow(row, line, recordKeyIndex, subjectKeyIndex, observedAtIndex,
                            conceptCodeIndex, valueIndex, recordKeys, issues);
                }
            } catch (CsvFormatException exception) {
                issues.add(new ValidationReport.Issue(exception.line(), "CSV_SYNTAX_INVALID"));
            }
        }
        return new ValidationReport(PROFILE_ID, recordsScanned, issues);
    }

    private static void stripUtf8Bom(List<String> header) {
        if (!header.isEmpty() && header.get(0).startsWith("\uFEFF")) {
            header.set(0, header.get(0).substring(1));
        }
    }

    private static void validateHeader(List<String> header, List<ValidationReport.Issue> issues) {
        Set<String> uniqueColumns = new HashSet<>();
        for (String column : header) {
            if (column.isBlank()) {
                issues.add(new ValidationReport.Issue(1, "EMPTY_COLUMN_NAME"));
            }
            if (!uniqueColumns.add(column)) {
                issues.add(new ValidationReport.Issue(1, "DUPLICATE_COLUMN"));
            }
            if (ResearchCsvV1.mayContainDirectIdentifier(column)) {
                issues.add(new ValidationReport.Issue(1, "SUSPECTED_IDENTIFIER_COLUMN"));
            }
        }
        for (String required : ResearchCsvV1.REQUIRED_COLUMNS) {
            if (!uniqueColumns.contains(required)) {
                issues.add(new ValidationReport.Issue(1,
                        "MISSING_COLUMN_" + required.toUpperCase(Locale.ROOT)));
            }
        }
    }

    private static void validateRow(
            List<String> row,
            long line,
            int recordKeyIndex,
            int subjectKeyIndex,
            int observedAtIndex,
            int conceptCodeIndex,
            int valueIndex,
            Set<String> recordKeys,
            List<ValidationReport.Issue> issues) {
        String recordKey = row.get(recordKeyIndex).trim();
        if (recordKey.isEmpty()) {
            issues.add(new ValidationReport.Issue(line, "RECORD_KEY_REQUIRED"));
        } else if (!recordKeys.add(recordKey)) {
            issues.add(new ValidationReport.Issue(line, "DUPLICATE_RECORD_KEY"));
        }
        if (row.get(subjectKeyIndex).isBlank()) {
            issues.add(new ValidationReport.Issue(line, "SUBJECT_KEY_REQUIRED"));
        }
        try {
            OffsetDateTime.parse(row.get(observedAtIndex).trim());
        } catch (DateTimeParseException exception) {
            issues.add(new ValidationReport.Issue(line, "OBSERVED_AT_INVALID"));
        }
        if (row.get(conceptCodeIndex).isBlank()) {
            issues.add(new ValidationReport.Issue(line, "CONCEPT_CODE_REQUIRED"));
        }
        if (row.get(valueIndex).isBlank()) {
            issues.add(new ValidationReport.Issue(line, "VALUE_REQUIRED"));
        }
    }
}
