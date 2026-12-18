package dev.voidstudio.nexo;

import dev.voidstudio.nexo.dictionary.DictionaryChange;
import dev.voidstudio.nexo.dictionary.RedcapDictionary;
import dev.voidstudio.nexo.dictionary.RedcapDictionaryReader;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

/** Local read-only change-impact preflight for REDCap Data Dictionaries. */
public final class Nexo {
    private Nexo() { }

    public static void main(String[] args) {
        if (args.length == 1 && (args[0].equals("--help") || args[0].equals("-h"))) { help(); return; }
        if (args.length < 4 || !args[0].equals("dictionary") || !args[1].equals("diff")) { help(); System.exit(2); }
        String format = "human";
        String failOn = "review";
        for (int i = 4; i < args.length; i++) {
            if (args[i].equals("--format") && i + 1 < args.length) format = args[++i];
            else if (args[i].equals("--fail-on") && i + 1 < args.length) failOn = args[++i];
            else { System.err.println("Invalid option."); System.exit(2); }
        }
        if (!List.of("human", "json", "sarif").contains(format) || !List.of("none", "review", "blocker").contains(failOn)) {
            System.err.println("Invalid format or fail threshold."); System.exit(2);
        }
        try {
            RedcapDictionaryReader reader = new RedcapDictionaryReader();
            RedcapDictionary before = reader.read(Path.of(args[2]));
            RedcapDictionary after = reader.read(Path.of(args[3]));
            List<DictionaryChange> changes = before.compare(after);
            print(changes, format);
            String threshold = failOn;
            boolean fail = changes.stream().anyMatch(change -> switch (threshold) {
                case "blocker" -> change.severity().equals("blocker");
                case "review" -> !change.severity().equals("info");
                default -> false;
            });
            if (fail) System.exit(1);
        } catch (IOException | InvalidPathException exception) {
            System.err.println("Could not read dictionaries or parse their CSV structure.");
            System.exit(2);
        }
    }

    private static void print(List<DictionaryChange> changes, String format) {
        if (format.equals("json")) {
            System.out.println("{\"schema\":\"nexo-redcap-dictionary-diff/1\",\"changes\":[" + String.join(",", changes.stream().map(DictionaryChange::json).toList()) + "]}");
        } else if (format.equals("sarif")) {
            System.out.println(sarif(changes));
        } else {
            if (changes.isEmpty()) System.out.println("No schema changes detected.");
            for (DictionaryChange change : changes) System.out.printf("%s %s %s: %s%n", change.severity().toUpperCase(), change.code(), change.field(), change.summary());
            System.out.printf("Summary: %d changes; review the proposed dictionary before upload.%n", changes.size());
        }
    }

    private static String sarif(List<DictionaryChange> changes) {
        String rules = String.join(",", changes.stream().map(DictionaryChange::code).distinct()
                .map(code -> "{\"id\":\"" + esc(code) + "\"}").toList());
        String results = String.join(",", changes.stream().map(change -> "{\"ruleId\":\"" + esc(change.code()) + "\",\"level\":\"" + switch (change.severity()) { case "blocker" -> "error"; case "info" -> "note"; default -> "warning"; } + "\",\"properties\":{\"severity\":\"" + esc(change.severity()) + "\"},\"message\":{\"text\":\"" + esc(change.field() + ": " + change.summary()) + "\"}}").toList());
        return "{\"version\":\"2.1.0\",\"$schema\":\"https://json.schemastore.org/sarif-2.1.0.json\",\"runs\":[{\"tool\":{\"driver\":{\"name\":\"Nexo\",\"rules\":[" + rules + "]}},\"results\":[" + results + "]}]}";
    }

    private static String esc(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t"); }

    private static void help() {
        System.out.println("Nexo — REDCap Data Dictionary change-impact preflight\n\nUsage:\n  nexo dictionary diff <current.csv> <proposed.csv> [--format human|json|sarif] [--fail-on none|review|blocker]\n\nRead-only and local. Compares schema metadata; does not connect to REDCap or inspect records.");
    }
}
