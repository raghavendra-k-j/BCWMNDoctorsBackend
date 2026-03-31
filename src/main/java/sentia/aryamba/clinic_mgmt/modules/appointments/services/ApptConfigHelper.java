package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.notification.models.Channel;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class ApptConfigHelper {

    private final ConfigService configService;

    //#region Booking Configuration

    /**
     * Gets the minimum advance booking time in minutes.
     * Default: 0 minutes for new bookings, 0 minutes for rescheduling.
     * Code Review: COMPLETED
     */
    public int getMinAdvanceBookingMinutes(@NotNull Long facilityId, boolean isRescheduling) {
        int minAdvanceMinutes;
        if (isRescheduling) {
            minAdvanceMinutes = configService.getIntegerValue(facilityId, ApptKeys.RESCHEDULE_MIN_ADVANCE_MINUTES).orElse(0);
        } else {
            minAdvanceMinutes = configService.getIntegerValue(facilityId, ApptKeys.BOOKING_MIN_ADVANCE_MINUTES).orElse(0);
        }
        if (minAdvanceMinutes < 0) {
            throw new IllegalStateException(String.format("Invalid minimum advance booking time: %d minutes for facility %s. Value must be non-negative.", minAdvanceMinutes, facilityId));
        }
        return minAdvanceMinutes;
    }

    /**
     * Gets the maximum number of days in the future that bookings can be made.
     * Default: 7 days
     * Code Review: COMPLETED
     */
    public int getMaxFutureBookingDays(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.MAX_FUTURE_BOOKING_DAYS).orElse(7);
    }

    /**
     * Gets the booking limit date, which is the current date plus the maximum future booking days.
     * Default: Current date + 7 days
     * Code Review: COMPLETED
     */
    public LocalDate getBookingLimitDate(@NotNull Long facilityId) {
        return LocalDate.now().plusDays(getMaxFutureBookingDays(facilityId));
    }
    //#endregion

    //#region Rescheduling & Cancellation

    /**
     * Gets the minimum lead time in minutes required before staff can reschedule an appointment.
     * Default: 0 minutes
     * Code Review: COMPLETED
     */
    public int getStaffRescheduleMinLeadTimeMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.STAFF_RESCHEDULE_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    /**
     * Gets the minimum lead time in minutes required before patients can reschedule an appointment.
     * Default: 0 minutes
     * Code Review: COMPLETED
     */
    public int getPatientRescheduleMinLeadTimeMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.PATIENT_RESCHEDULE_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    /**
     * Gets the minimum lead time in minutes required before users can reschedule an appointment.
     * Default: 0 minutes for staff, 0 minutes for patients
     * Code Review: COMPLETED
     */
    public int getRescheduleMinLeadTimeMinutes(@NotNull Long facilityId, @NotNull UserType userType) {
        if (userType.isStaff()) {
            return getStaffRescheduleMinLeadTimeMinutes(facilityId);
        } else if (userType.isPatient()) {
            return getPatientRescheduleMinLeadTimeMinutes(facilityId);
        } else {
            throw new IllegalArgumentException("Invalid user type: " + userType);
        }
    }

    /**
     * Gets the minimum lead time in minutes required before users can reschedule an appointment.
     * Default: 0 minutes
     * Code Review: COMPLETED
     */
    public int getPatientCancellationMinLeadTimeMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.PATIENT_CANCEL_MIN_LEAD_TIME_MINUTES).orElse(120);
    }

    /**
     * Gets the minimum lead time in minutes required before staff can cancel an appointment.
     * Default: 0 minutes
     * Code Review: COMPLETED
     */
    public int getStaffCancellationMinLeadTimeMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.STAFF_CANCEL_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    /**
     * Gets the minimum lead time in minutes required before users can cancel an appointment.
     * Default: 0 minutes for staff, 120 minutes for patients
     * Code Review: COMPLETED
     */
    public int getCancellationMinLeadTimeMinutes(@NotNull Long facilityId, @NotNull UserType userType) {
        if (userType.isStaff()) {
            return getStaffCancellationMinLeadTimeMinutes(facilityId);
        } else if (userType.isPatient()) {
            return getPatientCancellationMinLeadTimeMinutes(facilityId);
        } else {
            throw new IllegalArgumentException("Invalid user type: " + userType);
        }
    }
    //#endregion

    //#region Slot Management

    /**
     * Gets the slot hold duration in minutes for tentative appointments.
     * Default: 15 minutes
     * Code Review: COMPLETED
     */
    public int getSlotHoldDurationMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.SLOT_HOLD_DURATION_MINUTES).orElse(15);
    }


    /**
     * Gets the appointment auto-expiry buffer time in minutes.
     * Default: 180 minutes (3 hours)
     * Code Review: COMPLETED
     */
    public int getApptAutoExpiryBufferMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.APPT_AUTO_EXPIRY_BUFFER_MINUTES).orElse(0);
    }

    /**
     * Gets the expired appointment reminder interval in minutes.
     * Default: 60 minutes.
     */
    public int getExpiredReminderIntervalMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.APPT_EXPIRED_REMINDER_INTERVAL_MINUTES).orElse(60);
    }
    //#endregion

    //#region Refund Configuration

    public int getEarlyRefundPercentage(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.EARLY_REFUND_PERCENTAGE).orElse(100);
    }

    public int getLateRefundPercentage(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.LATE_REFUND_PERCENTAGE).orElse(50);
    }

    public int getRefundPercentage(@NotNull Long facilityId, @NotNull RefundTier tier) {
        if (RefundTier.FULL_REFUND.equals(tier)) {
            return 100;
        }
        return tier == RefundTier.EARLY ? getEarlyRefundPercentage(facilityId) : getLateRefundPercentage(facilityId);
    }

    public int getEarlyRefundCutoffMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.EARLY_REFUND_CUTOFF_MINUTES).orElse(1440);
    }

    public boolean canStaffEditRefund(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, ApptKeys.STAFF_CAN_EDIT_REFUND).orElse(true);
    }

    //#endregion

    //#region Notification Configuration

    public List<Channel> getCreateNotificationChannels(Long facilityId) {
        return getNotificationChannels(facilityId, ApptKeys.APPOINTMENT_CREATE_CHANNELS);
    }

    public List<Channel> getConfirmNotificationChannels(Long facilityId) {
        return getNotificationChannels(facilityId, ApptKeys.APPOINTMENT_CONFIRM_CHANNELS);
    }

    public List<Channel> getRescheduleNotificationChannels(Long facilityId) {
        return getNotificationChannels(facilityId, ApptKeys.APPOINTMENT_RESCHEDULE_CHANNELS);
    }

    public List<Channel> getCancelNotificationChannels(Long facilityId) {
        return getNotificationChannels(facilityId, ApptKeys.APPOINTMENT_CANCEL_CHANNELS);
    }

    public List<Channel> getCompletedNotificationChannels(Long facilityId) {
        return getNotificationChannels(facilityId, ApptKeys.APPOINTMENT_COMPLETED_CHANNELS);
    }

    public List<Channel> getExpiredNotificationChannels(Long facilityId) {
        return getNotificationChannels(facilityId, ApptKeys.APPOINTMENT_EXPIRED_CHANNELS);
    }

    //#region Helpers
    private List<Channel> getNotificationChannels(Long facilityId, String configKey) {
        var channelsStr = configService.getList(facilityId, configKey);
        if (channelsStr.isEmpty()) {
            return List.of(Channel.EMAIL);
        }
        List<String> strList = channelsStr.stream().map(Object::toString).toList();
        return Channel.fromStrings(strList);
    }
    //#endregion
}
