package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.config.PGConfig;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptCapturePaymentService;

/**
 * Service for handling Razorpay webhook events.
 *
 * <h2>Supported Events</h2>
 * <ul>
 *   <li><b>order.paid:</b> Triggered when payment is completed for an order</li>
 * </ul>
 *
 * <h2>Security</h2>
 * <p>Verifies webhook signature using Razorpay's secret key to prevent spoofing.</p>
 *
 * <h2>Usage</h2>
 * <p>Razorpay sends webhook events to our endpoint. We verify the signature,
 * extract the order/appointment details, and sync the payment status.</p>
 *
 * @see ApptCapturePaymentService#syncPaymentFromWebhook(Long)
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class RazorpayWebhookService {

    private final PGConfig pgConfig;
    private final ApptCapturePaymentService apptCapturePaymentService;

    /**
     * Processes a Razorpay webhook event.
     *
     * @param payload   The raw JSON payload from Razorpay
     * @param signature The X-Razorpay-Signature header value
     * @return true if event was processed successfully, false otherwise
     */
    public boolean processWebhook(String payload, String signature) {
        log.info("Received Razorpay webhook event");

        // Verify signature if webhook secret is configured
        if (!verifySignature(payload, signature)) {
            log.error("Webhook signature verification failed");
            return false;
        }

        try {
            JSONObject event = new JSONObject(payload);
            String eventType = event.optString("event", "");
            
            log.info("Processing webhook event: {}", eventType);

            // Handle different event types
            return switch (eventType) {
                case "order.paid" -> handleOrderPaid(event);
                case "payment.captured" -> handlePaymentCaptured(event);
                default -> {
                    log.debug("Ignoring unhandled event type: {}", eventType);
                    yield true; // Return true to acknowledge receipt (don't retry)
                }
            };
        } catch (Exception e) {
            log.error("Failed to process webhook event", e);
            return false;
        }
    }

    /**
     * Verifies the Razorpay webhook signature.
     *
     * @param payload   The raw JSON payload
     * @param signature The signature from X-Razorpay-Signature header
     * @return true if signature is valid or webhook secret is not configured
     */
    private boolean verifySignature(String payload, String signature) {
        String webhookSecret = pgConfig.getWebhookSecret();
        
        // If webhook secret is not configured, skip verification (development mode)
        if (webhookSecret == null || webhookSecret.isEmpty()) {
            log.warn("Webhook secret not configured - skipping signature verification");
            return true;
        }

        if (signature == null || signature.isEmpty()) {
            log.error("Missing X-Razorpay-Signature header");
            return false;
        }

        try {
            return Utils.verifyWebhookSignature(payload, signature, webhookSecret);
        } catch (Exception e) {
            log.error("Error verifying webhook signature", e);
            return false;
        }
    }

    /**
     * Handles the order.paid event.
     * Extracts appointment ID from order notes and syncs payment status.
     *
     * @param event The parsed webhook event
     * @return true if handled successfully
     */
    private boolean handleOrderPaid(JSONObject event) {
        try {
            JSONObject payloadObj = event.optJSONObject("payload");
            if (payloadObj == null) {
                log.warn("order.paid event missing payload");
                return true;
            }

            JSONObject orderEntity = payloadObj.optJSONObject("order");
            if (orderEntity == null) {
                log.warn("order.paid event missing order entity");
                return true;
            }

            JSONObject order = orderEntity.optJSONObject("entity");
            if (order == null) {
                log.warn("order.paid event missing order.entity");
                return true;
            }

            // Extract appointment ID from order notes
            Long apptId = extractAppointmentId(order);
            if (apptId == null) {
                log.warn("order.paid event - could not extract appointmentId from notes");
                return true; // Acknowledge but don't process
            }

            log.info("order.paid: Syncing payment for apptId: {}", apptId);
            return apptCapturePaymentService.syncPaymentFromWebhook(apptId);

        } catch (Exception e) {
            log.error("Error handling order.paid event", e);
            return false;
        }
    }

    /**
     * Handles the payment.captured event.
     * Extracts appointment ID from payment notes and syncs payment status.
     *
     * @param event The parsed webhook event
     * @return true if handled successfully
     */
    private boolean handlePaymentCaptured(JSONObject event) {
        try {
            JSONObject payloadObj = event.optJSONObject("payload");
            if (payloadObj == null) {
                log.warn("payment.captured event missing payload");
                return true;
            }

            JSONObject paymentEntity = payloadObj.optJSONObject("payment");
            if (paymentEntity == null) {
                log.warn("payment.captured event missing payment entity");
                return true;
            }

            JSONObject payment = paymentEntity.optJSONObject("entity");
            if (payment == null) {
                log.warn("payment.captured event missing payment.entity");
                return true;
            }

            // Extract appointment ID from payment notes
            Long apptId = extractAppointmentIdFromNotes(payment.optJSONObject("notes"));
            if (apptId == null) {
                log.warn("payment.captured event - could not extract appointmentId from notes");
                return true; // Acknowledge but don't process
            }

            log.info("payment.captured: Syncing payment for apptId: {}", apptId);
            return apptCapturePaymentService.syncPaymentFromWebhook(apptId);

        } catch (Exception e) {
            log.error("Error handling payment.captured event", e);
            return false;
        }
    }

    /**
     * Extracts the appointment ID from order or payment notes.
     */
    private Long extractAppointmentId(JSONObject order) {
        JSONObject notes = order.optJSONObject("notes");
        return extractAppointmentIdFromNotes(notes);
    }

    /**
     * Extracts appointment ID from notes object.
     */
    private Long extractAppointmentIdFromNotes(JSONObject notes) {
        if (notes == null) {
            return null;
        }

        // Try to get appointmentId from notes
        String apptIdStr = notes.optString("appointmentId", null);
        if (apptIdStr != null && !apptIdStr.isEmpty()) {
            try {
                return Long.parseLong(apptIdStr);
            } catch (NumberFormatException e) {
                log.warn("Invalid appointmentId in notes: {}", apptIdStr);
            }
        }

        return null;
    }
}
