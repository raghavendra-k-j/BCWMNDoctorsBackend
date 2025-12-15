package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptCommonConst;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfigurations;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;

import java.time.LocalDate;

/**
 * Service for managing appointment-related configurations at facility level.
 */
@Service
@RequiredArgsConstructor
public class ApptConfigHelper {

    private final ConfigService configService;

    /**
     * Gets the minimum advance time in minutes for booking or rescheduling.
     * Example: 30 minutes means slots must start at least 30 minutes from now.
     *
     * @param facilityId     The facility ID
     * @param isRescheduling true for rescheduling, false for new bookings
     * @return Minimum advance time in minutes (0 or positive)
     * @throws IllegalStateException if configured value is negative
     */
    public int getMinAdvanceBookingMinutes(Long facilityId, boolean isRescheduling) {
        int minAdvanceMinutes;
        if (isRescheduling) {
            minAdvanceMinutes = configService.getIntegerValue(facilityId, ApptCommonConst.KEY_RESCHEDULE_MIN_ADVANCE_MINUTES).orElse(0);
        } else {
            minAdvanceMinutes = configService.getIntegerValue(facilityId, ApptCommonConst.KEY_BOOKING_MIN_ADVANCE_MINUTES).orElse(30);
        }
        if (minAdvanceMinutes < 0) {
            throw new IllegalStateException(String.format("Invalid minimum advance booking time: %d minutes for facility %s. Value must be non-negative.", minAdvanceMinutes, facilityId));
        }
        return minAdvanceMinutes;
    }

    /**
     * Gets the maximum days into the future that appointments can be booked.
     * Default: 7 days
     */
    public int getMaxFutureBookingDays(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_MAX_FUTURE_BOOKING_DAYS).orElse(7);
    }

    /**
     * Computes the last date on which appointments can be booked from today.
     */
    public LocalDate getBookingLimitDate(Long facilityId) {
        return LocalDate.now().plusDays(getMaxFutureBookingDays(facilityId));
    }

    /**
     * Gets minimum lead time in minutes for staff to reschedule an appointment.
     * Default: 0 minutes (staff can reschedule anytime)
     */
    public int getStaffRescheduleMinLeadTimeMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_STAFF_RESCHEDULE_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    /**
     * Gets minimum lead time in minutes for patients to cancel an appointment.
     * Default: 120 minutes (2 hours notice required)
     */
    public int getPatientCancellationMinLeadTimeMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_PATIENT_CANCEL_MIN_LEAD_TIME_MINUTES).orElse(120);
    }

    /**
     * Gets minimum lead time in minutes for staff to cancel an appointment.
     * Default: 0 minutes (staff can cancel anytime)
     */
    public int getStaffCancellationMinLeadTimeMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_STAFF_CANCEL_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    /**
     * Gets slot hold timeout in minutes for TENTATIVE appointments awaiting payment.
     * Default: 15 minutes
     */
    public int getSlotHoldDurationMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptCommonConst.KEY_SLOT_HOLD_DURATION_MINUTES).orElse(15);
    }

    /**
     * Retrieves all appointment configurations for a facility.
     */
    public ApptConfigurations getApptConfigurations(Long facilityId) {
        ApptConfigurations configs = new ApptConfigurations();
        configs.setBookingDateLimit(getBookingLimitDate(facilityId));
        configs.setBookingMinAdvanceMinutes(getMinAdvanceBookingMinutes(facilityId, false));
        configs.setRescheduleMinAdvanceMinutes(getMinAdvanceBookingMinutes(facilityId, true));
        configs.setStaffRescheduleMinLeadTimeMinutes(getStaffRescheduleMinLeadTimeMinutes(facilityId));
        configs.setPatientCancellationMinLeadTimeMinutes(getPatientCancellationMinLeadTimeMinutes(facilityId));
        configs.setStaffCancellationMinLeadTimeMinutes(getStaffCancellationMinLeadTimeMinutes(facilityId));
        return configs;
    }
}