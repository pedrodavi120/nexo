package dev.voidstudio.nexo.dictionary;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Parsed REDCap Data Dictionary schema, indexed by variable name. */
public final class RedcapDictionary {
    private static final Map<Integer, String> IMPACT_FIELDS;
    static {
        Map<Integer, String> fields = new LinkedHashMap<>();
        fields.put(1, "form assignment");
        fields.put(2, "section header");
        fields.put(3, "field type");
        fields.put(4, "field label");
        fields.put(5, "choices/calculation");
        fields.put(6, "field note");
        fields.put(7, "validation type");
        fields.put(8, "validation minimum");
        fields.put(9, "validation maximum");
        fields.put(10, "identifier flag");
        fields.put(11, "branching logic");
        fields.put(12, "required flag");
        fields.put(13, "alignment");
        fields.put(14, "question number");
        fields.put(15, "matrix group");
        fields.put(16, "matrix ranking");
        fields.put(17, "field annotation");
        IMPACT_FIELDS = Collections.unmodifiableMap(fields);
    }
    private final LinkedHashMap<String, List<String>> fields;

    RedcapDictionary(LinkedHashMap<String, List<String>> fields) { this.fields = fields; }

    public List<DictionaryChange> compare(RedcapDictionary proposed) {
        List<DictionaryChange> changes = new ArrayList<>();
        for (var entry : fields.entrySet()) {
            String name = entry.getKey();
            if (!proposed.fields.containsKey(name)) {
                changes.add(new DictionaryChange("FIELD_REMOVED", "blocker", name, "Removing a field can discard or orphan existing values; verify project data and migration plan."));
                continue;
            }
            List<String> before = entry.getValue();
            List<String> after = proposed.fields.get(name);
            for (var changed : IMPACT_FIELDS.entrySet()) {
                int i = changed.getKey();
                if (!before.get(i).equals(after.get(i))) {
                    String severity = "review";
                    String code = switch (i) { case 3 -> "FIELD_TYPE_CHANGED"; case 5 -> "FIELD_OPTIONS_CHANGED"; case 11 -> "BRANCHING_LOGIC_CHANGED"; case 4 -> "FIELD_LABEL_CHANGED"; case 9, 8, 7 -> "VALIDATION_CHANGED"; default -> "FIELD_METADATA_CHANGED"; };
                    changes.add(new DictionaryChange(code, severity, name, changed.getValue() + " changed; review meaning, existing values, and downstream analyses."));
                }
            }
        }
        for (String name : proposed.fields.keySet()) {
            if (!fields.containsKey(name)) changes.add(new DictionaryChange("FIELD_ADDED", "info", name, "New field added; confirm form placement, requiredness, and downstream handling."));
        }
        String beforeId = fields.keySet().iterator().next();
        String afterId = proposed.fields.keySet().iterator().next();
        if (!java.util.Objects.equals(beforeId, afterId)) changes.add(new DictionaryChange("RECORD_ID_CHANGED", "blocker", afterId == null ? (beforeId == null ? "" : beforeId) : afterId, "The record identifier field changed; verify record linkage and migration before upload."));
        return List.copyOf(changes);
    }
}
