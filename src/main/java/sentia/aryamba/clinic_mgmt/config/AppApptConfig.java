package sentia.aryamba.clinic_mgmt.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Application level appointment configurations
 * Code Review: COMPLETED
 */
@Getter
@Component
public class AppApptConfig {

    public static final String APPT_PG_APPT_ID_KEY = "appointmentId";
    public static final String APPT_PG_PAYMENT_ID_KEY = "appointmentPaymentId";

    /**
     * Minimum amount in INR required for payment gateway order.
     * Amounts below this will be rejected.
     * Default: ₹1
     */
    @Value("${appointment.payment.min-pg-amount:1}")
    private BigDecimal apptMinPgAmt;

    /**
     * Maximum amount in INR allowed for payment gateway order.
     * Amounts above this will be rejected.
     * Default: ₹50,000
     */
    @Value("${appointment.payment.max-pg-amount:50000}")
    private BigDecimal apptMaxPgAmt;

    /**
     * Minimum amount in INR required for refund.
     * Amounts below this will be ineligible for refund.
     * Default: ₹1
     */
    @Value("${appointment.payment.min-refund-amount:1}")
    private BigDecimal apptMinRefundAmt;
    /**
     * Maximum number of guest participants allowed in a meeting.
     * Default: 5
     */
    @Value("${appointment.meeting.max-guest-participants:5}")
    private int maxGuestParticipants;

    /**
     * Whether to require key participants to have joined before completing online appointments.
     * Default: true (check enabled)
     * Set to false for testing purposes to bypass the check.
     */
    @Value("${appointment.completion.require-participants-joined:true}")
    private boolean requireParticipantsJoined;

    /**
     * Whether to block saving a visit when it is linked to an online appointment
     * and the patient has not attended the online meeting.
     * Default: true.
     */
    @Value("${appointment.visit.restrict-saving-if-patient-not-joined:true}")
    private boolean restrictSavingVisitIfPatientNotJoined;

    /**
     * Whether to block appointment modifications (cancel/reschedule) when meeting is live for staff.
     * Default: true (validation enabled)
     */
    @Value("${appointment.meeting.block-modify-if-live-staff:true}")
    private boolean blockModifyIfMeetingLiveStaff;

    /**
     * Whether to block appointment modifications (cancel/reschedule) when meeting is live for patient.
     * Default: true (validation enabled)
     */
    @Value("${appointment.meeting.block-modify-if-live-patient:true}")
    private boolean blockModifyIfMeetingLivePatient;

    //#region Scheduler Configuration

    /**
     * TODO: Use proper Configuration Here instead of this
     * SpEL expression for slot auto-release scheduler interval.
     * Property: appointments.scheduler.slot-release-interval-ms
     * Default: 120000ms (2 minutes)
     * <p>
     * Note: Must be a compile-time constant for @Scheduled annotation.
     */
    public static final String SLOT_RELEASE_INTERVAL_SPEL = "${appointments.scheduler.slot-release-interval-ms:120000}";

    //#endregion

}
