package sentia.aryamba.clinic_mgmt.modules.facilitymgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class FacilityDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    private String facilityCode;

    private String name;
    private String type;

    private String logoUrl;
    private String addressLine1;
    private String addressLandmark;
    private String city;
    private String state;
    private String pincode;
    private String country;
    private String phone;
    private String email;
    private String website;
    private String teleconsultationPhone;


}
