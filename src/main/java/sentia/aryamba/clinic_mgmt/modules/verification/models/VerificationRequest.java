package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.ChannelType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@Data
@Setter
@Getter
@NoArgsConstructor
public class VerificationRequest {
    @NotBlank(message = "Recipient is required")
    private String recipient;

    @NotNull(message = "UserType is required")
    private UserType userType;

    @NotNull(message = "ChannelType is required")
    private ChannelType channelType;
}
