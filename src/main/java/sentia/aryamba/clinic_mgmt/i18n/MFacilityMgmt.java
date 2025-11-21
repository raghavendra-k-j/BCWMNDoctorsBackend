package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MFacilityMgmt implements Msg {

    facility_not_found_title("Staff Not Found"),
    facility_not_found_details("The requested staff could not be found."),
    ;

    public static final String PREFIX = "facility-mgmt.";

    @Getter
    private final String value;

    MFacilityMgmt(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}