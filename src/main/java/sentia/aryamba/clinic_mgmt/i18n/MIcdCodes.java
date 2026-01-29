package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

/**
 * Code Review: COMPLETED
 */
public enum MIcdCodes implements Msg {

    get_icd_code_by_id_not_found_title("ICD Code Not Found"),
    get_icd_code_by_id_not_found_detail("We could not find the ICD code you are looking for."),

    get_icd_code_by_code_not_found_title("No Match Found"),
    get_icd_code_by_code_not_found_detail("We could not find an ICD code that matches what you entered."),

    query_icd_codes_failed_title("Unable to Load Codes"),
    query_icd_codes_failed_detail("We encountered a temporary issue while loading the ICD list. Please refresh or try again."),
    ;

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
