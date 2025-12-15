package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MApptMgmt implements Msg {

    appt_not_found_error_title("Appointment Not Found"),
    appt_not_found_error_detail("The appointment you are looking for does not exist."),
    cancel_appt_already_cancelled_detail("The appointment has already been cancelled."),
    cancel_appt_completed_cannot_cancel_detail("Completed appointments cannot be cancelled."),


    //#region Create Appointment Errors
    create_appt_failed_title("Failed to create appointment"),
    create_appt_amount_not_within_pg_limits("The payment amount must be between %s and %s to proceed."),
    //#endregion


    //#region Common Slot Errors
    common_slot_not_found_detail("We couldn't find this appointment slot. It may have been removed or is no longer available."),
    common_slot_not_available_detail("This time slot is no longer available. Please choose another appointment time."),
    common_slot_in_past_detail("This appointment time ({0}) has already passed. Current time is {1}. Please select a future time slot."),
    common_slot_too_soon_detail("This appointment is too soon. Please book at least {0} minutes in advance. The earliest available time is {1}."),
    common_slot_too_far_ahead_detail("This appointment date is too far in the future. Please select a date on or before {0}."),
    common_patient_overlap_detail("Patient already has an appointment scheduled from {0} to {1}. Please select a different time slot."),
    //#endregion


    //#region Reschedule Appointment Errors
    reschedule_appt_failed_title("Failed to reschedule appointment"),
    reschedule_appt_not_found_detail("The appointment to reschedule was not found."),
    reschedule_appt_invalid_status_detail("Only tentative or confirmed appointments can be rescheduled."),
    reschedule_appt_same_slot_detail("Cannot reschedule to the same time slot. Please select a different slot."),
    reschedule_appt_outside_window_detail("This appointment cannot be rescheduled at this time. Please reschedule at least {0} minutes before the appointment start time."),
    //#endregion


    //#region Cancel Appointment Errors
    cancel_appt_failed_title("Failed to cancel appointment"),
    cancel_appt_not_found_detail("We couldn't find this appointment. It may have been deleted or the appointment ID is incorrect."),
    cancel_appt_invalid_status_detail("This appointment cannot be cancelled because it has already been completed, cancelled, or is no longer active."),
    cancel_appt_outside_window_detail("Cancellation deadline has passed. Appointments must be cancelled at least {0} minutes before the scheduled time."),
    cancel_appt_not_own_appointment_detail("You can only cancel appointments that belong to you."),
    //#endregion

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
