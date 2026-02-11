package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import sentia.aryamba.clinic_mgmt.modules.facilitymgmt.entity.FacilityType;

import java.time.LocalDateTime;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/*
* Code Review: COMPLETED
*/
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FacilityDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    private String name;
    private String brandName;
    private FacilityType type;
    private String logo;

    private String addressLine1;
    private String addressLandmark;
    private String city;
    private String state;
    private String pincode;
    private String country;

    private String contactNumber;
    private String website;
    private String email;

    private String abbrevation;
    private String printableName;
    private String teleconsultationPhone;

    private Boolean isActive;
    private LocalDateTime activatedAt;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;


}
