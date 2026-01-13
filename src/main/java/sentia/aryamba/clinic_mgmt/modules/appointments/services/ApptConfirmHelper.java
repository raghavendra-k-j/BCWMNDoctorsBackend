package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.List;

/**
 * Helper for appointment confirmation operations including status updates and meeting creation.
 */
@Service
@RequiredArgsConstructor
public class ApptConfirmHelper {

    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptMeetingRepo apptMeetingRepo;
    private final ApptMeetingHelper apptMeetingHelper;
    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final UIDService uidService;
    private final MeetingParticipantRepo meetingParticipantRepo;

    // #region Status Update Methods

    /**
     * Updates payment entity status to SUCCESS and saves.
     */
    public void markPaymentSuccess(ApptPaymentEntity paymentEntity, String pgPaymentId) {
        paymentEntity.setPgPaymentId(pgPaymentId);
        paymentEntity.setStatus(ApptPaymentStatus.SUCCESS);
        apptPaymentRepo.save(paymentEntity);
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
        participant.setMeetingParticipantId(uidService.generateUID());
        participant.setMeetingId(meetingEntity.getApptMeetingId());
        if (userType.isStaff()) {
            participant.setStaffId(userId);
        } else if (userType.isPatient()) {
            participant.setPatientId(userId);
        }
        participant.setSessionToken(uidService.generateUID());
        return participant;
    }


    // #endregion


    //#region Notify Methods

    /**
     * Sends email notification for appointment confirmation.
     */
    public void notifyApptConfirmed(ApptEntity apptEntity) {
        // TODO: Implement email notification logic
    }

    //#endregion

}
