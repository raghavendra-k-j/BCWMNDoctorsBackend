package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.FacilityConst;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityType;

/**
 * DTO model for updating a facility.
 * Code Review: COMPLETED
 */
@Getter
@Setter
public class UpsertFacilityReq {

    private Long facilityId;

    @NotBlank
    @Size(max = FacilityConst.NAME_MAX_LEN)
    private String name;

    @NotBlank
    @Size(max = FacilityConst.BRAND_NAME_MAX_LEN)
    private String brandName;

    @NotNull
    private FacilityType type;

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
    @Size(max = EntityConst.PINCODE_MAX_LEN)
    private String pincode;

    @NotBlank
    @Size(max = EntityConst.COUNTRY_NAME_MAX_LEN)
    private String country;

    @Size(max = EntityConst.PHONE_MAX_LEN)
    private String contactNumber;

    @Size(max = EntityConst.WEBSITE_MAX_LEN)
    private String website;

    @Size(max = EntityConst.EMAIL_MAX_LEN)
    private String email;

    @Size(max = FacilityConst.ABBREVATION_MAX_LEN)
    private String abbrevation;

    @Size(max = FacilityConst.PRINTABLE_NAME_MAX_LEN)
    private String printableName;

    @Size(max = EntityConst.PHONE_MAX_LEN)
    private String teleconsultationPhone;
}
