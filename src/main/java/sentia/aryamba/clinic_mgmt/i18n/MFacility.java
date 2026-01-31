package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

/**
 * Code Review: COMPLETED
 */
public enum MFacility implements Msg {

    //#region Common Facility Messages
    // Code Review: COMPLETED
    common_facility_not_found_detail("The facility you are looking for does not exist."),
    common_facility_update_access_denied_detail("You do not have permission to update this facility."),
    common_facility_view_access_denied_detail("You do not have permission to view this facility."),
    //#endregion

    //#region Get, Update Facility
    // Code Review: COMPLETED
    update_facility_failed_title("Unable to Update Facility"),
    get_facility_details_failed_title("Unable to Load Facility Details"),
    //#endregion

    //#region Logo Upload
    // Code Review: COMPLETED
    upload_facility_logo_failed_title("Unable to Upload Logo"),
    remove_facility_logo_failed_title("Unable to Remove Logo"),
    upload_facility_logo_file_size("The selected image is too large. Please upload a file smaller than {0}."),
    upload_facility_logo_file_type("This file type is not supported. Please upload an image with one of these extensions: {0}."),
    upload_facility_logo_unexpected_error_detail("An unexpected error occurred while uploading the logo. Please try again later."),
    //#endregion

    //#region Deactivate Facility
    // Code Review: COMPLETED
    deactivate_facility_failed_title("Unable to Deactivate Facility"),
    deactivate_facility_already_inactive_detail("This facility is already marked as inactive."),
    //#endregion
    ;

    public static final String PREFIX = "facility-core.";

    private final String key;

    @Getter
    private final String value;

    MFacility(String value) {
        this.key = null;
        this.value = value;
    }

    @Override
    public String getKey() {
        return key == null ? PREFIX + this.name() : key;
    }
}
