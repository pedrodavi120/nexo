package dev.voidstudio.nexo.dictionary;

/** One deterministic change-impact finding. Cell contents are never included. */
public record DictionaryChange(String code, String severity, String field, String summary) {
    public String json() {
        return "{\"code\":\"" + esc(code) + "\",\"severity\":\"" + esc(severity) + "\",\"field\":\"" + esc(field) + "\",\"summary\":\"" + esc(summary) + "\"}";
    }
    private static String esc(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t"); }
}
