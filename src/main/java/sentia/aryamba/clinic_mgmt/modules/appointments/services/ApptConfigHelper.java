package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.constants.ApptKeys;
import sentia.aryamba.clinic_mgmt.modules.appointments.models.ApptConfigurations;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.Channel;

/**
 * Service for managing appointment-related configurations at facility level.
 */
@Service
@RequiredArgsConstructor
public class ApptConfigHelper {

    private final ConfigService configService;

    //#region Booking Configuration


    public int getMinAdvanceBookingMinutes(Long facilityId, boolean isRescheduling) {
        int minAdvanceMinutes;

        // Fetch the appropriate configuration based on the operation type
        if (isRescheduling) {
            minAdvanceMinutes = configService.getIntegerValue(facilityId, ApptKeys.RESCHEDULE_MIN_ADVANCE_MINUTES).orElse(0);
        } else {
            minAdvanceMinutes = configService.getIntegerValue(facilityId, ApptKeys.BOOKING_MIN_ADVANCE_MINUTES).orElse(30);
        }

        // Validate that the retrieved value is valid
        if (minAdvanceMinutes < 0) {
            throw new IllegalStateException(String.format("Invalid minimum advance booking time: %d minutes for facility %s. Value must be non-negative.", minAdvanceMinutes, facilityId));
        }
        return minAdvanceMinutes;
    }


    public int getMaxFutureBookingDays(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.MAX_FUTURE_BOOKING_DAYS).orElse(7);
    }


    public LocalDate getBookingLimitDate(Long facilityId) {
        return LocalDate.now().plusDays(getMaxFutureBookingDays(facilityId));
    }


    public boolean isPatientSelfBookingEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, ApptKeys.PATIENT_SELF_BOOKING_ENABLED).orElse(true);
    }


    public boolean isPatientSelfRescheduleEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, ApptKeys.PATIENT_SELF_RESCHEDULE_ENABLED).orElse(false);
    }

    //#endregion

    //#region Rescheduling & Cancellation Support


    public int getStaffRescheduleMinLeadTimeMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.STAFF_RESCHEDULE_MIN_LEAD_TIME_MINUTES).orElse(0);
    }


    public int getPatientRescheduleMinLeadTimeMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.PATIENT_RESCHEDULE_MIN_LEAD_TIME_MINUTES).orElse(0);
    }


    public int getPatientCancellationMinLeadTimeMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.PATIENT_CANCEL_MIN_LEAD_TIME_MINUTES).orElse(120);
    }


    public int getStaffCancellationMinLeadTimeMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.STAFF_CANCEL_MIN_LEAD_TIME_MINUTES).orElse(0);
    }

    //#endregion

    //#region Slot Management


    public int getSlotHoldDurationMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.SLOT_HOLD_DURATION_MINUTES).orElse(15);
    }

    //#endregion

    //#region Refund Configuration


    public int getFullRefundWindowMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.FULL_REFUND_WINDOW_MINUTES).orElse(1440);
    }


    public int getPartialRefundPercentage(Long facilityId) {
        return configService.getIntegerValue(facilityId, ApptKeys.PARTIAL_REFUND_PERCENTAGE).orElse(50);
    }


    public boolean isStaffCanEditRefund(Long facilityId) {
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

    //#region Data Providers


    public ApptConfigurations getApptConfigurations(Long facilityId) {
        ApptConfigurations configs = new ApptConfigurations();
        configs.setBookingDateLimit(getBookingLimitDate(facilityId));
        configs.setBookingMinAdvanceMinutes(getMinAdvanceBookingMinutes(facilityId, false));
        configs.setRescheduleMinAdvanceMinutes(getMinAdvanceBookingMinutes(facilityId, true));
        configs.setStaffRescheduleMinLeadTimeMinutes(getStaffRescheduleMinLeadTimeMinutes(facilityId));
        configs.setPatientRescheduleMinLeadTimeMinutes(getPatientRescheduleMinLeadTimeMinutes(facilityId));
        configs.setPatientCancellationMinLeadTimeMinutes(getPatientCancellationMinLeadTimeMinutes(facilityId));
        configs.setStaffCancellationMinLeadTimeMinutes(getStaffCancellationMinLeadTimeMinutes(facilityId));
        return configs;
    }

    //#endregion

    //#region Private Helper Methods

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