package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MFacilityMgmt implements Msg {

    facility_not_found_title("Facility Not Found"),
    facility_not_found_details("The requested facility could not be found."),

    update_facility_failed_title("Failed to Update Facility"),
    create_facility_failed_title("Failed to Create Facility"),

    update_logo_failed_title("Failed to Update Logo"),
    remove_logo_failed_title("Failed to Remove Logo"),
    super_admin_create_facility_title("No access!"),
    super_admin_create_facility_details("Only Super Admin can create facility"),
    super_admin_edit_facility_details("Only Super Admin can edit facility"),
    super_admin_delete_facility_details("Only Super Admin can delete facility"),
    super_admin_facility_delete_details("Only Super Admin or Facility Admin can delete facility"),

    //#region Common Facility Errors
    common_facility_not_found_title("Facility Not Found"),
    common_facility_not_found_details("Facility does not exist."),

    common_facility_not_active_title("Facility Not Active"),
    common_facility_not_active_detail("Facility is not active."),
    //#endregion

    //#region Common Branch Errors
    // Code Review: COMPLETED
    common_branch_not_found_title("Branch Not Found"),
    common_branch_not_found_details("Branch does not exist."),

    common_branch_not_active_title("Branch Not Active"),
    common_branch_not_active_detail("Branch is not active."),

    common_branch_not_found_or_inactive_title("Invalid Branch"),
    common_branch_not_found_or_inactive_detail("Branch does not exist or is not active."),
    ;
    //#endregion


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