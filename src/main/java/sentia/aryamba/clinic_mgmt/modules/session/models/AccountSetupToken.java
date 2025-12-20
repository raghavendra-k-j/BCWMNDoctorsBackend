package sentia.aryamba.clinic_mgmt.modules.session.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccountSetupToken {

    @NotNull
    private Long facilityId;

    @NotBlank
    private String token;

    private String emailToken;
}