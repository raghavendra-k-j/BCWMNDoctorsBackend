package sentia.aryamba.clinic_mgmt.modules.verification.entities;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.notifications.message_notification.message_builder.MessageTemplateData;

@Getter
@Setter
@Data
public class VerificationMessageData extends MessageTemplateData {
    public Integer duration ;
    public String phone;
    public String otp;
}