package dev.voidstudio.nexo.validation;

import java.io.PrintStream;
import java.util.List;

/** A privacy-preserving summary; it never stores the source field that triggered a rule. */
public record ValidationReport(String profileId, long recordsScanned, List<Issue> issues) {
    public ValidationReport {
        issues = List.copyOf(issues);
    }

    public boolean hasIssues() {
        return !issues.isEmpty();
    }

    public void printTo(PrintStream output) {
        output.println("profile=" + profileId);
        output.println("records=" + recordsScanned);
        output.println("issues=" + issues.size());
        for (Issue issue : issues) {
            output.println("line=" + issue.line() + " rule=" + issue.rule());
        }
    }

    /** A stable rule code and physical input line, with no source values. */
    public record Issue(long line, String rule) { }
}
