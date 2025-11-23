package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.core.validations.TrimmedSize;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.FacilityConst;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FacilityUpdateReq {

    @NotBlank
    @TrimmedSize(max = FacilityConst.NAME_MAX_LEN)
    private String name;

    @NotBlank
    @TrimmedSize(max = FacilityConst.TYPE_MAX_LEN)
    private String type;

    @NotBlank
    @TrimmedSize(max = EntityConst.ADDRESS_LINE_MAX_LEN)
    private String addressLine1;

    @TrimmedSize(max = EntityConst.ADDRESS_LANDMARK_MAX_LEN)
    private String addressLandmark;

    @NotBlank
    @TrimmedSize(max = EntityConst.CITY_NAME_MAX_LEN)
    private String city;

    @NotBlank
    @TrimmedSize(max = EntityConst.STATE_NAME_MAX_LEN)
    private String state;

    @NotBlank
    @TrimmedSize(max = EntityConst.PINCODE_MAX_LEN, min = EntityConst.PINCODE_MIN_LEN)
    private String pincode;

    @NotBlank
    @TrimmedSize(max = EntityConst.COUNTRY_NAME_MAX_LEN)
    private String country;

    @NotBlank
    @TrimmedSize(max = EntityConst.PHONE_MAX_LEN)
    private String phone;

    @Email
    @TrimmedSize(max = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @TrimmedSize(max = EntityConst.WEBSITE_MAX_LEN)
    private String website;

    @NotBlank
    @TrimmedSize(max = EntityConst.PHONE_MAX_LEN)
    private String teleconsultationPhone;
}
