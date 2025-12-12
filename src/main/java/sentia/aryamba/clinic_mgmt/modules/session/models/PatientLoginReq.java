package sentia.aryamba.clinic_mgmt.modules.session.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientLoginReq {

    @NotNull
    private Long facilityId;

    @NotBlank
    @Size(max = EntityConst.LOGIN_IDENTIFIER_MAX_LEN)
    private String identifier;

    @NotBlank
    private String password;
}
