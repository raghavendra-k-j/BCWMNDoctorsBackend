package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.CommonFormPolicy;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ImageUploadPolicy;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.FacilityConst;

/**
 * Code Review: COMPLETED
 */
@Getter
@Setter
public class FacilityUpsertPolicy {

    private ImageUploadPolicy logoUploadPolicy;
    private CommonFormPolicy commonFormPolicy;

    private int nameMaxLength = FacilityConst.NAME_MAX_LEN;
    private int brandNameMaxLength = FacilityConst.BRAND_NAME_MAX_LEN;
    private int abbrevationMaxLength = FacilityConst.ABBREVATION_MAX_LEN;
    private int printableNameMaxLength = FacilityConst.PRINTABLE_NAME_MAX_LEN;
}
