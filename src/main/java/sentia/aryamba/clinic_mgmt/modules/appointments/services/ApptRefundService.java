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
 * Service for refund computation  and record creation for cancelled appointments.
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

    //#region Public Methods

    /**
     * Computes the refund amount based on cancellation timing.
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
     * Creates a refund record in the database with PENDING status.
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

        // Only refund successful payments (captured payments)
        if (!ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            log.debug("No refund needed for apptId: {} - payment not captured (status: {})", apptId, payment.getStatus());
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

        // Create refund record in PENDING status
        ApptRefundEntity refund = buildRefundEntity(apptId, payment, facilityId, refundAmount, actor);
        refundRepo.save(refund);
        
        log.info("Refund record created for apptId: {}, refundId: {}, amount: {}, status: PENDING (awaiting background processing)",
                apptId, refund.getRefundId(), refundAmount);

        return refund;
    }

    //#endregion

    //#region Private Helpers

    /**
     * Calculates the final refund amount considering overrides and rules.
     */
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

    /**
     * Builds and initializes the ApptRefundEntity.
     */
    private ApptRefundEntity buildRefundEntity(
            Long apptId,
            ApptPaymentEntity payment,
            Long facilityId,
            BigDecimal refundAmount,
            CurrentActor actor) {

        ApptRefundEntity refund = new ApptRefundEntity();
        refund.setRefundUid(uidService.generateUID());
        refund.setApptId(apptId);
        refund.setApptPaymentId(payment.getApptPaymentId());
        refund.setFacilityId(facilityId);
        refund.setRefundAmount(refundAmount);
        refund.setStatus(ApptRefundStatus.PENDING);

        // Set consolidated created_by fields
        refund.setCreatedBy(actor.getId());
        refund.setCreatedByUserType(actor.getType());

        return refund;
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

    //#endregion

    //#region Legacy / Future Use

    /**
     * Calls the payment gateway to create the refund.
     * Note: Reserved for future background refund processing service.
     */
    @SuppressWarnings("unused")
    private PGRefund processPGRefund(Long facilityId, String pgPaymentId, BigDecimal amount, String receipt) {
        log.info("Processing PG refund - facilityId: {}, paymentId: {}, amount: {}", facilityId, pgPaymentId, amount);

        CreatePGRefundReq refundReq = CreatePGRefundReq.builder()
                .pgPaymentId(pgPaymentId)
                .amount(amount)
                .receipt(receipt)
                .build();

        return pgRefundService.createRefund(facilityId, refundReq);
    }

    //#endregion
}
