package dev.voidstudio.nexo.csv;

import java.io.IOException;

/** Signals malformed quoting or delimiters, without retaining source field contents. */
public final class CsvFormatException extends IOException {
    private static final long serialVersionUID = 1L;
    private final long line;

    CsvFormatException(long line, String message) {
        super(message);
        this.line = line;
    }

    /** Returns the physical line where the malformed record ended. */
    public long line() {
        return line;
    }
}
