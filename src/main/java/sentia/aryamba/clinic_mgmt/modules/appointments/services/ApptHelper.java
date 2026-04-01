package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MApptMgmt;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptMeetingEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptPaymentEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.MeetingParticipantEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptSchedulingPolicy;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptMeetingRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptPaymentRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptRepo;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.MeetingParticipantRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.services.NamedLockService;
import sentia.aryamba.clinic_mgmt.modules.session.models.CurrentActor;
import sentia.aryamba.clinic_mgmt.modules.session.services.StaffAccessService;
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
    private final NamedLockService namedLockService;
    private final StaffAccessService staffAccessService;


    /**
     * Check weather the actor has permission to perform actions on appointment.
     * Staff actors require specific permissions.
     * Patient actors can only act on their own appointments.
     * <p>
     * Code Review: COMPLETED
     */
    public void checkPermissionForActor(@NotNull CurrentActor actor, Long apptId, String permission, String errorTitle) {
        if (actor.getType().isStaff()) {
            staffAccessService.checkPermission(actor.asStaff(), permission);
        } else if (actor.getType().isPatient()) {
            boolean exists = apptRepo.existsByApptIdAndPatientId(apptId, actor.getActorId());
            if (!exists) {
                HttpError error = HttpError.forbidden(ms.get(MApptMgmt.common_appt_not_found_detail));
                throw HttpException.fromError(errorTitle, error);
            }
        }
    }


    /**
     * Retrieves the appointment scheduling policy for a given facility and user type.
     * Code Review: COMPLETED
     */
    public ApptSchedulingPolicy getApptSchedulingPolicy(@NotNull Long facilityId, @NotNull UserType userType) {
        ApptSchedulingPolicy configs = new ApptSchedulingPolicy();
        configs.setBookingDateLimit(apptConfigHelper.getBookingLimitDate(facilityId));
        configs.setBookingMinAdvanceMinutes(apptConfigHelper.getMinAdvanceBookingMinutes(facilityId, false));
        configs.setRescheduleMinAdvanceMinutes(apptConfigHelper.getMinAdvanceBookingMinutes(facilityId, true));
        configs.setRescheduleMinLeadTimeMinutes(apptConfigHelper.getRescheduleMinLeadTimeMinutes(facilityId, userType));
        configs.setCancellationMinLeadTimeMinutes(apptConfigHelper.getCancellationMinLeadTimeMinutes(facilityId, userType));
        return configs;
    }


    /**
     * Locks the appointment lifecycle for the given appointment ID.
     * Prevents concurrent modifications in lifecycle operations - CONFIRMED, CANCELLED, COMPLETED.
     * Code Review: COMPLETED
     */
    public void lockApptLifecycle(@NotNull Long apptId) {
        String lockName = String.format(ApptKeys.LOCK_APPT_LIFECYCLE_KEY_PATTERN, apptId);
        namedLockService.lock(lockName);
    }

    /**
     * Fetch the paid appointment by facility ID and appointment ID, or throw bad request error if not found or not paid.
     * Code Review: COMPLETED
     */
    public ApptEntity fetchAndAssertPaidApptByFacilityIdAndApptId(@NotNull Long facilityId, @NotNull Long apptId, @NotNull String errorTitle) {
        ApptEntity apptEntity = apptRepo.findByFacilityIdAndApptId(facilityId, apptId).orElse(null);
        if (apptEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.common_appt_not_found_detail));
            throw HttpException.fromError(errorTitle, error);
        }
        if (Boolean.TRUE.equals(apptEntity.getIsFreeAppointment())) {
            HttpError error = HttpError.badRequest(ms.get(MApptMgmt.common_appt_not_paid_detail));
            throw HttpException.fromError(errorTitle, error);
        }
        return apptEntity;
    }


    /**
     * Fetch the appointment payment by appointment ID, or throw a generic 404 error if not found.
     * Code Review: COMPLETED
     */
    public ApptPaymentEntity fetchAndAssertApptPaymentByApptId(@NotNull Long apptId, @NotNull String errorTitle) {
        ApptPaymentEntity apptPaymentEntity = apptPaymentRepo.findByApptId(apptId).orElse(null);
        if (apptPaymentEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.common_appt_payment_not_found_detail));
            throw HttpException.fromError(errorTitle, error);
        }
        return apptPaymentEntity;
    }


    /**
     * Fetch the appointment by facility ID and appointment ID, or throw a generic 404 error if not found.
     * Code Review: COMPLETED
     */
    public ApptEntity fetchAndAssertApptByFacilityIdAndApptId(@NotNull Long facilityId, @NotNull Long apptId, @NotNull String errorTitle) {
        ApptEntity apptEntity = apptRepo.findByFacilityIdAndApptId(facilityId, apptId).orElse(null);
        if (apptEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.common_appt_not_found_detail));
            throw HttpException.fromError(errorTitle, error);
        }
        return apptEntity;
    }


    /**
     * Fetch the appointment by appointment ID and patient ID, or throw a generic 404 error if not found.
     * Code Review: COMPLETED
     */
    public ApptEntity fetchAndAssertApptByApptIdAndPatientId(@NotNull Long appId, @NotNull String patientId, @NotNull String errorTitle) {
        ApptEntity apptEntity = apptRepo.findByApptIdAndPatientId(appId, patientId).orElse(null);
        if (apptEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.common_appt_not_found_detail));
            throw HttpException.fromError(errorTitle, error);
        }
        return apptEntity;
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

    public ApptEntity fetchAndAssertApptById(@NotNull Long apptId, @NotNull String errorTitle) {
        ApptEntity apptEntity = apptRepo.findById(apptId).orElse(null);
        if (apptEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MApptMgmt.common_appt_not_found_detail));
            throw HttpException.fromError(errorTitle, error);
        }
        return apptEntity;
    }

    /**
     * Clears expiry flags on an appointment.
     * Use when an expired appointment is being cancelled or rescheduled.
     * Code Review: COMPLETED
     */
    public void clearExpiryFlags(@NotNull ApptEntity appt) {
        appt.setIsExpired(false);
        appt.setExpiredAt(null);
    }
}
