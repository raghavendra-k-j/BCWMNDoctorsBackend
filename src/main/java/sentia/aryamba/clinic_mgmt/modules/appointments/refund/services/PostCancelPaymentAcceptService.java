package sentia.aryamba.clinic_mgmt.modules.appointments.refund.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.models.RefundCalculation;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services.ApptCancellationHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptCancellationRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptHelper;

import java.time.LocalDateTime;

/**
 * Handles refund creation when payment was received after cancellation.
 * This is for cases where the payment webhook arrives after the appointment was already cancelled.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class PostCancelPaymentAcceptService {

    private final ApptRefundRepo refundRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptCancellationRepo apptCancellationRepo;
    private final ApptHelper apptHelper;
    private final ApptCancellationHelper cancellationHelper;

    /**
     * Creates a 100% refund record for payment received after cancellation.
     * Returns the refundId for async processing.
     * Caller must have an active transaction.
     *
     * @param apptId The appointment ID
     * @return The created refund entity ID for async processing
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public Long createRefund(@NotNull Long apptId) {
        LocalDateTime now = LocalDateTime.now();

        // Fetch appointment and payment
        ApptEntity appt = apptHelper.fetchAndAssertApptById(apptId, "Post-cancel refund");
        ApptPaymentEntity payment = apptHelper.fetchAndAssertApptPaymentByApptId(apptId, "Post-cancel refund");

        // Calculate 100% refund (post-cancellation = full refund of total amount)
        RefundCalculation refundCalc = cancellationHelper.calculateRefund(
                appt.getFacilityId(),
                appt.getStartsAt(),
                now,
                payment.getTotalAmount(),
                payment.getNetAmount(),
                true // isPostCancellationRefund = true for 100% refund
        );

        // Create refund entity
        ApptRefundEntity refundEntity = ApptRefundEntity.builder()
                .facilityId(appt.getFacilityId())
                .apptId(apptId)
                .apptPaymentId(payment.getApptPaymentId())
                .status(ApptRefundStatus.PENDING)
                .refundTier(refundCalc.getRefundTier())
                .refundPercentage(refundCalc.getRefundPercentage())
                .calculatedRefundAmount(refundCalc.getCalculatedRefundAmount())
                .finalRefundAmount(refundCalc.getRefundAmount())
                .createdAt(now)
                .updatedAt(now)
                .build();

        refundEntity = refundRepo.save(refundEntity);
        Long refundId = refundEntity.getRefundId();

        // Update cancellation entity with refund reference
        apptCancellationRepo.findByApptId(apptId).ifPresent(cancellation -> {
            cancellation.setApptPgRefundId(refundId);
            cancellation.setRefundStatus(CancellationRefundStatus.CREATED);
            cancellation.setRefundTier(refundCalc.getRefundTier());
            cancellation.setRefundPercentage(refundCalc.getRefundPercentage());
            cancellation.setCalculatedRefundAmount(refundCalc.getCalculatedRefundAmount());
            cancellation.setRefundAmount(refundCalc.getRefundAmount());
            cancellation.setUpdatedAt(now);
            apptCancellationRepo.save(cancellation);
        });

        // Update payment entity flags
        payment.setIsPaymentReceived(true);
        payment.setIsPaymentReceivedPostCancel(true);
        payment.setUpdatedAt(now);
        apptPaymentRepo.save(payment);

        log.info("Created post-cancel refund for apptId: {}, refundId: {}, amount: {}",
                apptId, refundId, refundCalc.getRefundAmount());

        return refundId;
    }

    /**
     * Updates the payment approved status in database for showing user-friendly message.
     * This is called when payment was authorized but not captured for a cancelled appointment.
     * Caller must have an active transaction.
     *
     * @param apptId The appointment ID
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void updateApprovedStatus(@NotNull Long apptId) {
        LocalDateTime now = LocalDateTime.now();

        ApptPaymentEntity payment = apptHelper.fetchAndAssertApptPaymentByApptId(apptId, "Update approved status");
        payment.setIsPaymentApproved(true);
        payment.setUpdatedAt(now);
        apptPaymentRepo.save(payment);

        log.info("Updated payment approved status for apptId: {}", apptId);
    }
}
