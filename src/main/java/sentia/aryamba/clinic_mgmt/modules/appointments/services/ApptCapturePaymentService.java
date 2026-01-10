package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptDetails;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.exceptions.PaymentGatewayException;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGOrderStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentStaff;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos.DoctorSlotRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.Permissions;

/**
 * Service for capturing payment status from the payment gateway and confirming appointments.
 *
 * <h2>Purpose</h2>
 * <p>After a patient completes payment through Razorpay, this service:
 * <ol>
 *   <li>Fetches the current order status from Razorpay</li>
 *   <li>Updates the payment status in our database</li>
 *   <li>Confirms the appointment if payment is successful</li>
 *   <li>Books the slot permanently</li>
 *   <li>Creates meeting links</li>
 *   <li>Triggers confirmation notifications</li>
 * </ol>
 *
 * <h2>Entry Points</h2>
 * <ul>
 *   <li><b>User API:</b> {@link #capturePayment(CurrentActor, Long)} - Called by staff/patient from UI</li>
 *   <li><b>Webhook:</b> {@link #syncPaymentFromWebhook(Long)} - Called from Razorpay webhook</li>
 * </ul>
 *
 * <h2>Razorpay Order Status Mapping</h2>
 * <ul>
 *   <li><b>paid:</b> Payment completed → Confirm appointment</li>
 *   <li><b>created:</b> Order created, no payment attempt → Keep pending</li>
 *   <li><b>attempted:</b> Payment attempted but not completed → Keep pending</li>
 * </ul>
 *
 * @see PGOrderService
 * @see ApptConfirmationHelper
 * @see ApptConfirmedEventService
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Validated
public class ApptCapturePaymentService {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final DoctorSlotRepo doctorSlotRepo;
    private final StaffAccessService staffAccessService;
    private final PGOrderService pgOrderService;
    private final ApptDetailsHelper apptDetailsHelper;
    private final ApptConfirmationHelper apptConfirmationHelper;
    private final ApptConfirmedEventService apptConfirmedEventService;
    private final AppMessageSource ms;

    //#region Public Entry Points

    /**
     * Captures payment status from the payment gateway and confirms the appointment if paid.
     * Called by authenticated users (staff or patient) from UI.
     *
     * @param actor  The actor (staff or patient) performing the action
     * @param apptId The appointment ID to capture payment for
     * @return ApptDetails containing the updated appointment information
     * @throws HttpException if capture fails or appointment not found
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ApptDetails capturePayment(@NotNull CurrentActor actor, @NotNull Long apptId) {
        // Check permission for staff only
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission((CurrentStaff) actor, Permissions.ONLINE_APPOINTMENTS_EDIT);
        }

        // Fetch and validate appointment
        ApptEntity appt = apptRepo.findByFacilityIdAndApptId(actor.getFacilityId(), apptId).orElse(null);
        if (appt == null) {
            throw HttpException.notFound(ms.get(MApptMgmt.capture_payment_failed_title), ms.get(MApptMgmt.capture_payment_not_found_detail));
        }

        // Patient can only capture payment for own appointment
        if (actor.getType().isPatient() && !actor.getId().equals(appt.getPatientId())) {
            throw HttpException.forbidden(ms.get(MApptMgmt.capture_payment_failed_title), ms.get(MApptMgmt.cancel_appt_not_own_appointment_detail));
        }

        // Get staffId for updating records (null for patient)
        Long updatedById = actor.getType().isStaff() ? actor.getId() : null;

        // Perform the actual sync
        var resEither = doSyncPaymentStatus(appt, updatedById);
        if (resEither.isError()) {
            throw HttpException.fromError(ms.get(MApptMgmt.capture_payment_failed_title), resEither.getError());
        }
        return resEither.getValue();
    }

    /**
     * Syncs payment status from Razorpay webhook.
     * Called internally from webhook handler - no authentication required.
     *
     * @param apptId The appointment ID to sync payment for
     * @return true if sync was successful, false if appointment not found or error occurred
     */
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public boolean syncPaymentFromWebhook(@NotNull Long apptId) {
        log.info("Webhook payment sync triggered for apptId: {}", apptId);

        // Fetch appointment (no facility filter for webhook)
        ApptEntity appt = apptRepo.findById(apptId).orElse(null);
        if (appt == null) {
            log.warn("Webhook: Appointment not found for apptId: {}", apptId);
            return false;
        }

        // Perform the actual sync
        var resEither = doSyncPaymentStatus(appt, null);
        if (resEither.isError()) {
            log.error("Webhook sync failed for apptId: {}, error: {}", apptId, resEither.getError().getDetail());
            return false;
        }

        log.info("Webhook payment sync completed for apptId: {}", apptId);
        return true;
    }

    //#endregion

    //#region Core Sync Logic

    /**
     * Common method that performs the actual sync with Razorpay.
     * Both user API and webhook calls this method.
     *
     * @param appt        The appointment entity
     * @param updatedById Staff ID who triggered the sync (null for patient/webhook)
     * @return ResEither containing ApptDetails on success or HttpError on failure
     */
    private ResEither<HttpError, ApptDetails> doSyncPaymentStatus(ApptEntity appt, Long updatedById) {
        Long apptId = appt.getApptId();

        // Check for free appointment - no payment to capture
        if (Boolean.TRUE.equals(appt.getIsFreeAppointment())) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.capture_payment_free_appointment_detail)));
        }

        // Fetch payment entity
        ApptPaymentEntity payment = apptPaymentRepo.findFirstByApptId(apptId).orElse(null);
        if (payment == null) {
            return ResEither.error(HttpError.notFound(ms.get(MApptMgmt.capture_payment_no_payment_entity_detail)));
        }

        // Validate PG reference exists
        if (payment.getPgRefId() == null) {
            return ResEither.error(HttpError.badRequest(ms.get(MApptMgmt.capture_payment_no_pg_ref_detail)));
        }

        // Idempotency: If payment already successful, return current details
        if (ApptPaymentStatus.SUCCESS.equals(payment.getStatus())) {
            log.debug("Payment already successful for apptId: {}, returning current details", apptId);
            return ResEither.value(apptDetailsHelper.buildApptDetails(appt));
        }

        // Fetch order details from payment gateway
        PGOrder pgOrder;
        try {
            pgOrder = pgOrderService.getOrderById(appt.getFacilityId(), payment.getPgRefId());
        } catch (PaymentGatewayException e) {
            log.error("Failed to fetch order details for pgRefId: {}, apptId: {}", payment.getPgRefId(), apptId, e);
            return ResEither.error(HttpError.serverError(ms.get(MApptMgmt.capture_payment_pg_error_detail)));
        }

        PGOrderStatus pgStatus = pgOrder.getStatus();
        log.info("PG order status for apptId: {}, pgRefId: {}, status: {}", apptId, payment.getPgRefId(), pgStatus);

        // Only process if payment is completed (PAID)
        if (pgStatus != PGOrderStatus.PAID) {
            // Payment not yet completed - return current state without confirming
            log.info("Payment not completed for apptId: {}, pgStatus: {}", apptId, pgStatus);
            return ResEither.value(apptDetailsHelper.buildApptDetails(appt));
        }

        // Payment is successful - proceed with confirmation
        log.info("Payment successful for apptId: {}, proceeding with confirmation", apptId);

        // Update payment status
        payment.setStatus(ApptPaymentStatus.SUCCESS);
        apptPaymentRepo.save(payment);

        // Confirm appointment only if not already confirmed
        if (!ApptStatus.CONFIRMED.equals(appt.getStatus())) {
            confirmAppointment(appt, updatedById);
        } else {
            log.info("Appointment already confirmed for apptId: {}, skipping confirmation", apptId);
        }

        // Register post-commit event for notifications
        final Long confirmedApptId = appt.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptConfirmedEventService.handle(confirmedApptId);
            }
        });

        return ResEither.value(apptDetailsHelper.buildApptDetails(appt));
    }

    //#endregion

    //#region Helper Methods

    /**
     * Confirms the appointment using the ApptConfirmationHelper.
     */
    private void confirmAppointment(ApptEntity appt, Long updatedById) {
        // Get the slot for booking
        DoctorSlotEntity slot = doctorSlotRepo.findById(appt.getSlotId())
                .orElseThrow(() -> new DataInConsistentException("Slot not found for slotId: " + appt.getSlotId()));

        // Use the confirmation helper to confirm and create meeting links
        apptConfirmationHelper.confirmApptAfterPayment(appt, slot, updatedById);
    }

    //#endregion
}
