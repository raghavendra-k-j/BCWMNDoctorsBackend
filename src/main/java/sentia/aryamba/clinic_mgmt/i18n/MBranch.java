package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MBranch implements Msg {

    branch_not_found_title("Branch Not Found"),
    branch_not_found_details("The requested branch could not be found."),

    create_branch_failed("Create Branch Failed"),
    branch_id_required("Branch ID required"),




    update_branch_failed_title("Failed to Update Branch"),
    update_logo_failed_title("Failed to Update Logo"),
    remove_logo_failed_title("Failed to Remove Logo"),
    super_admin_create_branch_title("No access!"),
    super_admin_create_branch_details("Only Super Admin can create branch"),
    super_admin_edit_branch_details("Only Super Admin can edit branch"),
    super_admin_delete_branch_details("Only Super Admin can delete branch"),
    super_admin_branch_delete_details("Only Super Admin or Branch Admin can delete branch"),

    //#region Common Facility Errors
    common_branch_not_found_title("Branch Not Found"),
    common_branch_not_found_details("Branch does not exist."),

    common_branch_not_active_title("Branch Not Active"),
    common_branch_not_active_detail("Branch is not active."),
    //#endregion

    //#region Common Branch Errors
    // Code Review: COMPLETED

    common_branch_not_found_or_inactive_title("Invalid Branch"),
    common_branch_not_found_or_inactive_detail("Branch does not exist or is not active."),
    ;
    //#endregion


    public static final String PREFIX = "branch-mgmt.";

    @Getter
    private final String value;

    MBranch(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}
