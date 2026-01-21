package sentia.aryamba.clinic_mgmt.modules.appointments.models;

/**
 * Status of the payment accept action.
 * Code Review: COMPLETED
 */
public enum ApptPaymentAcceptActionStatus {
    /**
     * Payment accepted successfully.
     */
    SUCCESS,
    /**
     * Payment requires manual review.
     */
    REQUIRES_MANUAL_REVIEW
}
