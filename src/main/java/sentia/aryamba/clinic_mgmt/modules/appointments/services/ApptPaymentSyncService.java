package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.exception.DataIntegrityException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.i18n.MError;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrderDetails;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPayment;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;

@Service
@RequiredArgsConstructor
public class ApptPaymentSyncService {

    private final ApptHelper apptHelper;
    private final PgOrderService pgOrderService;
    private final AppMessageSource ms;

    public Object syncPayment(@NotNull Long apptId) {
        // Fetch ApptEntity
        ApptEntity apptEntity = apptHelper.getApptByApptIdOrThrow(apptId);

        // Check it is a free appointment or not
        if (Boolean.TRUE.equals(apptEntity.getIsFreeAppointment())) {
            throw failSync(HttpError.badRequest(ms.get(MError.invalid_request_reasoned_detail, "Cannot sync payment for a free appointment")));
        }

        // Check ApptStatus
        if (ApptStatus.CONFIRMED.equals(apptEntity.getStatus()) || ApptStatus.COMPLETED.equals(apptEntity.getStatus())) {
            // For confirmed or completed appointments. Payment should be already synced properly.
            //TODO: Return better error message or some actual data.
            throw failSync(HttpError.badRequest(ms.get(MError.invalid_request_reasoned_detail, "Payment is already synced for confirmed or completed appointment")));
        }

        // Fetch ApptPaymentEntity
        ApptPaymentEntity apptPaymentEntity = apptHelper.getApptPaymentByIdOrThrow(apptEntity.getApptPaymentId());

        // If appointment is cancelled, make sure the payment is also marked as cancelled
        doubleCheckApptCancellationStatus(apptEntity, apptPaymentEntity);

        // If appointment is tentative, make sure the payment is marked as pending
        doubleCheckTentativeStatus(apptEntity, apptPaymentEntity);

        boolean isPending = ApptPaymentStatus.PENDING.equals(apptPaymentEntity.getStatus());
        boolean isCancelled = ApptPaymentStatus.CANCELLED.equals(apptPaymentEntity.getStatus());

        PgOrderDetails pgOrderDetails = pgOrderService.getOrderDetails(apptEntity.getFacilityId(), apptPaymentEntity.getPgOrderId());
        PgPayment successfulPayment = pgOrderDetails.getSuccessfulPayment();


        return successfulPayment;
    }


    /**
     * Verifies that appointment and payment cancellation statuses are consistent.
     * Throws DataIntegrityException if there is a mismatch.
     * Code Review: COMPLETED
     */
    private void doubleCheckApptCancellationStatus(ApptEntity apptEntity, ApptPaymentEntity apptPaymentEntity) {
        boolean isApptCancelled = ApptStatus.CANCELLED.equals(apptEntity.getStatus());
        boolean isPaymentCancelled = ApptPaymentStatus.CANCELLED.equals(apptPaymentEntity.getStatus());
        if (isApptCancelled != isPaymentCancelled) {
            var ex = new DataIntegrityException("Appointment and Payment cancellation status are inconsistent for apptId: " + apptEntity.getApptId());
            ex.addDataItem("apptId", apptEntity.getApptId());
            ex.addDataItem("apptStatus", apptEntity.getStatus());
            ex.addDataItem("apptPaymentId", apptPaymentEntity.getApptPaymentId());
            ex.addDataItem("apptPaymentStatus", apptPaymentEntity.getStatus());
            throw ex;
        }
    }


    /**
     * Verifies that appointment tentative status and payment pending status are consistent.
     * Throws DataIntegrityException if there is a mismatch.
     * Code Review: COMPLETED
     */
    private void doubleCheckTentativeStatus(ApptEntity apptEntity, ApptPaymentEntity apptPaymentEntity) {
        boolean isTentative = ApptStatus.TENTATIVE.equals(apptEntity.getStatus());
        boolean isPaymentPending = ApptPaymentStatus.PENDING.equals(apptPaymentEntity.getStatus());
        if (isTentative != isPaymentPending) {
            var ex = new DataIntegrityException("Appointment and Payment tentative status are inconsistent for apptId: " + apptEntity.getApptId());
            ex.addDataItem("apptId", apptEntity.getApptId());
            ex.addDataItem("apptStatus", apptEntity.getStatus());
            ex.addDataItem("apptPaymentId", apptPaymentEntity.getApptPaymentId());
            ex.addDataItem("apptPaymentStatus", apptPaymentEntity.getStatus());
            throw ex;
        }
    }

    /**
     * Helper to throw a standardized HttpException for sync failures.
     * Code Review: COMPLETED
     */
    private HttpException failSync(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.sync_appt_payment_failed_title), error);
    }

}
