package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.constants.EntityConst;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.constants.BranchConst;
import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.BranchType;

/**
 * Dto model for creating and updating a facility branch.
 * Code Review: COMPLETED
 */
@Getter
@Setter
public class BranchUpsertReq {

    private Long branchId;

    @JsonIgnore
    private Long facilityId;

    @NotNull
    private BranchType type;

    @NotBlank
    @Size(max = BranchConst.NAME_MAX_LENGTH)
    private String name;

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
}
