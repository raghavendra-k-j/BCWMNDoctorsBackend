package sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.Severity;
import sentia.aryamba.clinic_mgmt.modules.appointments.paymentaccept.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGEventType;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgWebhookEvent;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;

@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class AcceptPaymentFromWebhookService {

    private final PgOrderService pgOrderService;
    private final ApptPaymentRepo apptPaymentRepo;
    private final AcceptPaymentService acceptPaymentService;

    /**
     * Accept payment based on PG webhook event.
     * Code Review: COMPLETED
     */
    public void acceptPayment(@NotBlank String jsonPayload, @NotBlank String signature, @NotNull PgWebhookEvent pgWebhookEvent) {
        // Verify request and extract PG Payment
        VerifyPgWebhookResult verifyResult = verifyRequestAndGetPgPayment(jsonPayload, pgWebhookEvent, signature);
        if (verifyResult == null) {
            log.debug("Webhook: Verification failed or not a payment authorized event. Ignoring.");
            return;
        }
        // Proceed to accept payment
        Long apptId = verifyResult.apptId();

        try {
            acceptPaymentService.accept(apptId);
            log.debug("Webhook: Payment accepted successfully for appointment ID: {}", apptId);
        } catch (PaymentAlreadyAcceptedException e) {
            // Idempotent handling: payment already accepted
            log.debug("Webhook: Payment already accepted for appointment ID: {}", apptId);
        } catch (NoSuccessfulPaymentException | RefundExistsBeforeAcceptException | PaymentUnknowException e) {
            throw new IllegalStateException("Webhook: Failed to accept payment for appointment ID: " + apptId, e);
        } catch (FreeApptException e) {
            throw new IllegalStateException("Webhook: Free appointment should not trigger payment acceptance.", e);
        }
    }

    /**
     * Verify the webhook request and extract PG Payment details.
     * * Code Review: COMPLETED
     */
    private VerifyPgWebhookResult verifyRequestAndGetPgPayment(String rawJsonPayload, PgWebhookEvent pgWebhookEvent, String signature) {
        // Make sure it's a PAYMENT_AUTHORIZED event
        if (!PGEventType.PAYMENT_AUTHORIZED.equals(pgWebhookEvent.getEventType())) {
            log.debug("Webhook: Ignoring event type: {}", pgWebhookEvent.getEventType());
            return null;
        }

        // Extract PG Payment
        PgPayment pgPayment = pgWebhookEvent.getPayment();
        if (pgPayment == null) {
            log.debug("Webhook: Payment details missing in webhook event");
            return null;
        }

        String pgOrderId = StringUtils.trimToNull(pgPayment.getPgOrderId());
        if (pgOrderId == null) {
            log.debug("Webhook: pgOrderId missing in payment details");
            return null;
        }

        // Find Facility ID from PG Order ID
        Long facilityId = apptPaymentRepo.findFacilityIdByPgOrderId(pgOrderId).orElse(null);
        if (facilityId == null) {
            log.debug("Webhook: Facility ID not found for PG Order ID: {}", pgOrderId);
            return null;
        }

        // Verify Signature
        boolean signatureValid = pgOrderService.verifyWebhookSignature(facilityId, rawJsonPayload, signature);
        if (!signatureValid) {
            log.debug("Webhook: Invalid signature for PG Order ID: {}", pgOrderId);
            return null;
        }

        // Find Appointment ID from PG Order ID
        Long apptId = apptPaymentRepo.findApptIdByPgOrderId(pgOrderId).orElse(null);
        if (apptId == null) {
            var ex = new DataIntegrityException("Appointment ID not found for PG Order ID in webhook verification.");
            ex.addDataItem("pgOrderId", pgOrderId);
            ex.setSeverity(Severity.CRITICAL);
            throw ex;
        }

        return new VerifyPgWebhookResult(facilityId, apptId, pgPayment);
    }

    /**
     * Record DTO for holding results of PG webhook verification.
     * Code Review: COMPLETED
     */
    private record VerifyPgWebhookResult(Long facilityId, Long apptId, PgPayment pgPayment) {
    }
    //#endregion


}
