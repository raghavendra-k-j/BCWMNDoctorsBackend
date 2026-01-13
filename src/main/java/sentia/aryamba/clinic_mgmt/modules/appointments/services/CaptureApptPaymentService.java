package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.CaptureApptPaymentReq;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGCapturePaymentReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.VerifyPaymentSignatureReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class CaptureApptPaymentService {

    private final AppMessageSource ms;
    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final PGOrderService pgOrderService;
    private final ApptConfirmHelper apptConfirmHelper;
    private final PatientHelperService patientHelperService;
    private final StaffHelperService staffHelperService;


    @Transactional
    public void capturePayment(@NotNull @Valid CaptureApptPaymentReq req) {
        StringTrimmer.trimAllStringsToNull(req);

        // Acquire pessimistic lock on the Appointment to prevent concurrent modifications
        ApptEntity apptEntity = apptRepo.findByIdWithLock(req.getApptId()).orElse(null);
        if (apptEntity == null) {
            throw failCapturePayment(HttpError.notFound(ms.get(MApptMgmt.appt_not_found_common_detail)));
        }

        // Validate appointment is eligible for payment
        if (apptEntity.getIsFreeAppointment()) {
            throw failCapturePayment(HttpError.badRequest(ms.get(MApptMgmt.capture_appt_payment_free_appt_detail)));
        }

        // Acquire pessimistic lock on the Payment to prevent concurrent modifications
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findByIdWithLock(apptEntity.getPaymentId()).orElse(null);
        if (apptPaymentEntity == null) {
            throw failCapturePayment(HttpError.notFound(ms.get(MApptMgmt.appt_payment_not_found_common_detail)));
        }

        // Compare the OrderID from request with the one stored
        if (!apptPaymentEntity.getPgOrderId().equals(req.getPgOrderId())) {
            throw failCapturePayment(HttpError.badRequest(ms.get(MApptMgmt.capture_appt_payment_order_id_mismatch_detail)));
        }

        // Verify Payment Signature
        boolean isSignVerified = pgOrderService.verifyPaymentSignature(apptEntity.getFacilityId(), new VerifyPaymentSignatureReq(req.getPgOrderId(), req.getPgPaymentId(), req.getPgSignature()));
        if (!isSignVerified) {
            throw failCapturePayment(HttpError.badRequest(ms.get(MApptMgmt.capture_appt_payment_signature_verification_failed_detail)));
        }

        // Check Appt Status is TENTATIVE and Payment Status is PENDING
        ApptStatus apptStatus = apptEntity.getStatus();
        ApptPaymentStatus apptPaymentStatus = apptPaymentEntity.getStatus();
        if (!ApptStatus.TENTATIVE.equals(apptStatus) || !ApptPaymentStatus.PENDING.equals(apptPaymentStatus)) {
            throw failCapturePayment(HttpError.badRequest(ms.get(MApptMgmt.capture_appt_payment_allowed_only_for_tentative_appt_detail)));
        }

        // Fetch the Staff and Patient Entities
        PatientEntity patientEntity = patientHelperService.getByFacilityIdAndPatientId(apptEntity.getFacilityId(), apptEntity.getPatientId());
        StaffEntity staffEntity = staffHelperService.getByFacilityIdAndStaffId(apptEntity.getFacilityId(), apptEntity.getDoctorId());

        // Capture Payment
        var captureReq = new PGCapturePaymentReq(apptPaymentEntity.getPgOrderId(), req.getPgPaymentId(), apptPaymentEntity.getTotalAmount());
        var captureResult = pgOrderService.capturePayment(apptEntity.getFacilityId(), captureReq);

        // Update statuses and create meeting via helper
        apptConfirmHelper.markPaymentSuccess(apptPaymentEntity, req.getPgPaymentId());
        apptConfirmHelper.markApptConfirmed(apptEntity);
        var meetingResult = apptConfirmHelper.createMeetingForAppt(apptEntity, patientEntity, staffEntity);

        // Notify Appointment Confirmation
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptConfirmHelper.notifyApptConfirmed(apptEntity);
            }
        });
        return;
    }

    private HttpException failCapturePayment(HttpError error) {
        return HttpException.fromError(ms.get(MApptMgmt.capture_appt_payment_failed_title), error);
    }

}
