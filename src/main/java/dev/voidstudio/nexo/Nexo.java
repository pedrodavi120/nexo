package dev.voidstudio.nexo;

import dev.voidstudio.nexo.validation.DatasetValidator;
import dev.voidstudio.nexo.validation.ValidationReport;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

/** Command-line entry point for Nexo's local research-data validator. */
public final class Nexo {
    private Nexo() { }

    public static void main(String[] args) {
        if (args.length != 2 || !args[0].equals("validate")) {
            System.err.println("Usage: nexo validate <dataset.csv>");
            System.exit(2);
        }

        try {
            ValidationReport report = new DatasetValidator().validate(Path.of(args[1]));
            report.printTo(System.out);
            if (report.hasIssues()) {
                System.exit(1);
            }
        } catch (IOException | InvalidPathException exception) {
            System.err.println("Could not read dataset or parse its CSV structure.");
            System.exit(2);
        }
    }
}
