package sentia.aryamba.clinic_mgmt.modules.appointments.refund.services;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.CancellationRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptCancellationRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.CreatePgRefundReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgRefund;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgRefundService;

/**
 * Service responsible for executing refunds via Razorpay API after transaction commit.
 * This service is called asynchronously from a thread pool executor.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class ApptRefundExecutorService {

    private final ApptRefundRepo apptRefundRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptCancellationRepo apptCancellationRepo;
    private final PgRefundService pgRefundService;

    /**
     * Executes refund via Razorpay API.
     * This method runs in a separate transaction (REQUIRES_NEW) to isolate from parent transaction.
     * Fire-and-forget: No retry on failure.
     *
     * @param refundId The ID of the ApptRefundEntity to process
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void executeRefund(@NotNull Long refundId) {
        log.info("Starting refund execution for refundId: {}", refundId);

        // Fetch refund entity
        ApptRefundEntity refundEntity = apptRefundRepo.findById(refundId)
                .orElseThrow(() -> {
                    log.error("Refund entity not found for refundId: {}", refundId);
                    return new IllegalStateException("Refund entity not found: " + refundId);
                });

        // Skip if not in PENDING status
        if (!ApptRefundStatus.PENDING.equals(refundEntity.getStatus())) {
            log.warn("Refund {} is not in PENDING status (current: {}), skipping", refundId, refundEntity.getStatus());
            return;
        }

        // Fetch payment entity for PG payment ID
        ApptPaymentEntity paymentEntity = apptPaymentRepo.findById(refundEntity.getApptPaymentId())
                .orElseThrow(() -> {
                    log.error("Payment entity not found for apptPaymentId: {}", refundEntity.getApptPaymentId());
                    return new IllegalStateException("Payment entity not found: " + refundEntity.getApptPaymentId());
                });

        String pgPaymentId = paymentEntity.getPgPaymentId();
        if (pgPaymentId == null || pgPaymentId.isBlank()) {
            log.error("PG Payment ID is null/blank for payment: {}", paymentEntity.getApptPaymentId());
            markRefundFailed(refundEntity, refundEntity.getApptId());
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // Update status to PROCESSING
        refundEntity.setStatus(ApptRefundStatus.PROCESSING);
        refundEntity.setUpdatedAt(now);
        apptRefundRepo.save(refundEntity);

        try {
            // Build refund request
            CreatePgRefundReq refundReq = new CreatePgRefundReq();
            refundReq.setPgPaymentId(pgPaymentId);
            refundReq.setAmount(refundEntity.getFinalRefundAmount());
            refundReq.setReceipt(generateRefundReceipt(refundEntity));
            refundReq.setNotes(buildRefundNotes(refundEntity));

            // Call Razorpay API
            PgRefund pgRefund = pgRefundService.createRefund(refundEntity.getFacilityId(), refundReq);

            // Update status to SUCCESS
            refundEntity.setStatus(ApptRefundStatus.SUCCESS);
            refundEntity.setPgRefundId(pgRefund.getPgRefundId());
            refundEntity.setUpdatedAt(LocalDateTime.now());
            apptRefundRepo.save(refundEntity);

            // Update cancellation entity refund status
            updateCancellationRefundStatus(refundEntity.getApptId(), CancellationRefundStatus.COMPLETED);

            log.info("Refund successful for refundId: {}, pgRefundId: {}", refundId, pgRefund.getPgRefundId());

        } catch (Exception e) {
            log.error("Refund failed for refundId: {}, error: {}", refundId, e.getMessage(), e);
            markRefundFailed(refundEntity, refundEntity.getApptId());
        }
    }

    /**
     * Marks the refund as failed and updates cancellation status.
     */
    private void markRefundFailed(ApptRefundEntity refundEntity, Long apptId) {
        refundEntity.setStatus(ApptRefundStatus.FAILED);
        refundEntity.setUpdatedAt(LocalDateTime.now());
        apptRefundRepo.save(refundEntity);

        updateCancellationRefundStatus(apptId, CancellationRefundStatus.FAILED);
    }

    /**
     * Updates the refund status in the cancellation entity.
     */
    private void updateCancellationRefundStatus(Long apptId, CancellationRefundStatus status) {
        apptCancellationRepo.findByApptId(apptId).ifPresent(cancellation -> {
            cancellation.setRefundStatus(status);
            if (CancellationRefundStatus.COMPLETED.equals(status)) {
                cancellation.setRefundedAt(LocalDateTime.now());
            }
            cancellation.setUpdatedAt(LocalDateTime.now());
            apptCancellationRepo.save(cancellation);
        });
    }

    /**
     * Generates a unique receipt ID for the refund.
     */
    private String generateRefundReceipt(ApptRefundEntity refundEntity) {
        return "refund_" + refundEntity.getApptId();
    }

    /**
     * Builds notes map for the refund request.
     */
    private Map<String, String> buildRefundNotes(ApptRefundEntity refundEntity) {
        Map<String, String> notes = new HashMap<>();
        notes.put("apptId", String.valueOf(refundEntity.getApptId()));
        notes.put("refundId", String.valueOf(refundEntity.getRefundId()));
        notes.put("refundTier", refundEntity.getRefundTier() != null ? refundEntity.getRefundTier().getValue() : "");
        return notes;
    }
}
