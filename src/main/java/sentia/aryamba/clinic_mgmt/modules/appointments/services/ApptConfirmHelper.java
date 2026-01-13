package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.services.PatientHelperService;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PGCapturePaymentReq;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.services.PGOrderService;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.services.StaffHelperService;

import java.util.List;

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
    private final PGOrderService pgOrderService;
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
        var captureReq = new PGCapturePaymentReq(apptPayment.getPgOrderId(), pgPaymentId, apptPayment.getTotalAmount());
        var capturedPayment = pgOrderService.capturePayment(facilityId, captureReq);

        // Update statuses and fee
        markPaymentSuccess(apptPayment, pgPaymentId, capturedPayment.getFee());
        markApptConfirmed(appt);

        // Create meeting
        createMeetingForAppt(appt, patient, staff);

        // Notify after transaction commits
        final Long apptId = appt.getApptId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                apptNotificationSender.sendConfirmedNotification(apptId);
            }
        });
    }

    /**
     * Confirms a free appointment: updates status, books slot, creates meeting.
     * Used when appointment has zero amount and can be confirmed immediately.
     */
    public CreateMeetingResult confirmFreeAppt(
            @NotNull ApptEntity apptEntity,
            @NotNull DoctorSlotEntity slotEntity,
            @NotNull Long updatedById,
            @NotNull UserType updatedByUserType,
            @NotNull StaffEntity staffEntity,
            @NotNull PatientEntity patientEntity
    ) {
        // Update appointment status
        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptEntity.setHoldExpiresAt(null);
        apptEntity.setUpdatedBy(updatedById);
        apptEntity.setUpdatedByUserType(updatedByUserType);
        apptRepo.save(apptEntity);

        // Book the slot
        appSlotBookingHelper.bookSlot(slotEntity, updatedById, updatedByUserType);

        if (ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode())) {
            // Create meeting and participants for online appointment
            return createMeetingForAppt(apptEntity, patientEntity, staffEntity);
        }

        return null;
    }


    /**
     * Confirms a paid appointment after payment is captured: updates status, books slot, creates meeting.
     * Notification is NOT sent here - caller should handle notification via ApptConfirmedEventService.
     * Used by ApptPaymentCaptureService after successful payment verification.
     */
    public void confirmPaidAppt(ApptEntity apptEntity, DoctorSlotEntity slotEntity, Long updatedById) {
        Long facilityId = apptEntity.getFacilityId();

        // Fetch staff and patient entities
        PatientEntity patient = patientHelperService.getByFacilityIdAndPatientId(facilityId, apptEntity.getPatientId());
        StaffEntity staff = staffHelperService.getByFacilityIdAndStaffId(facilityId, apptEntity.getDoctorId());

        // Update appointment status
        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptEntity.setHoldExpiresAt(null);
        if (updatedById != null) {
            apptEntity.setUpdatedBy(updatedById);
        }
        apptRepo.save(apptEntity);

        // Book the slot
        appSlotBookingHelper.bookSlot(slotEntity, slotEntity.getDoctorId());

        // Create meeting and participants
        createMeetingForAppt(apptEntity, patient, staff);
    }
    //#endregion


    // #region Status Update Methods

    /**
     * Updates payment entity status to SUCCESS with fee and saves.
     */
    public void markPaymentSuccess(ApptPaymentEntity paymentEntity, String pgPaymentId, java.math.BigDecimal pgFee) {
        paymentEntity.setPgPaymentId(pgPaymentId);
        paymentEntity.setStatus(ApptPaymentStatus.SUCCESS);
        if (pgFee != null) {
            paymentEntity.setPgFee(pgFee);
        }
        apptPaymentRepo.save(paymentEntity);
    }

    /**
     * Updates payment entity status to SUCCESS and saves (without fee).
     */
    public void markPaymentSuccess(ApptPaymentEntity paymentEntity, String pgPaymentId) {
        markPaymentSuccess(paymentEntity, pgPaymentId, null);
    }

    /**
     * Updates appointment entity status to CONFIRMED and saves.
     */
    public void markApptConfirmed(ApptEntity apptEntity) {
        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptRepo.save(apptEntity);
    }

    // #endregion

    // #region Meeting Creation Methods

    /**
     * Creates a new meeting entity for the given appointment.
     */
    public CreateMeetingResult createMeetingForAppt(ApptEntity apptEntity, PatientEntity patientEntity, StaffEntity staffEntity) {
        // Create Meeting Entity
        ApptMeetingEntity meetingEntity = new ApptMeetingEntity();
        meetingEntity.setMeetingUid(apptMeetingHelper.generateMeetingUid());
        meetingEntity.setApptId(apptEntity.getApptId());
        apptMeetingRepo.save(meetingEntity);

        // Create Participants List
        MeetingParticipantEntity patientParticipant = createMeetingParticipant(meetingEntity, UserType.PATIENT, patientEntity.getPatientId());
        MeetingParticipantEntity staffParticipant = createMeetingParticipant(meetingEntity, UserType.STAFF, staffEntity.getStaffId());
        meetingParticipantRepo.saveAll(List.of(patientParticipant, staffParticipant));

        return new CreateMeetingResult(
                meetingEntity,
                patientParticipant,
                staffParticipant
        );
    }

    public record CreateMeetingResult(
            ApptMeetingEntity meetingEntity,
            MeetingParticipantEntity patientParticipant,
            MeetingParticipantEntity staffParticipant
    ) {
    }


    private MeetingParticipantEntity createMeetingParticipant(ApptMeetingEntity meetingEntity, UserType userType, Long userId) {
        var participant = new MeetingParticipantEntity();
        participant.setApptMeetingId(meetingEntity.getApptMeetingId());
        participant.setUserType(userType);
        participant.setUserId(userId);
        participant.setPassword(apptMeetingHelper.generateParticipantPassword());
        participant.setSessionToken(uidService.generateUID());
        return participant;
    }
    // #endregion

}

