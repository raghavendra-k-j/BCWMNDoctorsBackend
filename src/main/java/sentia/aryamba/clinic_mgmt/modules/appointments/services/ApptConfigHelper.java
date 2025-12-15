package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCommonConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfigurations;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;

@Service
@RequiredArgsConstructor
public class ApptConfigHelper {

    private final ConfigService configService;

    /**
     * Cutoff time in minutes for querying available slots.
     * This helps enforce a buffer period before the appointment time.
     * For example, if the cutoff time is 30 minutes, and the current time is 10:00
     * AM,
     * then only slots starting from 10:30 AM onwards will be returned.
     */
    public int querySlotsCutoffTime(Long facilityId, boolean isRescheduling) {
        int cutoffTimeInMinutes;
        if (isRescheduling) {
            cutoffTimeInMinutes = configService
                    .getIntegerValue(facilityId, ApptCommonConst.KEY_QUERY_SLOTS_RESCHEDULE_CUTOFF_TIME).orElse(0);
        } else {
            cutoffTimeInMinutes = configService
                    .getIntegerValue(facilityId, ApptCommonConst.KEY_QUERY_SLOTS_NEW_APPT_CUTOFF_TIME).orElse(0);
        }
        if (cutoffTimeInMinutes < 0) {
            throw new IllegalStateException(
                    String.format("Invalid cutoff time configuration: %d minutes for facility %s. "
                            + "Cutoff time must be non-negative.", cutoffTimeInMinutes, facilityId));
        }
        return cutoffTimeInMinutes;
    }

    /**
     * The maximum number of days into the future that appointments can be booked.
     * Default: 7 days
     */
    public int getMaxFutureBookingDays(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_MAX_FUTURE_BOOKING_DAYS).orElse(7);
    }

    /**
     * Compute the booking limit date based on the maximum future booking days.
     */
    public LocalDate getBookingLimitDate(Long facilityId) {
        return LocalDate.now().plusDays(getMaxFutureBookingDays(facilityId));
    }

    /**
     * The minimum lead time in minutes required for staff to reschedule an
     * appointment.
     * Default: 0 minutes
     */
    public int getStaffRescheduleMinLeadTime(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_STAFF_RESCHEDULE_LEAD_TIME).orElse(0);
    }

    /**
     * The minimum lead time in minutes required for patients to cancel an
     * appointment.
     * Default: 60 minutes
     */
    public int getPatientCancellationMinLeadTime(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_PATIENT_CANCEL_LEAD_TIME).orElse(60);
    }

    /**
     * The minimum lead time in minutes required for staff to cancel an appointment.
     * Default: 0 minutes
     */
    public int getStaffCancellationMinLeadTime(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_STAFF_CANCEL_LEAD_TIME).orElse(0);
    }

    public ApptConfigurations getApptConfigurations(Long facilityId) {
        ApptConfigurations configs = new ApptConfigurations();
        configs.setBookingDateLimit(getBookingLimitDate(facilityId));
        configs.setStaffRescheduleMinLeadTimeMinutes(getStaffRescheduleMinLeadTime(facilityId));
        configs.setPatientCancellationMinLeadTimeMinutes(getPatientCancellationMinLeadTime(facilityId));
        configs.setStaffCancellationMinLeadTimeMinutes(getStaffCancellationMinLeadTime(facilityId));
        return configs;
    }

    /**
     * Get the slot hold timeout in minutes.
     * After this duration, unpaid TENTATIVE appointments will have their slots
     * released.
     * Default: 15 minutes
     */
    public int getSlotHoldTimeoutMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_SLOT_HOLD_DURATION_MINUTES).orElse(15);
    }
}