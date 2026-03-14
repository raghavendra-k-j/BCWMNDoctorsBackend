package sentia.aryamba.clinic_mgmt.modules.appointments.notification.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptCancelledPatientDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptExpiredPatientDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptRescheduledPatientDto;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Validated
public class ApptNotificationDtoMapper {

    private final NotificationDtoHelper notificationDtoHelper;
    private final DateTimeUtils dateTimeUtils;
    private final AppLinkService appLinkService;
    private final AppAmtUtils appAmtUtils;

    /**
     * Builds the base appointment notification DTO for notification rendering.
     * Optionally includes payment transaction ID when ApptPaymentEntity is provided.
     * Code Review: COMPLETED
     */
    public ApptBaseNotificationDto buildBaseDto(
            @NotNull ApptEntity appt,
            @NotNull PatientEntity patient,
            @NotNull StaffEntity staff,
            @NotNull DoctorEntity doctorEntity,
            ApptMeetingDto meetingDto,
            ApptPaymentEntity apptPayment) {
        ApptBaseNotificationDto dto = new ApptBaseNotificationDto();

        // Base Notification Data
        NotificationBaseDto notificationBaseDto = notificationDtoHelper.buildBaseDto(appt.getFacilityId());
        dto.setBase(notificationBaseDto);

        // ApptId
        dto.setApptId(String.valueOf(appt.getApptId()));

        // Patient Name, Doctor Name and Specialization
        dto.setPatientFullName(patient.getFullName());
        dto.setDoctorFullName(staff.getFullName());
        dto.setDoctorSpecialization(doctorEntity.getSpeciality());

        // Date and Time
        dto.setApptDate(dateTimeUtils.fmtDate(appt.getStartsAt()));
        dto.setApptTime(dateTimeUtils.fmtTime(appt.getStartsAt()));

        // Include hold expiration info if appointment is in TENTATIVE status
        if (appt.getStatus().equals(ApptStatus.TENTATIVE)) {
            var expiresAt = appt.getHoldExpiresAt();
            if (expiresAt != null) {
                LocalDateTime now = LocalDateTime.now();
                long minutesUntilExpiration = Duration.between(now, expiresAt).toMinutes();
                dto.setHoldExpiresMinutes((int) minutesUntilExpiration);
                dto.setHoldExpiresDateTime(dateTimeUtils.fmtDateTime(expiresAt));
            }
        }

        // Payment Information
        dto.setIsFreeAppointment(appt.getIsFreeAppointment());
        dto.setTotalAmount(appt.getTotalAmount());
        if (!appt.getIsFreeAppointment()) {
            dto.setTotalAmountDisplay(appAmtUtils.fmtAmountWithSymbol(appt.getTotalAmount()));
            dto.setPaymentLink(appLinkService.getApptPaymentUrl(appt.getFacilityId(), appt.getApptId()));
        }

        // Payment Transaction ID (if payment entity is provided and has pgPaymentId)
        if (apptPayment != null && apptPayment.getPgPaymentId() != null) {
            dto.setPaymentTransactionId(apptPayment.getPgPaymentId());
        }

        // Appointment Links
        dto.setPatientApptLink(appLinkService.getPatientApptUrl(appt.getFacilityId(), appt.getApptId()));
        dto.setStaffApptLink(appLinkService.getStaffApptUrl(appt.getFacilityId(), appt.getApptId()));

        // Report Upload Links
        dto.setStaffReportsLink(appLinkService.getApptStaffReportsUrl(appt.getFacilityId(), appt.getApptId()));
        dto.setPatientReportsLink(appLinkService.getApptPatientReportsUploadUrl(appt.getFacilityId(), appt.getApptId()));
        dto.setPatientNewApptLink(appLinkService.getApptPatientNewApptUrl(appt.getFacilityId(), appt.getApptId()));
        dto.setStaffNewApptLink(appLinkService.getApptStaffNewApptUrl(appt.getFacilityId(), appt.getApptId()));

        // Meeting Links
        if (meetingDto != null) {
            var patientParticipant = meetingDto.getPatientParticipant();
            var staffParticipant = meetingDto.getStaffParticipant();
            String patientMeetingLink = appLinkService.getAppointmentMeetingUrl(
                    patientParticipant.getApptMeetingId(),
                    patientParticipant.getMeetingParticipantId(),
                    patientParticipant.getPassword());
            String staffMeetingLink = appLinkService.getAppointmentMeetingUrl(
                    staffParticipant.getApptMeetingId(),
                    staffParticipant.getMeetingParticipantId(),
                    staffParticipant.getPassword());
            dto.setPatientJoinMeetingLink(patientMeetingLink);
            dto.setStaffJoinMeetingLink(staffMeetingLink);
        }



        return dto;
    }

    /**
     * Builds the cancelled patient notification DTO for notification rendering.
     * Code Review: COMPLETED
     */
    public ApptCancelledPatientDto buildCancelledPatientDto(
            @NotNull ApptEntity appt,
            @NotNull PatientEntity patient,
            @NotNull StaffEntity staff,
            @NotNull DoctorEntity doctor,
            boolean isAutoCancelled,
            UserType cancelledByUserType,
            String cancellationReason,
            boolean isPaymentReceived) {

        ApptCancelledPatientDto dto = new ApptCancelledPatientDto();

        // Build Base DTO
        ApptBaseNotificationDto baseDto = buildBaseDto(appt, patient, staff, doctor, null, null);
        dto.setBaseNotificationDto(baseDto);

        dto.setIsAutoCancelled(isAutoCancelled);

        // If cancelled by any user, set the cancellation reason and user type for display in the notification
        if (cancelledByUserType != null) {
            dto.setCancelledByUserType(cancelledByUserType.getValue());
            dto.setCancellationReason(cancellationReason);
        }

        dto.setIsPaymentReceived(isPaymentReceived);
        return dto;
    }

    /**
     * Builds the rescheduled patient notification DTO for notification rendering.
     */
    public ApptRescheduledPatientDto buildRescheduledPatientDto(
            @NotNull ApptEntity appt,
            @NotNull PatientEntity patient,
            @NotNull StaffEntity newStaff,
            @NotNull DoctorEntity newDoctor,
            @NotNull DoctorSlotEntity oldSlot,
            ApptMeetingDto meetingDto,
            @NotNull UserType rescheduledByUserType,
            String rescheduleReason
    ) {
        ApptRescheduledPatientDto dto = new ApptRescheduledPatientDto();

        // Build Base DTO
        ApptBaseNotificationDto baseDto = buildBaseDto(appt, patient, newStaff, newDoctor, meetingDto, null);
        dto.setAppt(baseDto);

        // Old appointment date/time (from old slot)
        dto.setOldApptDate(dateTimeUtils.fmtDate(oldSlot.getStartsAt()));
        dto.setOldApptTime(dateTimeUtils.fmtTime(oldSlot.getStartsAt()));

        // Reschedule metadata
        dto.setRescheduledByUserType(rescheduledByUserType.getValue());
        dto.setRescheduleReason(rescheduleReason);
        return dto;
    }

    /**
     * Builds the expired patient notification DTO for notification rendering.
     * Code Review: COMPLETED
     */
    public ApptExpiredPatientDto buildExpiredPatientDto(
            @NotNull ApptEntity appt,
            @NotNull PatientEntity patient,
            @NotNull StaffEntity staff,
            @NotNull DoctorEntity doctor) {

        ApptExpiredPatientDto dto = new ApptExpiredPatientDto();

        // Build Base DTO
        ApptBaseNotificationDto baseDto = buildBaseDto(appt, patient, staff, doctor, null, null);
        dto.setBaseNotificationDto(baseDto);

        return dto;
    }
}