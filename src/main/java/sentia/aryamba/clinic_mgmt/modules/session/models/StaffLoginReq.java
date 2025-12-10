package sentia.aryamba.clinic_mgmt.modules.session.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StaffLoginReq {

    @NotNull
    private Long facilityId;

    @NotNull
    private Long branchId;

    @NotBlank
    @Size(max = EntityConst.LOGIN_IDENTIFIER_MAX_LEN)
    private String identifier;

    @NotBlank
    private String password;
}