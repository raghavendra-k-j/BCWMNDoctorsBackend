package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.CommonFormPolicy;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ImageUploadPolicy;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.BranchConst;

/**
 * Code Review: COMPLETED
 */
@Getter
@Setter
public class BranchUpsertPolicy {

    private ImageUploadPolicy logoUploadPolicy;
    private CommonFormPolicy commonFormPolicy;

    private int nameMaxLength = BranchConst.NAME_MAX_LENGTH;

}
