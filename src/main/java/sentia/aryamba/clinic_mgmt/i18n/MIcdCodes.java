package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

/**
 * Code Review: COMPLETED
 */
public enum MIcdCodes implements Msg {

    get_icd_code_by_id_not_found_title("ICD Code Not Found"),
    get_icd_code_by_id_not_found_detail("The requested ICD code ID was not found."),

    get_icd_code_by_code_not_found_title("ICD Code Not Found"),
    get_icd_code_by_code_not_found_detail("The requested ICD code string was not found.");

    public static final String PREFIX = "icd-codes.";

    private final String key;

    @Getter
    private final String value;

    MIcdCodes(String value) {
        this.key = null;
        this.value = value;
    }

    @Override
    public String getKey() {
        return key == null ? PREFIX + this.name() : key;
    }
}
