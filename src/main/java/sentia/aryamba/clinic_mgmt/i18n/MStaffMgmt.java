package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MStaffMgmt implements Msg {

    staff_id_required("Staff ID is required."),
    get_staff_details_failed_title("Staff Not Found"),
    get_staff_details_failed_details("The staff details you are looking for could not be found."),

    create_staff_failed_title("Create Staff Failed"),


    update_staff_failed_title("Update Staff Failed"),

    staff_not_found_title("Staff Not Found"),
    staff_not_found_details("The requested staff could not be found."),

    remove_profile_picture_failed_title("Couldn't Remove Profile Picture"),
    update_profile_picture_failed_title("Couldn't Update Profile Picture"),
    update_reg_certificate_failed_title("Couldn't Update Certificate"),
    remove_reg_certificate_failed_title("Couldn't Remove Certificate"),
    update_digital_signature_failed_title("Couldn't Update Signature"),
    remove_digital_signature_failed_title("Couldn't Remove Signature"),

    doctor_not_found_details("The staff member could not be found or is not registered as a doctor."),
    doctor_fee_default_exists_title("Active Default Fee Exists"),
    doctor_fee_default_exists_details("An active default fee already exists for the doctor with id {0}."),
    doctor_fee_custom_exists_title("Active Custom Fee Exists"),
    doctor_fee_custom_exists_details("An active custom fee already exists for the doctor with id {0}."),
    doctor_fee_min_max_required_for_custom_details("minAmount and maxAmount are required for custom fees."),
    doctor_fee_min_greater_than_max_details("minAmount cannot be greater than maxAmount."),
    doctor_fee_amount_out_of_range_custom_details("amount must be between minAmount and maxAmount for custom fees."),
    doctor_fee_min_max_not_allowed_details("minAmount and maxAmount can only be specified for custom fees."),
    staff_inactive_title("Staff Inactive"),
    staff_inactive_details("The requested staff is currently inactive and cannot perform this operation."),

    upsert_staff_username_conflict_details("The username is already taken within this facility and branch."),
    upsert_staff_email_conflict_details("The email is already taken within this facility and branch."),
    upsert_staff_phone_conflict_details("The phone number is already taken within this facility and branch."),

    //#region Common Staff Errors
    common_staff_not_found_title("Staff Not Found"),
    common_staff_not_found_details("Staff member does not exist."),

    common_staff_not_active_title("Staff Not Active"),
    common_staff_not_active_detail("Staff member is not active."),

    common_staff_not_doctor_title("Staff Is Not A Doctor"),
    common_staff_not_doctor_detail("This staff member is not registered as a doctor."),

    common_self_account_not_found_title("Account Not Found"),
    common_self_account_not_found_details("Your account does not exist."),

    common_self_account_not_active_title("Account Not Active"),
    common_self_account_not_active_detail("Your account is not active."),
    //#endregion


    //#region Update Doctor Profile
    update_doctor_profile_failed_title("Failed to Update Doctor Profile"),
    update_doctor_profile_not_a_doctor_details("The staff member is not registered as a doctor."),
    //#endregion

    //#region Change Password
    change_password_failed_title("Password change failed"),
    change_password_current_password_incorrect_details("The password you entered doesn't match your current password."),
    //#endregion

    deactivate_staff_super_admin_title("Unable to Deactivate Staff"),
    deactivate_staff_super_admin_detail("Staff with super admin role cannot be deactivated."),

    create_staff_super_admin_title("Cannot Assign Super Admin Role"),
    create_staff_super_admin_detail("Only super admins can create staff with the super admin role."),

    ;


    public static final String PREFIX = "staff-mgmt.";

    @Getter
    private final String value;

    MStaffMgmt(String value) {
        this.value = value;
    }

    @Override
    public String getKey() {
        return PREFIX + this.name();
    }
}