package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MApptMgmt implements Msg {

    appt_not_found_error_title("Appointment Not Found"),
    appt_not_found_error_detail("The appointment you are looking for does not exist."),
    cancel_appt_already_cancelled_detail("The appointment has already been cancelled."),
    cancel_appt_completed_cannot_cancel_detail("Completed appointments cannot be cancelled."),

    create_appt_failed_title("Failed to create appointment"),
    common_slot_not_available_detail("The selected time slot is not available."),
    common_slot_not_found_detail("The selected time slot was not found."),
    create_appt_doctor_not_found("The doctor for this slot was not found."),
    create_appt_patient_overlap("Patient already has an appointment during this time."),

    reschedule_appt_failed_title("Failed to reschedule appointment"),
    reschedule_appt_not_found("The appointment to reschedule was not found."),
    reschedule_appt_invalid_status("Only tentative or confirmed appointments can be rescheduled."),
    reschedule_appt_same_slot("Cannot reschedule to the same slot."),
    reschedule_appt_outside_window("The appointment cannot be rescheduled at this time. Please ensure you reschedule at least %d minutes before the appointment."),

    cancel_appt_failed_title("Failed to cancel appointment"),
    cancel_appt_not_found("The appointment to cancel was not found."),
    cancel_appt_invalid_status("Only tentative or confirmed appointments can be cancelled."),
    cancel_appt_outside_window("The appointment cannot be cancelled at this time. Please ensure you cancel at least %d minutes before the appointment."),

    create_appt_invalid_payment_amount("Invalid payment amount: %s"),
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
