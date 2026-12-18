package dev.voidstudio.nexo.validation;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/** The initial Nexo profile. Header checks are heuristics, not a de-identification guarantee. */
final class ResearchCsvV1 {
    static final String PROFILE_ID = "nexo-research-csv/1";
    static final List<String> REQUIRED_COLUMNS = List.of(
            "record_key", "subject_key", "observed_at", "concept_code", "value", "unit");

    private static final Set<String> SUSPICIOUS_IDENTIFIER_COLUMNS = Set.of(
            "name", "fullname", "givenname", "firstname", "familyname", "lastname",
            "patientname", "email", "emailaddress", "phone", "phonenumber", "telephone",
            "mobile", "address", "streetaddress", "postalcode", "postcode", "zipcode",
            "cpf", "ssn", "nationalid", "mrn", "medicalrecordnumber", "recordid",
            "birthdate", "dateofbirth", "patientdob", "ipaddress", "deviceid",
            "accountnumber", "healthplanid");

    private ResearchCsvV1() { }

    static String normalizeHeader(String header) {
        return header.trim().toLowerCase(Locale.ROOT);
    }

    static boolean mayContainDirectIdentifier(String normalizedHeader) {
        String compact = normalizedHeader.replaceAll("[^a-z0-9]", "");
        return SUSPICIOUS_IDENTIFIER_COLUMNS.contains(compact)
                || compact.contains("email")
                || compact.contains("phonenumber")
                || compact.contains("telephone")
                || compact.contains("medicalrecordnumber");
    }
}
