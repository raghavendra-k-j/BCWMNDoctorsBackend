package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Service to handle refund logic for cancelled appointments.
 * 
 * <p>This service creates refund records that are processed asynchronously
 * by the {@link sentia.aryamba.clinic_mgmt.modules.appointments.scheduler.RefundProcessingScheduler}.
 * 
 * <h3>Flow:</h3>
 * <ol>
 *   <li>CancelApptService calls createRefundRequest()</li>
 *   <li>This creates a PENDING refund record in database</li>
 *   <li>Returns immediately - cancellation is complete from user's perspective</li>
 *   <li>RefundProcessingScheduler picks up PENDING refunds and processes with PG</li>
 * </ol>
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptRefundService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo paymentRepo;
    private final ApptRefundRepo refundRepo;
    private final UIDService uidService;

    /**
     * Creates a refund request for a cancelled appointment.
     * The refund will be processed asynchronously by the scheduler.
     *
     * @param apptId The appointment ID
     * @param actor The actor who initiated the refund (staff or patient)
     * @return The created refund entity, or null if no refund needed
     */
    public ApptRefundEntity createRefundRequest(@NotNull Long apptId, @NotNull CurrentActor actor) {
        log.debug("Creating refund request for apptId: {}", apptId);

        // Fetch appointment
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null) {
            log.warn("Appointment {} not found for refund", apptId);
            return null;
        }

        // Skip refund for free appointments (no payment was ever created)
        if (Boolean.TRUE.equals(appt.getIsFreeAppointment())) {
            log.debug("Appointment {} is a free appointment - no refund needed", apptId);
            return null;
        }

        // Fetch payment
        Optional<ApptPaymentEntity> paymentOpt = paymentRepo.findFirstByApptIdOrderByCreatedAtDesc(apptId);
        if (paymentOpt.isEmpty()) {
            log.debug("No payment found for apptId: {} - no refund needed", apptId);
            return null;
        }
        ApptPaymentEntity payment = paymentOpt.get();

        // Only refund successful payments
        if (!ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            log.debug("Payment for apptId: {} is not SUCCESS (status: {}) - no refund needed", 
                    apptId, payment.getStatus());
            return null;
        }

        // Compute refund amount
        BigDecimal refundAmount = computeRefundAmount(appt, payment, actor);
        if (refundAmount == null || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            log.debug("Computed refund amount is zero or negative for apptId: {} - no refund", apptId);
            return null;
        }

        // Check if refund already exists
        Optional<ApptRefundEntity> existingRefund = refundRepo.findByAppointmentId(apptId);
        if (existingRefund.isPresent()) {
            log.warn("Refund already exists for apptId: {} - refundId: {}", 
                    apptId, existingRefund.get().getRefundId());
            return existingRefund.get();
        }

        // Create refund entity
        ApptRefundEntity refund = new ApptRefundEntity();
        refund.setRefundUid(uidService.generateUID());
        refund.setAppointmentId(apptId);
        refund.setApptPaymentId(payment.getApptPaymentId());
        refund.setFacilityId(appt.getFacilityId());
        refund.setRefundAmount(refundAmount);
        refund.setRefundReason("Appointment cancelled");
        refund.setStatus(ApptRefundStatus.PENDING);
        refund.setAttempts(0);
        refund.setNextRetryAt(null); // Immediate processing

        // Set who initiated the refund
        if (actor.getType().isStaff()) {
            refund.setInitiatedByStaffId(actor.getId());
        } else if (actor.getType().isPatient()) {
            refund.setInitiatedByPatientId(actor.getId());
        }

        refundRepo.save(refund);
        log.info("Created refund request - refundId: {}, apptId: {}, amount: {}", 
                refund.getRefundId(), apptId, refundAmount);

        return refund;
    }

    /**
     * Creates a refund request with a custom refund amount.
     * Used for staff-initiated refunds where staff can specify the amount.
     *
     * @param apptId The appointment ID
     * @param customRefundAmount Custom refund amount (null to use computed)
     * @param actor The staff actor
     * @return The created refund entity
     */
    public ApptRefundEntity createRefundRequestWithCustomAmount(
            @NotNull Long apptId, 
            BigDecimal customRefundAmount, 
            @NotNull CurrentActor actor) {
        
        if (customRefundAmount != null && customRefundAmount.compareTo(BigDecimal.ZERO) > 0) {
            log.debug("Creating refund with custom amount {} for apptId: {}", customRefundAmount, apptId);
            
            // Fetch appointment and payment
            ApptEntity appt = apptRepo.findById(apptId).orElse(null);
            if (appt == null) {
                log.warn("Appointment {} not found for refund", apptId);
                return null;
            }

            Optional<ApptPaymentEntity> paymentOpt = paymentRepo.findFirstByApptIdOrderByCreatedAtDesc(apptId);
            if (paymentOpt.isEmpty()) {
                log.debug("No payment found for apptId: {} - no refund needed", apptId);
                return null;
            }
            ApptPaymentEntity payment = paymentOpt.get();

            // Validate amount doesn't exceed payment
            if (customRefundAmount.compareTo(payment.getTotalAmount()) > 0) {
                log.warn("Custom refund amount {} exceeds payment amount {} for apptId: {}", 
                        customRefundAmount, payment.getTotalAmount(), apptId);
                customRefundAmount = payment.getTotalAmount();
            }

            // Check if refund already exists
            Optional<ApptRefundEntity> existingRefund = refundRepo.findByAppointmentId(apptId);
            if (existingRefund.isPresent()) {
                log.warn("Refund already exists for apptId: {}", apptId);
                return existingRefund.get();
            }

            // Create refund entity
            ApptRefundEntity refund = new ApptRefundEntity();
            refund.setRefundUid(uidService.generateUID());
            refund.setAppointmentId(apptId);
            refund.setApptPaymentId(payment.getApptPaymentId());
            refund.setFacilityId(appt.getFacilityId());
            refund.setRefundAmount(customRefundAmount);
            refund.setRefundReason("Staff-initiated refund");
            refund.setStatus(ApptRefundStatus.PENDING);
            refund.setAttempts(0);
            refund.setNextRetryAt(null);
            refund.setInitiatedByStaffId(actor.getId());

            refundRepo.save(refund);
            log.info("Created custom refund request - refundId: {}, apptId: {}, amount: {}", 
                    refund.getRefundId(), apptId, customRefundAmount);

            return refund;
        }
        
        // Fall back to computed amount
        return createRefundRequest(apptId, actor);
    }

    /**
     * Compute the refund amount for a cancelled appointment.
     * 
     * <p>Currently returns full payment amount. Future implementation may consider:
     * <ul>
     *   <li>Cancellation window (how close to appointment time)</li>
     *   <li>Cancellation policy per facility</li>
     *   <li>Partial refund rules</li>
     * </ul>
     *
     * @param appt The appointment entity
     * @param payment The payment entity
     * @param actor Who cancelled (staff may get different rules than patient)
     * @return The computed refund amount
     */
    private BigDecimal computeRefundAmount(ApptEntity appt, ApptPaymentEntity payment, CurrentActor actor) {
        // TODO: Implement actual refund computation based on cancellation policy
        // For now, return full payment amount
        return payment.getTotalAmount();
    }

    // ============================================
    // DEPRECATED METHODS - Kept for compatibility
    // ============================================

    /**
     * @deprecated Use {@link #createRefundRequest(Long, CurrentActor)} instead.
     */
    @Deprecated
    public BigDecimal computeRefundAmount(@NotNull Long apptId) {
        log.debug("Computing refund amount for apptId: {}", apptId);
        Optional<ApptPaymentEntity> paymentOpt = paymentRepo.findFirstByApptIdOrderByCreatedAtDesc(apptId);
        return paymentOpt.map(ApptPaymentEntity::getTotalAmount).orElse(BigDecimal.ZERO);
    }

    /**
     * @deprecated Use {@link #createRefundRequest(Long, CurrentActor)} instead.
     */
    @Deprecated
    public void processPatientCancellationRefund(@NotNull Long apptId) {
        log.warn("DEPRECATED: processPatientCancellationRefund called for apptId: {}. " +
                "Refunds are now processed asynchronously.", apptId);
    }

    /**
     * @deprecated Use {@link #createRefundRequestWithCustomAmount(Long, BigDecimal, CurrentActor)} instead.
     */
    @Deprecated
    public void processStaffCancellationRefund(@NotNull Long apptId, BigDecimal refundAmount, @NotNull Long staffId) {
        log.warn("DEPRECATED: processStaffCancellationRefund called for apptId: {}. " +
                "Refunds are now processed asynchronously.", apptId);
    }
}
