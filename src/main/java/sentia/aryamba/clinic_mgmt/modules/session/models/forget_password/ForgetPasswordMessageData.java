package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.AbstractNotifiableData;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ForgetPasswordMessageData extends AbstractNotifiableData {
    String otp;
    int otpValidityMinutes;
    String userIdentifier;
}
