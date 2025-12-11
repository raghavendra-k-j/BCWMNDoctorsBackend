package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MApptMgmt implements Msg {

    appt_not_found_error_title("Appointment Not Found"),
    appt_not_found_error_detail("The appointment you are looking for does not exist."),
    cancel_appt_already_cancelled_detail("The appointment has already been cancelled."),
    cancel_appt_completed_cannot_cancel_detail("Completed appointments cannot be cancelled.")
    ;

    public static final String PREFIX = "appt-mgmt.";

    private final String key;

    @Getter
    private final String value;

    MApptMgmt(String value) {
        this.key = null;
        this.value = value;
    }

    @Override
    public String getKey() {
        return key == null ? PREFIX + this.name() : key;
    }
}
