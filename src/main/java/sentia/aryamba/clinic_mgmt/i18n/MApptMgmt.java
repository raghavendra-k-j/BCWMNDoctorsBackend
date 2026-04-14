package sentia.aryamba.clinic_mgmt.i18n;

import lombok.Getter;

public enum MApptMgmt implements Msg {


    //#region Common Appt Errors
    // Code Review: COMPLETED
    common_appt_not_found_title("Appointment Not Found"),
    common_appt_not_found_detail("We could not find this appointment."),
    common_appt_not_paid_detail("This appointment is marked as a free appointment with no payment required."),

    common_appt_payment_not_found_title("Payment Not Found"),
    common_appt_payment_not_found_detail("We are unable to find any payment details associated with this appointment."),
    //#endregion

    //#region Get Appointment Errors
    // Code Review: COMPLETED
    get_appt_failed_title("Unable to retrieve appointment"),
    get_appt_not_found_detail("The appointment you are looking for does not exist."),
    get_appt_payment_info_failed_title("Unable to retrieve appointment payment info"),
    //#endregion

    //#region Create Appointment Errors
    // Code Review: COMPLETED
    create_appt_failed_title("Failed to create appointment"),
    create_appt_amount_not_within_pg_limits("The payment amount must be between %s and %s to proceed."),
    //#endregion

    //#region Slot Availability Verification Errors
    // Code Review: COMPLETED
    verify_slot_availability_failed_title("Unable to verify slot availability"),
    //#endregion

    //#region Common Slot Errors
    // Code Review: COMPLETED
    common_slot_not_found_detail("We couldn't find this appointment slot. It may have been removed or is no longer available."),
    common_slot_not_available_detail("This time slot is no longer available. Please choose another appointment time."),
    common_slot_in_past_detail("This slot time ({0}) has already passed. Current time is {1}. Please select a future time slot."),
    common_slot_too_soon_detail("This slot is too soon. Please book at least {0} minutes in advance. The earliest available time is {1}."),
    common_slot_too_far_ahead_detail("This slot date is too far in the future. Please select a date on or before {0}."),
    common_patient_overlap_detail("Patient already has an appointment scheduled from {0} to {1}. Please select a different time slot."),
    //#endregion


    //#region Reschedule Appointment Errors
    // Code Review: COMPLETED
    reschedule_appt_failed_title("Failed to reschedule appointment"),
    reschedule_appt_not_found_detail("We couldn't find this appointment. It may have been cancelled or the reference is incorrect."),
    reschedule_appt_invalid_status_detail("This appointment cannot be rescheduled at this time. Only pending payment or confirmed appointments can be rescheduled."),
    reschedule_appt_tentative_expired_detail("The time limit to confirm this booking has expired. Please start a new appointment."),
    reschedule_appt_same_slot_detail("You've selected the same time slot. Please choose a different time to reschedule your appointment."),
    reschedule_appt_outside_window_detail("This appointment cannot be rescheduled at this time. Please reschedule at least {0} minutes before the appointment start time."),
    reschedule_appt_self_reschedule_disabled_detail("Self-rescheduling is currently not available. Please contact staff for assistance."),
    reschedule_appt_meeting_live_detail("Cannot reschedule this appointment as the video consultation is currently in progress."),
    reschedule_appt_after_both_joined_for_patient_detail("Once the consultation has started and both doctor and patient have joined, this appointment can only be rescheduled by the clinic staff. Please contact the clinic staff for help."),
    //#endregion

    //#region Complete Appointment Errors
    // Code Review: COMPLETED
    complete_appt_failed_title("Unable to mark appointment as completed"),
    complete_appt_visit_not_found_detail("No visit has been noted for this appointment. Please crate the visit to mark this appointment as complete."),
    complete_appt_status_already_completed_detail("This appointment has already been marked as completed."),
    complete_appt_status_not_confirmed_detail("Only confirmed appointments can be marked as completed."),
    complete_appt_visit_already_linked_detail("This visit is already linked to another appointment."),
    complete_appt_visit_category_required_detail("Visit category is required when providing a visit ID."),
    complete_appt_doctor_not_joined_detail("This appointment can't be completed because the doctor has not attended the online meeting. Please ask the doctor to join the meeting and try again."),
    complete_appt_patient_not_joined_detail("This appointment can't be completed because the patient has not attended the online meeting. Please ask the patient to join the meeting and try again."),
    complete_appt_none_joined_detail("This appointment can't be completed because both doctor and patient have not attended the online meeting. Please ask them to join the meeting and try again."),
    visit_link_patient_not_joined_detail("This visit can't be saved with the appointment because the patient has not attended the online meeting. Please ask the patient to join the meeting and try again."),
    //#endregion


    //#region Cancel Appointment Errors
    // Code Review: PENDING
    cancel_appt_failed_title("Unable to cancel appointment"),
    cancel_appt_invalid_status_detail("This appointment cannot be cancelled at this time."),
    cancel_appt_window_expired_detail("You can no longer cancel this appointment as the deadline ({0}) has passed. This policy helps us keep our doctors' schedules running smoothly for everyone."),
    cancel_appt_meeting_live_detail("Cannot cancel this appointment as the video consultation is currently in progress."),
    //#endregion


    //#region Accept Payment Common Errors
    // Code Review: COMPLETED
    accept_payment_invalid_pg_payment_id_detail("The provided payment ID is invalid."),
    //#endregion

    //#region Accept Payment From Webhook Errors
    // Code Review: COMPLETED
    webhook_accept_payment_failed_title("Unable to process payment notification"),
    //#endregion

    //#region Reconcile Payment Errors
    appt_payment_accept_reconcile_title("Payment synchronization failed"),
    //#endregion

    //#region Accept Payment from Client Errors
    // Code Review: COMPLETED
    appt_payment_accept_failed_title("Payment confirmation failed"),
    appt_payment_accept_sign_verification_failed_detail("For your security, this transaction was declined due to a verification mismatch. Please retry or contact support."),
    accept_payment_unknow_error_detail("An unknown error occurred while confirming payment. Please try again or contact support."),
    //#endregion

    //#region Common Cancellation Messages (prefix: appt_cancel_common_)
    appt_cancel_common_cancellation_unavailable_now_title("Cancellation unavailable right now"),
    appt_cancel_common_pg_fee_exceeds_amount("An internal error occurred while calculating refund. Please contact support."),
    appt_cancel_common_invalid_refund_percentage("An internal error occurred with refund configuration. Please contact support."),
    appt_cancel_common_cancellation_unavailable_after_patient_joined_for_patient_detail("Once the consultation has started and both doctor and patient have joined, this appointment can only be cancelled by the clinic staff. Please contact the clinic staff for help."),
    //#endregion


    //#region Cancellation Preview Messages (prefix: appt_cancel_preview_)
    appt_cancel_preview_failed_title("Unable to get cancellation preview"),
    appt_cancel_preview_not_found_detail("We couldn't find this appointment. It may have been deleted or the appointment ID is incorrect."),
    appt_cancel_common_not_in_cancellable_status_detail("This appointment cannot be cancelled at this time."),
    appt_cancel_preview_meeting_live_detail("This appointment cannot be cancelled as the video consultation is currently in progress."),
    appt_cancel_preview_meeting_started_detail("Cancellations aren't available once a consultation has started."),
    //#endregion


    //#region Refund Validation Errors
    refund_amount_cannot_be_negative("Refund amount cannot be negative."),
    refund_amount_exceeds_maximum("Refund amount cannot exceed the maximum allowed amount of {0}."),
    //#endregion


    //#region Capture Payment Errors
    capture_payment_failed_title("Failed to capture payment status"),
    capture_payment_not_found_detail("The appointment was not found."),
    capture_payment_free_appointment_detail("This is a free appointment with no payment to capture."),
    capture_payment_no_payment_entity_detail("No payment record found for this appointment."),
    capture_payment_no_pg_ref_detail("Payment order reference is missing. Please contact support."),
    capture_payment_already_processed_detail("Payment has already been processed for this appointment."),
    capture_payment_pg_error_detail("Unable to verify payment status. Please try again."),
    capture_payment_pending_detail("Payment is still pending. Please complete the payment to confirm your appointment."),
    //#endregion

    //#region Capture Appt Payment Errors
    capture_appt_payment_failed_title("Failed to capture appointment payment"),
    capture_appt_payment_free_appt_detail("Cannot capture payment for a free appointment."),
    capture_appt_payment_order_id_mismatch_detail("The provided order ID does not match our records."),
    capture_appt_payment_signature_verification_failed_detail("Payment signature verification failed. The payment may be invalid or tampered with."),
    capture_appt_payment_allowed_only_for_tentative_appt_detail("Payment can only be captured for tentative appointments with pending payment status."),
    //#endregion


    //#region Sync Payment
    sync_appt_payment_failed_title("Failed to sync payment"),
    sync_appt_payment_invalid_status_detail("Payment sync is only allowed for pending payments."),
    //#endregion


    //#region Meeting Access Errors
    meeting_access_denied_title("Meeting Access Denied"),
    meeting_invalid_participant_detail("You are not a participant of this meeting."),
    meeting_not_found_detail("The requested meeting could not be found."),
    meeting_participant_not_found_detail("The specified meeting participant could not be found."),
    meeting_already_in_meeting_title("Already In Meeting"),
    meeting_already_in_meeting_detail("You are already in an active meeting. Please end your current meeting session before joining a new one."),
    //#endregion

    //#region Payment Deadline Messages
    payment_deadline_passed("Payment deadline has passed"),
    payment_deadline_note("Complete payment before {0} ({1} remaining)"),
    //#endregion


    //#region Accept Payment Errors
    // Code Review: IN PROGRESS
    accept_payment_signature_verification_failed_detail("Payment signature verification failed. The payment may be invalid or tampered with."),
    accept_payment_free_appt_no_payment_detail("Cannot accept payment for a free appointment with no payment required."),
    common_appt_payment_record_not_found_detail("We are unable to find any payment records associated with this appointment."),
    //#endregion


    //#region Join Meeting
    join_meeting_failed_title("Unable to Join"),
    join_meeting_not_found_detail("We couldn't find this meeting. Please check your meeting link."),
    join_meeting_not_started_detail("The meeting hasn't started yet. Please wait for the host to join."),
    join_meeting_ended_by_host_detail("The meeting has been ended by the host."),
    join_meeting_appt_not_active_detail("This appointment has been completed or cancelled. The meeting cannot be reopened."),
    //#endregion

    //#region Meeting Update Last Active
    meeting_update_last_active_failed_title("Session Disconnected"),
    meeting_update_last_active_session_not_found_detail("Your session is no longer active. The meeting may have ended, or you joined from another device."),
    //#endregion

    //#region Get Meeting Details Errors
    get_meeting_not_found_title("Meeting Not Found"),
    get_meeting_details_not_found_detail("This meeting link appears to be invalid or expired. Please recheck the link."),
    //#endregion

    //#region Guest Participant Operations
    add_guest_participant_failed_title("Add Guest Failed"),
    add_guest_participant_doctor_only_detail("Only the doctor assigned to this appointment can add guests."),
    add_guest_participant_meeting_not_found_detail("The meeting details could not be verified."),
    add_guest_participant_limit_reached_detail("The maximum number of guest participants ({0}) has been reached."),


    remove_guest_participant_failed_title("Remove Guest Failed"),
    remove_guest_participant_doctor_only_detail("Only the doctor assigned to this appointment can remove guests."),
    remove_guest_participant_not_found_detail("The guest participant could not be found."),

    get_participants_failed_title("Get Participants Failed"),
    get_participants_doctor_only_detail("Only the doctor assigned to this appointment can view the participant list."),
    //#endregion

    //#region Meeting Status
    heartbeat_meeting_status_failed_title("Meeting Status Unavailable"),
    heartbeat_meeting_status_not_found_detail("This meeting link appears to be invalid or expired. Please recheck the link."),
    heartbeat_meeting_session_token_invalid_title("Meeting Disconnected"),
    heartbeat_meeting_session_token_invalid_detail("This connection was closed because you may have joined from another device or the session timed out. Please rejoin to resume."),
    heartbeat_appt_completed_title("Appointment Completed"),
    heartbeat_appt_completed_detail("This meeting has ended because the appointment has been completed."),
    //#endregion
    ;


    public static final String MEETING_SESSION_TOKEN_NOT_FOUND = "MEETING_SESSION_TOKEN_NOT_FOUND";
    public static final String MEETING_APPT_COMPLETED = "MEETING_APPT_COMPLETED";
    public static final String MEETING_CANNOT_BE_CANCELLED_DURING_CALL = "MEETING_CANNOT_BE_CANCELLED_DURING_CALL";
    public static final String MEETING_PATIENT_CAN_NOT_CANCEL_AFTER_JOIN = "MEETING_PATIENT_CAN_NOT_CANCEL_AFTER_JOIN";
    public static final String MEETING_CANNOT_BE_RESCHEDULED_DURING_CALL = "MEETING_CANNOT_BE_RESCHEDULED_DURING_CALL";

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
