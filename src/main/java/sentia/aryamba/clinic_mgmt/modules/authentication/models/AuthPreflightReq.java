package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Request DTO for auth preflight check.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthPreflightReq {

    @NotNull
    private Long facilityId;

    @NotBlank
    private String identifier;

    @NotNull
    private UserType userType;
}
