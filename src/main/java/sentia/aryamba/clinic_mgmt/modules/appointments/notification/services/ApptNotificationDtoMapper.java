package sentia.aryamba.clinic_mgmt.modules.appointments.notification.services;

import java.time.Duration;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.core.utils.ApptStrFormatter;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptStatus;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptMeetingDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptBaseNotificationDto;
import sentia.aryamba.clinic_mgmt.modules.appointments.notification.models.ApptCancelledPatientDto;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppAmtUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AppLinkService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.DateTimeUtils;
import sentia.aryamba.clinic_mgmt.modules.notification.models.NotificationBaseDto;
import sentia.aryamba.clinic_mgmt.modules.notification.services.NotificationDtoHelper;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;

@Service
@RequiredArgsConstructor
@Validated
public class ApptNotificationDtoMapper {

    private final NotificationDtoHelper notificationDtoHelper;
    private final ApptStrFormatter apptStrFormatter;
    private final DateTimeUtils dateTimeUtils;
    private final AppLinkService appLinkService;
    private final AppAmtUtils appAmtUtils;

    /**
     * Builds the base appointment notification DTO for notification rendering.
     * Code Review: COMPLETED
     */
    public ApptBaseNotificationDto buildBaseDto(
            @NotNull ApptEntity appt,
            @NotNull PatientEntity patient,
            @NotNull StaffEntity staff,
            @NotNull DoctorEntity doctorEntity,
            ApptMeetingDto meetingDto) {
        ApptBaseNotificationDto dto = new ApptBaseNotificationDto();

        // Base Notification Data
        NotificationBaseDto notificationBaseDto = notificationDtoHelper.buildBaseDto(appt.getFacilityId());
        dto.setBase(notificationBaseDto);

        // ApptId
        dto.setApptId(apptStrFormatter.hashedId(appt.getApptId()));

        // Patient Name, Doctor Name and Specialization
        dto.setPatientFullName(apptStrFormatter.fullName(patient.getName(), null, patient.getSalutation()));
        dto.setDoctorFullName(
                apptStrFormatter.fullName(staff.getFirstName(), staff.getLastName(), staff.getSalutation()));
        dto.setDoctorSpecialization(doctorEntity.getSpeciality());

        // Date and Time
        dto.setApptDate(dateTimeUtils.fmtDate(appt.getStartsAt()));
        dto.setApptTime(dateTimeUtils.fmtTime(appt.getStartsAt()));

        // Payment Information
        dto.setIsFreeAppointment(appt.getIsFreeAppointment());
        dto.setTotalAmount(appt.getTotalAmount());
        if (appt.getTotalAmount() != null) {
            dto.setTotalAmountDisplay(appAmtUtils.fmtAmountWithSymbol(appt.getTotalAmount()));
        }
        if (!appt.getIsFreeAppointment()) {
            dto.setPaymentLink(appLinkService.getApptPaymentUrl(appt.getFacilityId(), appt.getApptId()));
        }

        // Appointment Links
        dto.setPatientApptLink(appLinkService.getPatientApptUrl(appt.getFacilityId(), appt.getApptId()));
        dto.setStaffApptLink(appLinkService.getStaffApptUrl(appt.getFacilityId(), appt.getApptId()));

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

        if (appt.getStatus().equals(ApptStatus.TENTATIVE)) {
            var expiresAt = appt.getHoldExpiresAt();
            if (expiresAt != null) {
                LocalDateTime now = LocalDateTime.now();
                long minutesUntilExpiration = Duration.between(now, expiresAt).toMinutes();
                dto.setHoldExpiresMinutes((int) minutesUntilExpiration);
                dto.setHoldExpiresDateTime(dateTimeUtils.fmtDateTime(expiresAt));
            }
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
            @NotNull DoctorEntity doctorEntity,
            boolean isAutoCancelled,
            @NotNull String cancelledByUserType,
            String cancellationReason,
            boolean isPaymentReceived) {
        ApptBaseNotificationDto baseDto = buildBaseDto(appt, patient, staff, doctorEntity, null);
        ApptCancelledPatientDto dto = new ApptCancelledPatientDto();
        dto.setBaseNotificationDto(baseDto);
        dto.setIsAutoCancelled(isAutoCancelled);
        dto.setCancelledByUserType(cancelledByUserType);
        dto.setCancellationReason(cancellationReason);
        dto.setIsPaymentReceived(isPaymentReceived);
        return dto;
    }
}
