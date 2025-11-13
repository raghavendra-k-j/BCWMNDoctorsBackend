package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreatePatientReq {

    // Basic Details
    private String hospitalNo;
    private String name;
    private LocalDate dob;

    // Contact Details
    private String phone;
    private String email;
    private String whatsappNumber;

    // Address Details
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String pincode;

    // Emergency Contact Details
    private String emergencyContactName;
    private String emergencyContactRelationship;
    private String emergencyContactPhone;
}
