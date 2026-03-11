package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForgetPasswordRequest {
    @NotBlank(message = "Recipient is required")
    private String recipient;

    @NotNull(message = "UserType is required")
    private UserType userType;

    @NotNull(message = "ChannelType is required")
    private ChannelType channelType;
}
