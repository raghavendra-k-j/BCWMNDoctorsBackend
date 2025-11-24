package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MFacilityMgmt implements Msg {

    facility_not_found_title("Facility Not Found"),
    facility_not_found_details("The requested facility could not be found."),
    update_facility_failed_title("Failed to Update Facility"),
    update_logo_failed_title("Failed to Update Logo"),
    remove_logo_failed_title("Failed to Remove Logo");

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