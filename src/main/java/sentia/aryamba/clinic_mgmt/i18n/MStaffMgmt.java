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

