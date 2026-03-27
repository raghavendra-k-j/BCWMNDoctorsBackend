package sentia.aryamba.clinic_mgmt.modules.accountsetup.notification.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.AbstractNotifiableData;

/**
 * Message data for account setup OTP notifications (SMS/WhatsApp).
 * Code Review: COMPLETED
 */
@Getter
@Setter
public class AccountSetupOtpMessageData extends AbstractNotifiableData {
    private String otp;
    private Integer otpValidityMinutes;
}
