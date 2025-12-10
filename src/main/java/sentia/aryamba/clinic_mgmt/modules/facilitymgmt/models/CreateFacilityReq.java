package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.FacilityConst;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateFacilityReq {

    @NotBlank
    @Size(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String superAdminPassword;

    @NotBlank
    @Size(max = FacilityConst.NAME_MAX_LEN)
    private String facilityName;

    @NotBlank
    @Size(min = EntityConst.EMAIL_MIN_LEN, max = EntityConst.EMAIL_MAX_LEN)
    private String adminEmail;

    @NotBlank
    @Size(min = EntityConst.PASSWORD_MIN_LEN, max = EntityConst.PASSWORD_MAX_LEN)
    private String adminPassword;
}
