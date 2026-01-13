package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Context information for appointment cancellation preview.
 * Provides eligibility, refund calculation details, and options for the UI.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CancellationContext {

    //#region Cancellation Eligibility

    /**
     * Server timestamp when this context was computed.
     */
    private LocalDateTime computedAt;

    /**
     * Whether the appointment can be cancelled by this actor.
     */
    private boolean canCancel;

    /**
     * Reason why cancellation is not allowed (if canCancel = false).
     */
    private String cannotCancelReason;

    /**
     * Deadline by which cancellation must be done (null if no restriction).
     */
    private LocalDateTime cancellationDeadline;

    /**
     * Minimum lead time required for cancellation in minutes.
     */
    private int cancellationLeadTimeMinutes;

    //#endregion

    //#region Appointment Info

    /**
     * Appointment ID.
     */
    private Long apptId;

    /**
     * Appointment start date and time.
     */
    private LocalDateTime appointmentStartTime;

    /**
     * Current status of the appointment.
     */
    private ApptStatus appointmentStatus;

    //#endregion

    //#region Refund Window Info

    /**
     * Deadline for full refund eligibility.
     */
    private LocalDateTime fullRefundCutoff;

    /**
     * Full refund window in minutes.
     */
    private int fullRefundWindowMinutes;

    /**
     * True if eligible for 100% refund.
     */
    private boolean isWithinFullRefundWindow;

    /**
     * Minutes remaining until appointment start time.
     */
    private int minutesUntilAppointment;

    //#endregion

    //#region Payment Info

    /**
     * True if this is a free appointment.
     */
    private boolean isFreeAppointment;

    /**
     * True if a successful payment exists.
     */
    private boolean hasPayment;

    /**
     * Original payment amount.
     */
    private BigDecimal paymentAmount;

    //#endregion

    //#region Refund Computation

    /**
     * Refund percentage (100 or partial).
     */
    private int refundPercentage;

    /**
     * Refund amount based on percentage.
     */
    private BigDecimal baseRefundAmount;

    /**
     * Final refund amount.
     */
    private BigDecimal finalRefundAmount;

    /**
     * True if a refund will be created.
     */
    private boolean refundApplicable;

    //#endregion

    //#region Staff Options

    /**
     * True if staff can override the refund amount.
     */
    private boolean staffCanEditRefund;

    //#endregion
}
