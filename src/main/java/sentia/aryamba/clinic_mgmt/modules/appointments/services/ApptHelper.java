package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptSchedulingPolicy;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class ApptHelper {

    private final ApptConfigHelper apptConfigHelper;
    private final ApptRepo apptRepo;
    private final ApptPaymentRepo apptPaymentRepo;
    private final AppMessageSource ms;
    private final ApptMeetingRepo apptMeetingRepo;
    private final MeetingParticipantRepo meetingParticipantRepo;

    public ApptSchedulingPolicy getApptSchedulingPolicy(@NotNull Long facilityId, @NotNull UserType userType) {
        ApptSchedulingPolicy configs = new ApptSchedulingPolicy();
        configs.setBookingDateLimit(apptConfigHelper.getBookingLimitDate(facilityId));
        configs.setBookingMinAdvanceMinutes(apptConfigHelper.getMinAdvanceBookingMinutes(facilityId, false));
        configs.setRescheduleMinAdvanceMinutes(apptConfigHelper.getMinAdvanceBookingMinutes(facilityId, true));
        if (userType.isStaff()) {
            configs.setRescheduleMinLeadTimeMinutes(apptConfigHelper.getStaffRescheduleMinLeadTimeMinutes(facilityId));
            configs.setCancellationMinLeadTimeMinutes(apptConfigHelper.getStaffCancellationMinLeadTimeMinutes(facilityId));
        } else if (userType.isPatient()) {
            configs.setRescheduleMinLeadTimeMinutes(apptConfigHelper.getPatientRescheduleMinLeadTimeMinutes(facilityId));
            configs.setCancellationMinLeadTimeMinutes(apptConfigHelper.getPatientCancellationMinLeadTimeMinutes(facilityId));
        } else {
            throw new IllegalStateException("Invalid user type" + userType);
        }
        return configs;
    }

    /**
     * Get the appointment by facility ID and appointment ID, or throw a generic 404 error if not found.
     * Code Review: COMPLETED
     */
    public ApptEntity getApptByFacilityIdAndApptIdOrThrow(@NotNull Long facilityId, @NotNull Long apptId) {
        ApptEntity apptEntity = apptRepo.findByFacilityIdAndApptId(facilityId, apptId).orElse(null);
        if (apptEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.common_appt_not_found_detail));
            throw HttpException.fromError(ms.get(MApptMgmt.common_appt_not_found_title), error);
        }
        return apptEntity;
    }


    /**
     * Get the appointment by appointment ID, or throw a generic 404 error if not found.
     * Code Review: COMPLETED
     */
    public ApptEntity getApptByApptIdOrThrow(@NotNull Long apptId) {
        ApptEntity apptEntity = apptRepo.findById(apptId).orElse(null);
        if (apptEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.common_appt_not_found_detail));
            throw HttpException.fromError(ms.get(MApptMgmt.common_appt_not_found_title), error);
        }
        return apptEntity;
    }


    /**
     * Get the appointment payment by appointment payment ID, or throw a generic 404 error if not found.
     * Code Review: COMPLETED
     */
    public ApptPaymentEntity getApptPaymentByIdOrThrow(@NotNull Long apptPaymentId) {
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findById(apptPaymentId).orElse(null);
        if (apptPaymentEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.common_appt_payment_not_found_detail));
            throw HttpException.fromError(ms.get(MApptMgmt.common_appt_payment_not_found_title), error);
        }
        return apptPaymentEntity;
    }


    public List<MeetingParticipantEntity> getMeetingParticipantsByApptId(@NotNull Long apptId) {
        ApptMeetingEntity meetingEntity = apptMeetingRepo.findByApptId(apptId).orElse(null);
        if (meetingEntity == null) {
            return List.of();
        }
        return meetingParticipantRepo.findAllByApptMeetingId(meetingEntity.getApptMeetingId());
    }

    public String formatHoldExpiryNote(java.time.LocalDateTime holdExpiresAt) {
        if (holdExpiresAt == null) {
            return "";
        }
        long minutesRemaining = java.time.Duration.between(java.time.LocalDateTime.now(), holdExpiresAt).toMinutes();
        if (minutesRemaining <= 0) {
            return ms.get(MApptMgmt.payment_deadline_passed);
        }
        String expiryTime = holdExpiresAt.format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a"));
        String durationText = formatMinutesHumanReadable((int) minutesRemaining);
        return ms.get(MApptMgmt.payment_deadline_note, expiryTime, durationText);
    }

    private String formatMinutesHumanReadable(int totalMinutes) {
        if (totalMinutes <= 0) {
            return "0 minutes";
        }
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        StringBuilder sb = new StringBuilder();
        if (hours > 0) {
            sb.append(hours);
            sb.append(hours == 1 ? " hour" : " hours");
        }
        if (hours > 0 && minutes > 0) {
            sb.append(" and ");
        }
        if (minutes > 0) {
            sb.append(minutes);
            sb.append(minutes == 1 ? " minute" : " minutes");
        }
        return sb.toString();
    }
}
