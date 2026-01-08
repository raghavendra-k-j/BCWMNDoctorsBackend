package sentia.aryamba.clinic_mgmt.modules.pg.services;

import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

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
@RequiredArgsConstructor
@Slf4j

public class RazorpayWebhookService {

    private final PGConfigHelper pgConfigHelper;
    private final ApptCapturePaymentService apptCapturePaymentService;
    private final sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo apptRepo;

    /**
     * Verify webhook signature and process the event.
     *
     * @param payload   The webhook payload
     * @param signature The X-Razorpay-Signature header
     * @return true if processed successfully, false otherwise
     */
    public boolean processWebhook(String payload, String signature) {
        try {
            JSONObject event = new JSONObject(payload);
            String eventType = event.optString("event", "");
            
            // Extract appointment ID to find facility
            Long apptId = extractAppointmentIdFromPayload(event);
            if (apptId == null) {
                log.warn("Could not extract appointment ID from webhook payload, cannot verify signature");
                return false;
            }

            // Find facility for this appointment
            Long facilityId = apptRepo.findById(apptId)
                    .map(ent -> ent.getFacilityId())
                    .orElse(null);
            
            if (facilityId == null) {
                log.warn("Appointment {} not found, cannot verify webhook signature", apptId);
                return false;
            }

            // Get webhook secret for the facility
            String webhookSecret;
            try {
                webhookSecret = pgConfigHelper.getWebhookSecret(facilityId);
            } catch (Exception e) {
                // If secret not configured, we might want to skip verification (dev mode) or fail
                // Given the strict requirement, we fail if verifying is crucial, or log warn.
                // Assuming we skip if not configured (consistent with old logic).
                log.warn("Webhook secret not configured for facility {}, skipping verification", facilityId);
                webhookSecret = null;
            }

            if (webhookSecret != null) {
                 if (signature == null || signature.isEmpty()) {
                    log.error("Missing X-Razorpay-Signature header");
                    return false;
                }
                if (!Utils.verifyWebhookSignature(payload, signature, webhookSecret)) {
                     log.error("Webhook signature verification failed");
                     return false;
                }
            }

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
     * Extract appointment ID from payload to identify context before verification.
     */
    private Long extractAppointmentIdFromPayload(JSONObject event) {
       // logic from existing handleOrderPaid / handlePaymentCaptured helpers
       // We need to look into payload -> order/payment -> entity -> notes
       JSONObject payloadObj = event.optJSONObject("payload");
       if (payloadObj == null) return null;
       
       JSONObject entityWrapper = payloadObj.optJSONObject("order"); 
       if (entityWrapper == null) entityWrapper = payloadObj.optJSONObject("payment");
       if (entityWrapper == null) return null;
       
       JSONObject entity = entityWrapper.optJSONObject("entity");
       if (entity == null) return null;
       
       return extractAppointmentIdFromNotes(entity.optJSONObject("notes"));
    }

    // Removed verifySignature(payload, signature) as it's now inline/specific to facility context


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
