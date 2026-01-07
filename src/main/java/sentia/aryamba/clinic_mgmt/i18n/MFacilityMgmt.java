package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MFacilityMgmt implements Msg {

    facility_not_found_title("Facility Not Found"),
    facility_not_found_details("The requested facility could not be found."),
    update_facility_failed_title("Failed to Update Facility"),
    update_logo_failed_title("Failed to Update Logo"),
    remove_logo_failed_title("Failed to Remove Logo"),
    super_admin_create_facility_title("No access!"),
    super_admin_create_facility_details("Only Super Admin can create facility"),
    super_admin_edit_facility_details("Only Super Admin can edit facility"),
    super_admin_delete_facility_details("Only Super Admin can delete facility"),
    super_admin_facility_delete_details("Only Super Admin or Facility Admin can delete facility");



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