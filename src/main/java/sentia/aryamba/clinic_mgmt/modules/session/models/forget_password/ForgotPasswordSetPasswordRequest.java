package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ForgotPasswordSetPasswordRequest {
    private String password;
    private String otpSessionId;
}


