package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Dto model for initiating the account setup process.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class AccountSetupInitReq {

    @NotNull
    private Long facilityId;

    @NotNull
    private UserType userType;

    @NotBlank
    private String identifier;
}