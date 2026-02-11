package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.CommonFormPolicy;
import sentia.aryamba.clinic_mgmt.modules.commons.models.FileUploadPolicy;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ImageUploadPolicy;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.constants.DoctorConst;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

/**
 * Code Review: COMPLETED
 */
@Getter
@Setter
public class StaffUpsertPolicy {
    private ImageUploadPolicy profileUploadPolicy;
    private FileUploadPolicy signUploadPolicy;
    private FileUploadPolicy certUploadPolicy;
    private CommonFormPolicy commonFormPolicy;

    private int firstNameMaxLength = EntityConst.PERSON_NAME_PART_MAX_LEN;
    private int lastNameMaxLength = EntityConst.PERSON_NAME_PART_MAX_LEN;
    private int usernameMaxLength = EntityConst.USERNAME_MAX_LEN;
    private int qualificationMaxLength = DoctorConst.QUALIFICATION_MAX_LEN;
    private int specialtyMaxLength = DoctorConst.SPECIALITY_MAX_LEN;
    private int registrationNumberMaxLength = DoctorConst.REGISTRATION_NO_MAX_LEN;
}