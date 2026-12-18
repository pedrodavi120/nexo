package dev.voidstudio.nexo;

import dev.voidstudio.nexo.csv.CsvRecordReader;
import dev.voidstudio.nexo.validation.DatasetValidator;
import dev.voidstudio.nexo.validation.ValidationReport;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class NexoTest {
    public static void main(String[] args) throws Exception {
        validatesRowsWithoutIncludingValuesInTheReport();
        flagsDirectIdentifiersAndMalformedTimestamps();
        rejectsDuplicateHeadersAndRecordKeys();
        reportsMalformedCsvWithoutItsContents();
        parsesQuotedCommasAndNewlines();
    }

    private static void validatesRowsWithoutIncludingValuesInTheReport() throws Exception {
        Path file = Files.createTempFile("nexo-valid-", ".csv");
        try {
            Files.writeString(file,
                    "record_key,subject_key,observed_at,concept_code,value,unit\n"
                    + "r-1,s-opaque,2026-01-03T12:00:00Z,LAB-X,4.2,mg/L\n");
            ValidationReport report = new DatasetValidator().validate(file);
            assert report.profileId().equals("nexo-research-csv/1");
            assert report.recordsScanned() == 1;
            assert !report.hasIssues();
        } finally {
            Files.deleteIfExists(file);
        }
    }

    private static void flagsDirectIdentifiersAndMalformedTimestamps() throws Exception {
        Path identifierFile = Files.createTempFile("nexo-identifier-", ".csv");
        try {
            Files.writeString(identifierFile,
                    "record_key,subject_key,observed_at,concept_code,value,unit,email\n"
                    + "private-id,s-opaque,tomorrow,LAB-X,4.2,mg/L,person@example.test\n");
            ValidationReport report = new DatasetValidator().validate(identifierFile);
            String rendered = report.issues().toString();
            assert report.issues().size() == 1;
            assert rendered.contains("SUSPECTED_IDENTIFIER_COLUMN");
            assert !rendered.contains("private-id");
            assert !rendered.contains("person@example.test");
        } finally {
            Files.deleteIfExists(identifierFile);
        }

        Path timestampFile = Files.createTempFile("nexo-timestamp-", ".csv");
        try {
            Files.writeString(timestampFile,
                    "record_key,subject_key,observed_at,concept_code,value,unit\n"
                    + "private-id,s-opaque,tomorrow,LAB-X,4.2,mg/L\n");
            ValidationReport report = new DatasetValidator().validate(timestampFile);
            assert report.issues().size() == 1;
            assert report.issues().get(0).rule().equals("OBSERVED_AT_INVALID");
        } finally {
            Files.deleteIfExists(timestampFile);
        }
    }

    private static void parsesQuotedCommasAndNewlines() throws Exception {
        try (CsvRecordReader csv = new CsvRecordReader(
                new StringReader("a,b\n\"one, two\",\"line one\nline two\"\n"))) {
            assert csv.nextRecord().equals(java.util.List.of("a", "b"));
            assert csv.nextRecord().equals(java.util.List.of("one, two", "line one\nline two"));
            assert csv.nextRecord() == null;
        }
    }

    private static void rejectsDuplicateHeadersAndRecordKeys() throws Exception {
        Path duplicateHeader = Files.createTempFile("nexo-header-", ".csv");
        try {
            Files.writeString(duplicateHeader,
                    "record_key,subject_key,observed_at,concept_code,value,unit,subject_key\n");
            ValidationReport report = new DatasetValidator().validate(duplicateHeader);
            assert report.issues().stream().anyMatch(issue -> issue.rule().equals("DUPLICATE_COLUMN"));
        } finally {
            Files.deleteIfExists(duplicateHeader);
        }

        Path duplicateKey = Files.createTempFile("nexo-key-", ".csv");
        try {
            Files.writeString(duplicateKey,
                    "record_key,subject_key,observed_at,concept_code,value,unit\n"
                    + "opaque-a,subject-a,2026-01-03T12:00:00Z,LAB-X,4.2,mg/L\n"
                    + "opaque-a,subject-b,2026-01-03T13:00:00Z,LAB-X,4.3,mg/L\n");
            ValidationReport report = new DatasetValidator().validate(duplicateKey);
            assert report.issues().stream().anyMatch(issue -> issue.rule().equals("DUPLICATE_RECORD_KEY"));
            assert !report.issues().toString().contains("opaque-a");
        } finally {
            Files.deleteIfExists(duplicateKey);
        }
    }

    private static void reportsMalformedCsvWithoutItsContents() throws Exception {
        Path malformed = Files.createTempFile("nexo-malformed-", ".csv");
        try {
            Files.writeString(malformed,
                    "record_key,subject_key,observed_at,concept_code,value,unit\n"
                    + "opaque-a,subject-a,2026-01-03T12:00:00Z,LAB-X,\"secret");
            ValidationReport report = new DatasetValidator().validate(malformed);
            assert report.issues().stream().anyMatch(issue -> issue.rule().equals("CSV_SYNTAX_INVALID"));
            assert !report.issues().toString().contains("secret");
        } finally {
            Files.deleteIfExists(malformed);
        }
    }
}
