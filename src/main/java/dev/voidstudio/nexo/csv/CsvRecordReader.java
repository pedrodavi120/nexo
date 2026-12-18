package dev.voidstudio.nexo.csv;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PushbackReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.List;

/** Streaming parser for comma-delimited records with RFC-style quoting and embedded newlines. */
public final class CsvRecordReader implements AutoCloseable {
    private final PushbackReader reader;
    private long line = 1;
    private long recordStartLine = 1;

    public CsvRecordReader(Reader reader) {
        this.reader = new PushbackReader(
                reader instanceof BufferedReader buffered ? buffered : new BufferedReader(reader), 1);
    }

    /** Reads the next record, or returns {@code null} at end of input. */
    public List<String> nextRecord() throws IOException {
        recordStartLine = line;
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean afterQuote = false;
        boolean readAny = false;

        while (true) {
            int value = reader.read();
            if (value == -1) {
                if (quoted) {
                    throw new CsvFormatException(line, "unclosed quoted field");
                }
                if (!readAny && fields.isEmpty() && field.isEmpty()) {
                    return null;
                }
                fields.add(field.toString());
                return fields;
            }
            readAny = true;
            char character = (char) value;

            if (quoted) {
                if (character == '"') {
                    int next = reader.read();
                    if (next == '"') {
                        field.append('"');
                    } else {
                        quoted = false;
                        afterQuote = true;
                        if (next != -1) {
                            reader.unread(next);
                        }
                    }
                } else if (character == '\r') {
                    consumeLineEndingInQuotedField();
                    field.append('\n');
                } else {
                    if (character == '\n') {
                        line++;
                    }
                    field.append(character);
                }
                continue;
            }

            if (afterQuote && character != ',' && character != '\r' && character != '\n') {
                throw new CsvFormatException(line, "characters after closing quote");
            }
            if (character == '"') {
                if (!field.isEmpty() || afterQuote) {
                    throw new CsvFormatException(line, "quote inside unquoted field");
                }
                quoted = true;
                continue;
            }
            if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
                afterQuote = false;
                continue;
            }
            if (character == '\r' || character == '\n') {
                consumeLineEnding(character);
                fields.add(field.toString());
                return fields;
            }
            field.append(character);
        }
    }

    /** Physical line on which the most recent record began. */
    public long recordStartLine() {
        return recordStartLine;
    }

    private void consumeLineEnding(char first) throws IOException {
        if (first == '\r') {
            int next = reader.read();
            if (next != '\n' && next != -1) {
                reader.unread(next);
            }
        }
        line++;
    }

    private void consumeLineEndingInQuotedField() throws IOException {
        int next = reader.read();
        if (next != '\n' && next != -1) {
            reader.unread(next);
        }
        line++;
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}
