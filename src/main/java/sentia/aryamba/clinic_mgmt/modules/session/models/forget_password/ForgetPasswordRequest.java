package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password;

import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForgetPasswordRequest {
    private String recipient;
    private UserType userType;
    private ChannelType channelType;
}
