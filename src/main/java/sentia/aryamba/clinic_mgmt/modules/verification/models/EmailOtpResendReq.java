package sentia.aryamba.clinic_mgmt.modules.verification.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class EmailOtpResendReq {

    @NotBlank
    private String actionId;
}