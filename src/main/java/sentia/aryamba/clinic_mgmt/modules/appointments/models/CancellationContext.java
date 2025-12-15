package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Context information for appointment cancellation.
 * <p>
 * This model is returned by the <code>GET /appointments/{apptId}/cancellation-context</code>
 * endpoint to provide the UI with all information needed to display the cancellation modal.
 *
 * <h3>Usage Flow:</h3>
 * <ol>
 *   <li>UI calls the cancellation-context endpoint before showing cancel dialog</li>
 *   <li>If <code>canCancel = false</code>, display the <code>cannotCancelReason</code> message</li>
 *   <li>If <code>canCancel = true</code>, show refund details and cancellation options</li>
 *   <li>For staff: show edit options if <code>staffCanEditRefund = true</code></li>
 * </ol>
 *
 * <h3>Refund Calculation:</h3>
 * <pre>
 * If now < fullRefundCutoff:
 *     refundPercentage = 100%
 *     baseRefundAmount = paymentAmount × 100%
 * Else:
 *     refundPercentage = partialRefundPercentage (from config)
 *     baseRefundAmount = paymentAmount × partialRefundPercentage%
 *
 * finalRefundAmount = baseRefundAmount - processingFee
 * </pre>
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Cancellation context for UI preview including eligibility and refund details")
public class CancellationContext {

    // #region Cancellation Eligibility

    @Schema(description = "Server timestamp when this context was computed (use for display, not client-side calculation)")
    private LocalDateTime computedAt;

    @Schema(description = "Whether the appointment can be cancelled by this actor")
    private boolean canCancel;

    @Schema(description = "Reason why cancellation is not allowed (if canCancel = false)")
    private String cannotCancelReason;

    @Schema(description = "Deadline by which cancellation must be done (null if no restriction)")
    private LocalDateTime cancellationDeadline;

    @Schema(description = "Minimum lead time required for cancellation in minutes")
    private int cancellationLeadTimeMinutes;

    // #endregion

    // #region Appointment Info

    @Schema(description = "Appointment ID")
    private Long apptId;

    @Schema(description = "Appointment start date and time")
    private LocalDateTime appointmentStartTime;

    @Schema(description = "Current status of the appointment (e.g., TENTATIVE, CONFIRMED)")
    private String appointmentStatus;

    // #endregion

    // #region Refund Window Info

    @Schema(description = "Deadline for full refund eligibility")
    private LocalDateTime fullRefundCutoff;

    @Schema(description = "Full refund window in minutes (from configuration)")
    private int fullRefundWindowMinutes;

    @Schema(description = "True if current time is before fullRefundCutoff (eligible for 100% refund)")
    private boolean isWithinFullRefundWindow;

    @Schema(description = "Minutes remaining until appointment start time")
    private int minutesUntilAppointment;

    // #endregion

    // #region Payment Info

    @Schema(description = "True if this is a free appointment (no payment required)")
    private boolean isFreeAppointment;

    @Schema(description = "True if a successful payment exists for this appointment")
    private boolean hasPayment;

    @Schema(description = "Original payment amount (null if no payment)")
    private BigDecimal paymentAmount;

    // #endregion

    // #region Refund Computation (only populated if hasPayment = true)

    @Schema(description = "Refund percentage (100 for full, or partial percentage from config)")
    private int refundPercentage;

    @Schema(description = "Refund amount before processing fee deduction")
    private BigDecimal baseRefundAmount;

    @Schema(description = "Processing fee to be deducted from refund")
    private BigDecimal processingFee;

    @Schema(description = "Final refund amount after processing fee (baseRefundAmount - processingFee)")
    private BigDecimal finalRefundAmount;

    @Schema(description = "True if finalRefundAmount > 0 (a refund will be created)")
    private boolean refundApplicable;

    // #endregion

    // #region Staff Options

    @Schema(description = "True if staff can override the computed refund amount")
    private boolean staffCanEditRefund;

    @Schema(description = "True if staff can waive the processing fee (for hospital mistakes)")
    private boolean staffCanWaiveProcessingFee;

    // #endregion
}
