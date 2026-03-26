package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Unified login request for both Staff and Patient authentication.
 * The userType field determines which authentication flow to use.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoginReq {

    @NotNull
    private Long facilityId;

    @NotBlank
    @Size(max = EntityConst.LOGIN_IDENTIFIER_MAX_LEN)
    private String identifier;

    @NotBlank
    private String password;

    @NotNull
    private UserType userType;
}