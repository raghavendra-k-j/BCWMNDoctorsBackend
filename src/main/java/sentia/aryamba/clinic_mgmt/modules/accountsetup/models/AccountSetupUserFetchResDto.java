package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;


import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;

/**
 * Dto containing the found active user and the type of identifier used for lookup (email or phone).
 */
public record AccountSetupUserFetchResDto(IdentifierType identifierType, UserEntity userEntity) {

}

