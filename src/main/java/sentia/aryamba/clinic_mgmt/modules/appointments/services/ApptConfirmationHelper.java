package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.meeting.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfirmResultDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Helper service for appointment confirmation operations
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptConfirmationHelper {

    private final AppSlotBookingHelper slotBookingHelper;
    private final ApptRepo apptRepo;
    private final AuditHelperService auditHelperService;
    private final ApptMeetingHelper apptMeetingHelper;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final ApptIdGenerator apptIdGenerator;

    /**
     * Persists all changes related to confirming a paid appointment:
     * <li>Booking the slot</li>
     * <li>Updating ApptEntity as Confirmed</li>
     * <li>Updating ApptPaymentEntity as Success</li>
     * <li>Creating meeting and participants for online appointments</li>
     * <p>
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public ApptConfirmResultDto persistPaidConfirmation(
            @NotNull ApptEntity apptEntity,
            @NotNull ApptPaymentEntity apptPaymentEntity,
            @NotNull DoctorSlotEntity doctorSlotEntity,
            @NotNull StaffEntity staffEntity,
            @NotNull PatientEntity patientEntity,
            @NotNull LocalDateTime now,
            @NotNull String pgOrderId,
            @NotNull String pgPaymentId,
            @NotNull BigDecimal pgFee,
            LocalDateTime paidAt,
            UserType actorType,
            String actorId) {
        // Mark the slot as Booked
        slotBookingHelper.bookSlot(doctorSlotEntity, apptEntity.getApptId(), now, actorType, actorId);

        ApptMeetingDto meetingDto = null;
        String meetingId = null;

        if (ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode())) {
            meetingDto = createMeetingForAppt(apptEntity, now, staffEntity, patientEntity, actorType, actorId);
            meetingId = meetingDto.getMeetingEntity().getApptMeetingId();
        }

        // Update the ApptEntity as Confirmed
        updateApptEntityAsConfirmed(apptEntity, meetingId, now, actorType, actorId);

        // Update the ApptPaymentEntity as Paid
        updateApptPaymentEntityAsPaid(apptPaymentEntity, now, pgOrderId, pgPaymentId, pgFee, paidAt, actorType, actorId);

        // Prepare Result DTO
        ApptConfirmResultDto apptConfirmResultDto = new ApptConfirmResultDto();
        apptConfirmResultDto.setApptEntity(apptEntity);
        apptConfirmResultDto.setApptPaymentEntity(apptPaymentEntity);
        apptConfirmResultDto.setApptMeetingDto(meetingDto);
        apptConfirmResultDto.setDoctorSlotEntity(doctorSlotEntity);
        return apptConfirmResultDto;
    }

    /**
     * Updates the ApptEntity after appointment is confirmed.
     * Code Review: COMPLETED
     */
    private void updateApptEntityAsConfirmed(ApptEntity apptEntity, String meetingId, LocalDateTime now, UserType actorType, String actorId) {
        // Clone for Audit
        ApptEntity oldApptEntity = apptEntity.clone();

        // Update fields
        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptEntity.setConfirmedAt(now);
        apptEntity.setHoldExpiresAt(null);
        apptEntity.setMeetingId(meetingId);
        apptEntity.setUpdatedAt(now);
        apptEntity.setUpdatedByUserType(actorType);
        apptEntity.setUpdatedBy(actorId);

        // Save
        apptRepo.save(apptEntity);

        // Audit
        auditHelperService.auditUpdates(apptEntity, oldApptEntity, actorType, actorId);
    }

    /**
     * Creates meeting and participants for online appointment.
     * Code Review: COMPLETED
     */
    private ApptMeetingDto createMeetingForAppt(
            ApptEntity apptEntity, LocalDateTime now,
            StaffEntity staffEntity, PatientEntity patientEntity,
            UserType actorType, String actorId
    ) {
        // Create ApptMeetingEntity
        ApptMeetingEntity apptMeetingEntity = new ApptMeetingEntity();
        apptMeetingEntity.setApptMeetingId(apptMeetingHelper.generateMeetingId());
        apptMeetingEntity.setApptId(apptEntity.getApptId());
        apptMeetingEntity.setCreatedAt(now);
        apptMeetingEntity.setCreatedByUserType(actorType);
        apptMeetingEntity.setCreatedBy(actorId);
        apptMeetingEntity.setUpdatedAt(now);
        apptMeetingEntity.setUpdatedByUserType(actorType);
        apptMeetingEntity.setUpdatedBy(actorId);

        apptMeetingRepo.save(apptMeetingEntity);

        // Create Meeting Participants
        MeetingParticipantEntity staffParticipant = createMeetingParticipant(apptMeetingEntity.getApptMeetingId(), UserType.STAFF, staffEntity.getStaffIdString(), now);
        MeetingParticipantEntity patientParticipant = createMeetingParticipant(apptMeetingEntity.getApptMeetingId(), UserType.PATIENT, patientEntity.getPatientId(), now);
        meetingParticipantRepo.saveAll(List.of(staffParticipant, patientParticipant));

        return apptMeetingHelper.buildApptMeetingDto(apptMeetingEntity, List.of(staffParticipant, patientParticipant));
    }

    /**
     * Creates a meeting participant entity and returns without saving.
     * Can be used for both initial creation and reschedule scenarios.
     * Code Review: COMPLETED
     */
    public MeetingParticipantEntity createMeetingParticipant(String apptMeetingId, UserType participantType, String participantId, LocalDateTime now) {
        MeetingParticipantEntity participantEntity = new MeetingParticipantEntity();

        participantEntity.setMeetingParticipantId(apptIdGenerator.generateUniqueMeetingParticipantId());
        participantEntity.setApptMeetingId(apptMeetingId);

        participantEntity.setUserType(participantType);
        participantEntity.setUserId(participantId);
        participantEntity.setPassword(apptMeetingHelper.generateParticipantPassword());

        participantEntity.setCreatedAt(now);
        participantEntity.setUpdatedAt(now);

        return participantEntity;
    }

    /**
     * Updates the ApptPaymentEntity after payment is confirmed as paid.
     * Code Review: COMPLETED
     */
    private void updateApptPaymentEntityAsPaid(
            ApptPaymentEntity apptPaymentEntity,
            LocalDateTime now,
            String pgOrderId, String pgPaymentId, BigDecimal pgFee,
            LocalDateTime paidAt,
            UserType actorType, String actorId
    ) {
        // Clone for Audit
        ApptPaymentEntity oldApptPaymentEntity = apptPaymentEntity.clone();

        // Update Status
        apptPaymentEntity.setStatus(ApptPaymentStatus.SUCCESS);

        // Update PgRelated Fields
        apptPaymentEntity.setPgOrderId(pgOrderId);
        apptPaymentEntity.setPgPaymentId(pgPaymentId);

        // Update Amounts
        apptPaymentEntity.setPgFee(pgFee);
        apptPaymentEntity.setNetAmount(apptPaymentEntity.getTotalAmount().subtract(pgFee));
        apptPaymentEntity.setIsPaymentReceived(true);
        apptPaymentEntity.setIsPaymentApproved(true);
        apptPaymentEntity.setIsPaymentReceivedPostCancel(false);
        apptPaymentEntity.setPaidAt(paidAt);

        // Update Audit Fields
        apptPaymentEntity.setUpdatedAt(now);
        apptPaymentEntity.setUpdatedByUserType(actorType);
        apptPaymentEntity.setUpdatedBy(actorId);

        // Save
        apptPaymentRepo.save(apptPaymentEntity);

        // Audit
        auditHelperService.auditUpdates(apptPaymentEntity, oldApptPaymentEntity, actorType, actorId);
    }


    /**
     * Confirms a free appointment
     * - Updates ApptEntity as Confirmed
     * - Books the slot
     * - Creates meeting and participants for online appointments
     * <p>
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public ApptConfirmResultDto persistFreeConfirmation(
            @NotNull ApptEntity apptEntity,
            @NotNull DoctorSlotEntity doctorSlotEntity,
            @NotNull StaffEntity staffEntity,
            @NotNull PatientEntity patientEntity,
            @NotNull LocalDateTime now,
            UserType actorType,
            String actorId
    ) {
        // Mark the slot as Booked
        slotBookingHelper.bookSlot(doctorSlotEntity, apptEntity.getApptId(), now, actorType, actorId);

        // Create Meeting if Consultation Mode is ONLINE
        ApptMeetingDto meetingDto = null;
        String meetingId = null;
        if (ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode())) {
            meetingDto = createMeetingForAppt(apptEntity, now, staffEntity, patientEntity, actorType, actorId);
            meetingId = meetingDto.getMeetingEntity().getApptMeetingId();
        }

        // Update the ApptEntity as Confirmed
        updateApptEntityAsConfirmed(apptEntity, meetingId, now, actorType, actorId);


        // Prepare Result DTO
        ApptConfirmResultDto confirmResultDto = new ApptConfirmResultDto();
        confirmResultDto.setApptEntity(apptEntity);
        confirmResultDto.setApptMeetingDto(meetingDto);
        confirmResultDto.setDoctorSlotEntity(doctorSlotEntity);
        return confirmResultDto;
    }

}
