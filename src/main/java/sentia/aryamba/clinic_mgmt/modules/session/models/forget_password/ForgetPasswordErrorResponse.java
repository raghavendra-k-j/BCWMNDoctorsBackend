package sentia.aryamba.clinic_mgmt.modules.session.models.forget_password;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Setter
@Getter
@AllArgsConstructor
public class ForgetPasswordErrorResponse {
    private String message;
}
