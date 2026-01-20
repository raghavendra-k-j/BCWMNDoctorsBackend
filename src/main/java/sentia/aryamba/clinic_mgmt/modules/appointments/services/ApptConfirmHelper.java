package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ConsultationMode;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgCapturePaymentReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PgOrderService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

/**
 * Helper for appointment confirmation operations including status updates and meeting creation.
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptConfirmHelper {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final ApptMeetingHelper apptMeetingHelper;
    private final UIDService uidService;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final PgOrderService pgOrderService;
    private final PatientHelperService patientHelperService;
    private final StaffHelperService staffHelperService;
    private final AppSlotBookingHelper appSlotBookingHelper;
    private final ApptNotificationSender apptNotificationSender;


    //#region Finalize Payment Capture

    /**
     * Finalizes payment capture: captures at PG, updates statuses, creates meeting, schedules notification.
     * Common logic used by both frontend capture and webhook capture flows.
     */
    public void finalizePaymentCapture(ApptEntity appt, ApptPaymentEntity apptPayment, String pgPaymentId) {
        Long facilityId = appt.getFacilityId();

        // Fetch staff and patient entities
        PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(facilityId, appt.getPatientId());
        StaffEntity staff = staffHelperService.getByFacilityIdAndStaffId(facilityId, appt.getDoctorId());

        // Capture payment at Razorpay and get the fee
        var captureReq = new PgCapturePaymentReq(apptPayment.getPgOrderId(), pgPaymentId, apptPayment.getTotalAmount());
        var capturedPayment = pgOrderService.capturePayment(facilityId, captureReq);

        // Update statuses and fee
        markPaymentSuccess(apptPayment, pgPaymentId, capturedPayment.getFee());
        markApptConfirmed(appt);

        // Create meeting
        createMeetingForAppt(appt, staff, patient);

        // Notify after transaction commits
        final Long apptId = appt.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptNotificationSender.sendConfirmedNotification(apptId);
            }
        });
    }


    // #region Status Update Methods

}

