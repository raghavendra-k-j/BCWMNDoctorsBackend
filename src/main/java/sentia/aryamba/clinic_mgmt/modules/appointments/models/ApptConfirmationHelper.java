package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.*;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.AppSlotBookingHelper;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptIdGenerator;
import sentia.aryamba.clinic_mgmt.modules.appointments.services.ApptMeetingHelper;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgOrder;
import sentia.aryamba.clinic_mgmt.modules.paymentgateway.models.PgPayment;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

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
     * - Booking the slot
     * - Updating ApptEntity as Confirmed
     * - Updating ApptPaymentEntity as Paid
     * - Creating meeting and participants for online appointments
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
            @NotNull PgOrder pgOrder,
            @NotNull PgPayment pgPayment,
            UserType actorType,
            Long actorId) {

        // Mark the slot as Booked
        slotBookingHelper.bookSlot(doctorSlotEntity, now, actorType, actorId);

        // Update the ApptEntity as Confirmed
        updateApptEntityAsConfirmed(apptEntity, now, actorType, actorId);

        // Update the ApptPaymentEntity as Paid
        updateApptPaymentEntityAsPaid(apptEntity, apptPaymentEntity, now, pgOrder, pgPayment, actorType, actorId);

        // Create Meeting and Participants for online appointment
        ApptMeetingDto apptMeetingDto = createMeetingForApptIfApplicable(apptEntity, now, staffEntity, patientEntity, actorType, actorId);

        // Prepare Result DTO
        ApptConfirmResultDto apptConfirmResultDto = new ApptConfirmResultDto();
        apptConfirmResultDto.setApptEntity(apptEntity);
        apptConfirmResultDto.setApptPaymentEntity(apptPaymentEntity);
        apptConfirmResultDto.setApptMeetingDto(apptMeetingDto);
        apptConfirmResultDto.setDoctorSlotEntity(doctorSlotEntity);
        return apptConfirmResultDto;
    }

    /**
     * Creates meeting and participants for online appointment if applicable.
     * Code Review: COMPLETED
     */
    private ApptMeetingDto createMeetingForApptIfApplicable(ApptEntity apptEntity, LocalDateTime now, StaffEntity staffEntity, PatientEntity patientEntity, UserType actorType, Long actorId) {
        if (ConsultationMode.ONLINE.equals(apptEntity.getConsultationMode())) {
            return createMeetingForAppt(apptEntity, now, staffEntity, patientEntity, actorType, actorId);
        }
        return null;
    }

    /**
     * Updates the ApptEntity after appointment is confirmed.
     * Code Review: COMPLETED
     */
    private void updateApptEntityAsConfirmed(ApptEntity apptEntity, LocalDateTime now, UserType actorType, Long actorId) {
        // Clone for Audit
        ApptEntity oldApptEntity = apptEntity.clone();

        // Update fields
        apptEntity.setStatus(ApptStatus.CONFIRMED);
        apptEntity.setConfirmedAt(now);
        apptEntity.setHoldExpiresAt(null);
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
    private ApptMeetingDto createMeetingForAppt(ApptEntity apptEntity, LocalDateTime now, StaffEntity staffEntity, PatientEntity patientEntity, UserType actorType, Long actorId) {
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
        MeetingParticipantEntity staffParticipant = createMeetingParticipant(apptMeetingEntity, UserType.STAFF, staffEntity.getStaffId(), now);
        MeetingParticipantEntity patientParticipant = createMeetingParticipant(apptMeetingEntity, UserType.PATIENT, patientEntity.getPatientId(), now);
        meetingParticipantRepo.saveAll(List.of(staffParticipant, patientParticipant));

        return apptMeetingHelper.buildApptMeetingDto(apptMeetingEntity, List.of(staffParticipant, patientParticipant));
    }

    /**
     * Creates a meeting participant entity and returns without saving.
     * Code Review: COMPLETED
     */
    private MeetingParticipantEntity createMeetingParticipant(ApptMeetingEntity apptMeetingEntity, UserType participantType, Long participantId, LocalDateTime now) {
        MeetingParticipantEntity participantEntity = new MeetingParticipantEntity();

        participantEntity.setMeetingParticipantId(apptIdGenerator.generateUniqueMeetingParticipantId());
        participantEntity.setApptMeetingId(apptMeetingEntity.getApptMeetingId());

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
            ApptEntity apptEntity,
            ApptPaymentEntity apptPaymentEntity,
            LocalDateTime now,
            PgOrder pgOrder, PgPayment pgPayment,
            UserType actorType, Long actorId
    ) {
        // Clone for Audit
        ApptPaymentEntity oldApptPaymentEntity = apptPaymentEntity.clone();

        // Update Status
        apptPaymentEntity.setStatus(ApptPaymentStatus.SUCCESS);

        // Update PgRelated Fields
        apptPaymentEntity.setPgOrderId(pgOrder.getPgOrderId());
        apptPaymentEntity.setPgPaymentId(pgPayment.getPgPaymentId());

        // Update Amounts
        apptPaymentEntity.setPgFee(pgPayment.getFee());
        apptPaymentEntity.setNetAmount(apptPaymentEntity.getTotalAmount().subtract(pgPayment.getFee()));
        apptPaymentEntity.setIsPaymentApproved(true);
        apptPaymentEntity.setIsPaymentReceived(true);
        apptPaymentEntity.setIsPaymentReceivedPostCancel(false);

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
            Long actorId
    ) {
        // Mark the slot as Booked
        slotBookingHelper.bookSlot(doctorSlotEntity, now, actorType, actorId);

        // Update the ApptEntity as Confirmed
        updateApptEntityAsConfirmed(apptEntity, now, actorType, actorId);

        // Create Meeting and Participants for online appointment
        ApptMeetingDto apptMeetingDto = createMeetingForApptIfApplicable(apptEntity, now, staffEntity, patientEntity, actorType, actorId);

        // Prepare Result DTO
        ApptConfirmResultDto apptConfirmResultDto = new ApptConfirmResultDto();
        apptConfirmResultDto.setApptEntity(apptEntity);
        apptConfirmResultDto.setApptMeetingDto(apptMeetingDto);
        apptConfirmResultDto.setDoctorSlotEntity(doctorSlotEntity);
        return apptConfirmResultDto;
    }

}
