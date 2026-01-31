package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

/**
 * Code Review: COMPLETED
 */
public enum MBranch implements Msg {


    //#region Common Branch Messages
    // Code Review: COMPLETED
    common_branch_not_found_detail("The branch you are looking for does not exist."),
    common_branch_inactive_detail("This branch is currently inactive and cannot be accessed."),
    common_branch_view_permission_not_available_detail("You do not have permission to view branches in this facility."),
    common_branch_facility_mismatch_detail("This branch is not associated with the selected facility."),
    common_branch_update_access_denied_detail("You do not have permission to access this branch."),
    common_branch_view_access_denied_detail("You do not have permission to view this branch."),
    //#endregion

    //#region Query Branches, Get Branch Details
    // Code Review: COMPLETED
    query_branches_failed_title("Unable to Load Branches"),
    get_branch_details_failed_title("Unable to Load Branch Details"),
    get_branch_not_found_detail("We couldn't find the requested branch. Please check if it was deleted or if the ID is correct."),
    //#endregion

    //#region Upsert Branch
    // Code Review: COMPLETED
    create_branch_failed_title("Unable to Create Branch"),
    update_branch_failed_title("Unable to Update Branch"),
    upsert_branch_name_conflict_detail("This facility already has a branch with that name. Please use a different name."),
    deactivate_branch_failed_title("Unable to Deactivate Branch"),
    deactivate_branch_already_inactive_detail("This branch is already marked as inactive."),
    //#endregion

    //#region Logo Upload
    // Code Review: COMPLETED
    upload_branch_logo_failed_title("Unable to Upload Logo"),
    upload_branch_logo_file_size("The selected image is too large. Please upload a file smaller than {0}."),
    upload_branch_logo_file_type("This file type is not supported. Please upload an image with one of these extensions: {0}."),
    upload_branch_logo_unexpected_error_detail("An unexpected error occurred while uploading the logo. Please try again later."),
    //#endregion
    ;

    public static final String PREFIX = "facility-branch.";

    private final String key;

    @Getter
    private final String value;

    MBranch(String value) {
        this.key = null;
        this.value = value;
    }

    @Override
    public String getKey() {
        return key == null ? PREFIX + this.name() : key;
    }
}