package sentia.aryamba.clinic_mgmt.modules.appointments.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptRefundConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptRefundStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRefundRepo;
import sentia.aryamba.clinic_mgmt.modules.pg.models.PGRefundRes;
import sentia.aryamba.clinic_mgmt.modules.pg.services.PGRefundService;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduler for processing pending refunds asynchronously.
 * 
 * <h3>How it works:</h3>
 * <ol>
 *   <li>Runs every 5 minutes</li>
 *   <li>Fetches PENDING refunds where nextRetryAt <= NOW</li>
 *   <li>For each refund, calls Razorpay refund API</li>
 *   <li>Updates status based on response</li>
 *   <li>Failed refunds are scheduled for retry with exponential backoff</li>
 * </ol>
 * 
 * <h3>Retry Strategy:</h3>
 * <p>Uses exponential backoff: 5min → 15min → 45min → 135min → 405min</p>
 * <p>Formula: delayMinutes = BASE_DELAY * 3^attempts</p>
 * <p>After MAX_RETRY_ATTEMPTS (5), status is set to FAILED</p>
 * 
 * <h3>Concurrency Safety:</h3>
 * <p>Uses PESSIMISTIC_WRITE lock to prevent concurrent processing of same refund.</p>
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class RefundProcessingScheduler {

    private final ApptRefundRepo refundRepo;
    private final ApptPaymentRepo paymentRepo;
    private final PGRefundService pgRefundService;

    /**
     * Processes pending refunds every 5 minutes.
     */
    @Scheduled(fixedRate = 300000) // 5 minutes
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public void processRefunds() {
        log.debug("Starting refund processing check at {}", LocalDateTime.now());

        LocalDateTime now = LocalDateTime.now();
        
        // Query uses PESSIMISTIC_WRITE to prevent concurrent processing
        List<ApptRefundEntity> pendingRefunds = refundRepo.findPendingRefundsForProcessing(now);

        if (pendingRefunds.isEmpty()) {
            log.debug("No pending refunds to process");
            return;
        }

        log.info("Found {} pending refunds to process", pendingRefunds.size());

        int successCount = 0;
        int failedCount = 0;
        int retryCount = 0;

        for (ApptRefundEntity refund : pendingRefunds) {
            try {
                RefundResult result = processSingleRefund(refund);
                switch (result) {
                    case SUCCESS -> successCount++;
                    case FAILED -> failedCount++;
                    case RETRY -> retryCount++;
                }
            } catch (Exception e) {
                log.error("Unexpected error processing refund {}", refund.getRefundId(), e);
                handleProcessingError(refund, "Unexpected error: " + e.getMessage());
                failedCount++;
            }
        }

        log.info("Refund processing completed: success={}, failed={}, retry={}, total={}", 
                successCount, failedCount, retryCount, pendingRefunds.size());
    }

    private enum RefundResult {
        SUCCESS, FAILED, RETRY
    }

    private RefundResult processSingleRefund(ApptRefundEntity refund) {
        log.debug("Processing refund {} for appointment {}", refund.getRefundId(), refund.getAppointmentId());

        // Get the payment to find the PG payment ID
        ApptPaymentEntity payment = paymentRepo.findById(refund.getApptPaymentId()).orElse(null);
        if (payment == null) {
            log.error("Payment {} not found for refund {}", refund.getApptPaymentId(), refund.getRefundId());
            markAsFailed(refund, "Payment record not found");
            return RefundResult.FAILED;
        }

        String pgPaymentId = payment.getPgRefId();
        if (pgPaymentId == null || pgPaymentId.isBlank()) {
            log.error("No PG payment ID for payment {} (refund {})", payment.getApptPaymentId(), refund.getRefundId());
            markAsFailed(refund, "No payment gateway reference found - payment may not be completed");
            return RefundResult.FAILED;
        }

        // Call Razorpay refund API
        PGRefundRes response = pgRefundService.initiateRefund(refund, pgPaymentId);

        // Update refund based on response
        refund.setLastAttemptedAt(LocalDateTime.now());
        refund.setAttempts(refund.getAttempts() + 1);

        if (response.isSuccess()) {
            // Refund accepted by PG
            refund.setStatus(ApptRefundStatus.PROCESSING);
            refund.setPgRefundId(response.getRefundId());
            refund.setPgStatus(response.getStatus());
            refund.setPgResponseJson(response.getRawResponse());
            
            // If status is already "processed", mark as SUCCESS
            if ("processed".equalsIgnoreCase(response.getStatus())) {
                refund.setStatus(ApptRefundStatus.SUCCESS);
                refund.setProcessedAt(LocalDateTime.now());
            }
            
            refundRepo.save(refund);
            log.info("Refund {} initiated successfully - pgRefundId: {}, status: {}", 
                    refund.getRefundId(), response.getRefundId(), response.getStatus());
            
            return RefundResult.SUCCESS;
        } else {
            // Refund failed
            return handleFailedAttempt(refund, response.getErrorMessage());
        }
    }

    private RefundResult handleFailedAttempt(ApptRefundEntity refund, String errorMessage) {
        refund.setFailedReason(errorMessage);
        refund.setPgResponseJson(errorMessage);

        if (refund.getAttempts() >= ApptRefundConst.MAX_RETRY_ATTEMPTS) {
            // Max retries reached - mark as FAILED
            markAsFailed(refund, "Max retry attempts reached. Last error: " + errorMessage);
            return RefundResult.FAILED;
        } else {
            // Schedule for retry with exponential backoff
            int delayMinutes = calculateBackoffDelay(refund.getAttempts());
            refund.setNextRetryAt(LocalDateTime.now().plusMinutes(delayMinutes));
            refundRepo.save(refund);
            
            log.warn("Refund {} failed attempt {}/{}, will retry in {} minutes. Error: {}", 
                    refund.getRefundId(), refund.getAttempts(), ApptRefundConst.MAX_RETRY_ATTEMPTS, 
                    delayMinutes, errorMessage);
            
            return RefundResult.RETRY;
        }
    }

    private void handleProcessingError(ApptRefundEntity refund, String errorMessage) {
        refund.setAttempts(refund.getAttempts() + 1);
        refund.setLastAttemptedAt(LocalDateTime.now());
        handleFailedAttempt(refund, errorMessage);
    }

    private void markAsFailed(ApptRefundEntity refund, String reason) {
        refund.setStatus(ApptRefundStatus.FAILED);
        refund.setFailedReason(reason);
        refund.setNextRetryAt(null);
        refundRepo.save(refund);
        
        log.error("Refund {} marked as FAILED: {}", refund.getRefundId(), reason);
        
        // TODO: Create support ticket or send alert for manual review
    }

    /**
     * Calculates exponential backoff delay.
     * Formula: BASE_DELAY * 3^attempts
     * Attempts 1-5: 5min, 15min, 45min, 135min, 405min
     */
    private int calculateBackoffDelay(int attempts) {
        return (int) (ApptRefundConst.BASE_RETRY_DELAY_MINUTES * Math.pow(3, attempts - 1));
    }
}
