package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;

/*
 * Code Review: COMPLETED
*/ 
@Getter
@Setter
public class AddressPolicy {
    private int addressLine1MaxLength = EntityConst.ADDRESS_LINE_MAX_LEN;
    private int addressLandmarkMaxLength = EntityConst.ADDRESS_LANDMARK_MAX_LEN;
    private int cityMaxLength = EntityConst.CITY_NAME_MAX_LEN;
    private int stateMaxLength = EntityConst.STATE_NAME_MAX_LEN;
    private int pincodeMaxLength = EntityConst.PINCODE_MAX_LEN;
    private int countryMaxLength = EntityConst.COUNTRY_NAME_MAX_LEN;
}
