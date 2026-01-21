package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.RefundTier;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.Channel;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
public class ApptConfigHelper {

    private final ConfigService configService;

    //#region Booking Configuration

    public int getMinAdvanceBookingMinutes(@NotNull Long facilityId, boolean isRescheduling) {
        int minAdvanceMinutes;

        if (isRescheduling) {
            minAdvanceMinutes = configService.getIntegerValue(facilityId, ApptKeys.RESCHEDULE_MIN_ADVANCE_MINUTES).orElse(0);
        } else {
            minAdvanceMinutes = configService.getIntegerValue(facilityId, ApptKeys.BOOKING_MIN_ADVANCE_MINUTES).orElse(30);
        }

        if (minAdvanceMinutes < 0) {
            throw new IllegalStateException(String.format("Invalid minimum advance booking time: %d minutes for facility %s. Value must be non-negative.", minAdvanceMinutes, facilityId));
        }
        return minAdvanceMinutes;
    }

    public int getMaxFutureBookingDays(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.MAX_FUTURE_BOOKING_DAYS).orElse(7);
    }

    public LocalDate getBookingLimitDate(@NotNull Long facilityId) {
        return LocalDate.now().plusDays(getMaxFutureBookingDays(facilityId));
    }

    public boolean isPatientSelfBookingEnabled(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, ApptKeys.PATIENT_SELF_BOOKING_ENABLED).orElse(true);
    }

    public boolean isPatientSelfRescheduleEnabled(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, ApptKeys.PATIENT_SELF_RESCHEDULE_ENABLED).orElse(false);
    }

    public boolean isPatientSelfCancellationEnabled(@NotNull Long facilityId) {
        return configService.getBooleanValue(facilityId, ApptKeys.PATIENT_SELF_CANCEL_ENABLED).orElse(false);
    }
    //#endregion

    //#region Rescheduling & Cancellation

    public int getStaffRescheduleMinLeadTimeMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.STAFF_RESCHEDULE_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    public int getPatientRescheduleMinLeadTimeMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.PATIENT_RESCHEDULE_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    public int getPatientCancellationMinLeadTimeMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.PATIENT_CANCEL_MIN_LEAD_TIME_MINUTES).orElse(120);
    }

    public int getStaffCancellationMinLeadTimeMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.STAFF_CANCEL_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    public int getCancellationMinLeadTimeMinutes(@NotNull Long facilityId, @NotNull UserType userType) {
        if (userType.isStaff()) {
            return getStaffCancellationMinLeadTimeMinutes(facilityId);
        } else if(userType.isPatient()) {
            return getPatientCancellationMinLeadTimeMinutes(facilityId);
        } else {
            throw new IllegalArgumentException("Invalid user type: " + userType);
        }
    }
    //#endregion

    //#region Slot Management

    public int getSlotHoldDurationMinutes(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.SLOT_HOLD_DURATION_MINUTES).orElse(15);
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

    
    //#endregion
    
    public String getSystemCancellationReasonPaymentTimeout(@NotNull Long facilityId) {
        return configService.getStringValue(facilityId, ApptKeys.SYSTEM_CANCELLATION_REASON_PAYMENT_TIMEOUT)
                .orElse("Payment timeout - auto-cancelled");
    }

    //#endregion

    //#region Payment Gateway

    public int getPgSyncMinIntervalSeconds(@NotNull Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.PG_SYNC_MIN_INTERVAL_SECONDS).orElse(30);
    }
    
    //#endregion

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