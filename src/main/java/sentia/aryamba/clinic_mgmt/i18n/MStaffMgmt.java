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

    doctor_not_found_details("The staff member could not be found or is not registered as a doctor.");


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