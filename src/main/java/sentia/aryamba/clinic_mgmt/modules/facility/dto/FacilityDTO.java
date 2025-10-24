package sentia.aryamba.clinic_mgmt.modules.facility.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
public class FacilityDTO {

    @Schema(description = "Facility ID (auto-generated)", accessMode = Schema.AccessMode.READ_ONLY)
    @JsonProperty(access = Access.READ_ONLY)

    private Integer facilityId;
    private String facilityName;
    private String facilityType;
    private String facilityLogo;
    private String addressLine1;
    private String addressLandmark;
    private String city;
    private String state;
    private String pincode;
    private String country;
    private String contactNumber;
    private String website;
    private String email;
    private Boolean isActive;
    private LocalDateTime activatedAt;
    private LocalDateTime inactivatedAt;
    private String inactiveReason;
    private String createdBy;
    private LocalDateTime createdDate;
    private String updatedBy;
    private LocalDateTime updatedDate;


}

