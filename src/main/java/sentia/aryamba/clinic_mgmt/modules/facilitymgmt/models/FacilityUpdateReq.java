package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.FacilityConst;

@Data
public class FacilityUpdateReq {
    @NotBlank
    @Size(max = FacilityConst.NAME_MAX_LEN)
    private String name;
    @NotBlank
    @Size(max = FacilityConst.TYPE_MAX_LEN)
    private String type;
    @NotBlank
    @Size(max = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine1;
    @Size(max = EntityConst.ADDRESS_LANDMARK_MAX_LEN)
    private String addressLandmark;
    @NotBlank
    @Size(max = EntityConst.CITY_NAME_MAX_LEN)
    private String city;
    @NotBlank
    @Size(max = EntityConst.STATE_NAME_MAX_LEN)
    private String state;
    @NotBlank
    @Size(min = EntityConst.PINCODE_LEN, max = EntityConst.PINCODE_LEN)
    private String pincode;
    @NotBlank
    @Size(max = EntityConst.COUNTRY_NAME_MAX_LEN)
    private String country;
    @NotBlank
    @Size(max = EntityConst.PHONE_MAX_LEN)
    private String phone;
    @Size(max = EntityConst.WEBSITE_MAX_LEN)
    private String website;
    @Email
    @Size(max = EntityConst.EMAIL_MAX_LEN)
    private String email;
}
