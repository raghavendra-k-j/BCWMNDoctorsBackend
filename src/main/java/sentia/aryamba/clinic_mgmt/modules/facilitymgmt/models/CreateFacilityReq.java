package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

/**
 * DTO model for creating a new facility.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateFacilityReq extends UpsertFacilityReq {

    @NotBlank
    @Size(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String superAdminPassword;

    @NotBlank
    @Size(min = EntityConst.EMAIL_MIN_LEN, max = EntityConst.EMAIL_MAX_LEN)
    private String adminEmail;

    @NotBlank
    @Size(max = EntityConst.PHONE_MAX_LEN)
    private String adminPhone;

    @NotBlank
    @Size(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String adminPassword;
}
