package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePGRefundReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGRefund;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGRefundService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service for refund computation, record creation, and payment gateway processing for cancelled appointments.
 *
 * <h2>Responsibilities</h2>
 * <ul>
 *   <li>Computes refund amount based on cancellation timing and configuration</li>
 *   <li>Creates refund records and processes them via the payment gateway synchronously</li>
 *   <li>Supports staff override of refund amount</li>
 * </ul>
 *
 * <h2>Refund Calculation</h2>
 * <pre>
 * 1. Determine refund percentage:
 *    - If now < fullRefundCutoff: 100% (full refund)
 *    - Else: partialRefundPercentage from config
 *
 * 2. Calculate refund:
 *    refundAmount = paymentAmount × percentage%
 *
 * 3. Staff can override:
 *    - customRefundAmount: Uses this instead of computed (capped at paymentAmount)
 * </pre>
 *
 * <h2>Configuration Keys</h2>
 * <ul>
 *   <li>{@code appointments.full-refund-window-minutes} - Default: 1440 (24h)</li>
 *   <li>{@code appointments.partial-refund-percentage} - Default: 50</li>
 *   <li>{@code appointments.staff-can-edit-refund} - Default: true</li>
 * </ul>
 *
 * <h2>Edge Cases</h2>
 * <ul>
 *   <li>Free appointments: No refund created</li>
 *   <li>No payment: No refund created</li>
 *   <li>Unsuccessful payment: No refund created</li>
 *   <li>Missing pgPaymentId: No refund created (legacy data)</li>
 *   <li>Refund already exists: Returns existing record</li>
 *   <li>Final refund ≤ 0: No refund record created</li>
 * </ul>
 *
 * @see CancelApptService
 * @see ApptRefundEntity
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class ApptRefundService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo paymentRepo;
    private final ApptRefundRepo refundRepo;
    private final ApptConfigHelper apptConfigHelper;
    private final UIDService uidService;
    private final PGRefundService pgRefundService;

    /**
     * Computes the refund amount based on cancellation timing.
     * @return refund amount (may be 0 if no refund applicable)
     */
    public BigDecimal computeRefundAmount(
            BigDecimal paymentAmount,
            LocalDateTime appointmentStartTime,
            Long facilityId) {

        int fullRefundWindowMinutes = apptConfigHelper.getFullRefundWindowMinutes(facilityId);
        LocalDateTime fullRefundCutoff = appointmentStartTime.minusMinutes(fullRefundWindowMinutes);
        boolean isFullRefund = LocalDateTime.now().isBefore(fullRefundCutoff);

        int percentage = isFullRefund ? 100 : apptConfigHelper.getPartialRefundPercentage(facilityId);

        return paymentAmount
                .multiply(BigDecimal.valueOf(percentage))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * Creates a refund record and processes it via the payment gateway synchronously.
     * 
     * <p>This method runs within the cancellation transaction. If the PG refund fails,
     * the exception propagates up, causing the cancellation to rollback.</p>
     * 
     * @param apptId the appointment ID
     * @param actor the current actor (staff or patient)
     * @param customRefundAmount optional custom refund amount (staff only)
     * @return the created refund entity, or null if no refund applicable
     * @throws sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException if PG refund fails
     */
    @SuppressWarnings("UnusedReturnValue")
    public ApptRefundEntity createRefundRequest(
            @NotNull Long apptId,
            @NotNull CurrentActor actor,
            BigDecimal customRefundAmount) {

        // Validate appointment eligibility for refund
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null || Boolean.TRUE.equals(appt.getIsFreeAppointment()) || appt.getPaymentId() == null) {
            log.debug("No refund needed for apptId: {} - free appointment or no payment", apptId);
            return null;
        }

        // Fetch the payment record
        ApptPaymentEntity payment = paymentRepo.findById(appt.getPaymentId())
                .orElseThrow(() -> new DataInConsistentException("Payment not found for paymentId: " + appt.getPaymentId()));

        // Only refund successful payments
        if (!ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            log.debug("No refund needed for apptId: {} - payment not successful", apptId);
            return null;
        }

        // Require pgPaymentId for refund processing
        if (payment.getPgPaymentId() == null) {
            log.warn("Cannot process refund for apptId: {} - no pgPaymentId stored", apptId);
            return null;
        }

        // Check if refund already exists
        Optional<ApptRefundEntity> existingRefund = refundRepo.findByAppointmentId(apptId);
        if (existingRefund.isPresent()) {
            log.debug("Refund already exists for apptId: {}", apptId);
            return existingRefund.get();
        }

        // Determine refund amount
        Long facilityId = appt.getFacilityId();
        BigDecimal refundAmount = calculateRefundAmount(actor, customRefundAmount, payment, appt, facilityId);

        // Skip if refund = 0
        if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.debug("No refund needed for apptId: {} - refund amount is zero", apptId);
            return null;
        }

        // Create refund record
        ApptRefundEntity refund = buildRefundEntity(apptId, payment, facilityId, refundAmount, actor);

        // Process refund via payment gateway synchronously
        PGRefund pgRefund = processPGRefund(facilityId, payment.getPgPaymentId(), refundAmount, refund.getRefundUid());

        // Update refund record with PG response
        refund.setPgRefundRefId(pgRefund.getPgRefundId());
        refund.setStatus(mapPGRefundStatus(pgRefund.getStatus()));

        refundRepo.save(refund);
        log.info("Refund created for apptId: {}, refundId: {}, pgRefundId: {}, status: {}",
                apptId, refund.getRefundId(), pgRefund.getPgRefundId(), refund.getStatus());

        return refund;
    }

    // #region Private Helpers

    private BigDecimal calculateRefundAmount(
            CurrentActor actor,
            BigDecimal customRefundAmount,
            ApptPaymentEntity payment,
            ApptEntity appt,
            Long facilityId) {

        if (actor.getType().isStaff() && customRefundAmount != null && apptConfigHelper.isStaffCanEditRefund(facilityId)) {
            return customRefundAmount.min(payment.getTotalAmount()).max(BigDecimal.ZERO);
        }
        return computeRefundAmount(payment.getTotalAmount(), appt.getStartsAt(), facilityId);
    }

    private ApptRefundEntity buildRefundEntity(
            Long apptId,
            ApptPaymentEntity payment,
            Long facilityId,
            BigDecimal refundAmount,
            CurrentActor actor) {

        ApptRefundEntity refund = new ApptRefundEntity();
        refund.setRefundUid(uidService.generateUID());
        refund.setAppointmentId(apptId);
        refund.setApptPaymentId(payment.getApptPaymentId());
        refund.setFacilityId(facilityId);
        refund.setRefundAmount(refundAmount);
        refund.setRefundReason("Appointment cancelled");
        refund.setStatus(ApptRefundStatus.PENDING);

        if (actor.getType().isStaff()) {
            refund.setInitiatedByStaffId(actor.getId());
        } else if (actor.getType().isPatient()) {
            refund.setInitiatedByPatientId(actor.getId());
        }

        return refund;
    }

    /**
     * Calls the payment gateway to create the refund.
     * Throws PaymentGatewayException if the refund fails, causing transaction rollback.
     */
    private PGRefund processPGRefund(Long facilityId, String pgPaymentId, BigDecimal amount, String receipt) {
        log.info("Processing PG refund - facilityId: {}, paymentId: {}, amount: {}", facilityId, pgPaymentId, amount);

        CreatePGRefundReq refundReq = CreatePGRefundReq.builder()
                .pgPaymentId(pgPaymentId)
                .amount(amount)
                .receipt(receipt)
                .build();

        return pgRefundService.createRefund(facilityId, refundReq);
    }

    /**
     * Maps PG refund status to local ApptRefundStatus.
     */
    private ApptRefundStatus mapPGRefundStatus(PGRefundStatus pgStatus) {
        if (pgStatus == null) {
            return ApptRefundStatus.PENDING;
        }
        return switch (pgStatus) {
            case PROCESSED -> ApptRefundStatus.SUCCESS;
            case FAILED -> ApptRefundStatus.FAILED;
            case PENDING -> ApptRefundStatus.PENDING;
        };
    }

    // #endregion
}
