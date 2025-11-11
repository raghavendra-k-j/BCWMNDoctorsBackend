package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePatientReq {

    private String hospitalNo;
    private String name;
    private LocalDate dob;
    private String phone;
    private String email;
    private String whatsappNumber;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String emergencyContactName;
    private String emergencyContactRelationship;
    private String emergencyContactPhone;
}
