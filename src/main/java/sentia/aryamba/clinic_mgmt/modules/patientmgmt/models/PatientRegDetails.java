package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PatientRegDetails {

    private Long Id;
    private String womanId;
    private Integer facilityId;
    private Integer branchId;
    private String regMode;
    private String userId;
    private String womanName;
    private String photoUrl;
    private String hospitalNo;
    private LocalDate dob;
    private Integer  age;
    private String  occupation;
    private String addressLine1;
    private String addressLine2;
    private Integer  pincode;
    private String  city;
    private String  state;
    private String  country;
    private String phonePrimary;
    private String phoneSecondary;
    private String whatsappNo;
    private String  email;
    private Integer bloodGroup;
    private Integer bloodRhFactor;
    private String husbandName;
    private String husbandOccupation;
    private Integer husbandBloodGroup;
    private String emergencyContactName;
    private String emergencyContactNo;
    private String emergencyRelationship;
    private String  allergies;
    private String regRiskFactors;
    private String womanAllrisks;
    private String planOfManagement;
    private Integer pregnancyStatus;
    private String mensturalCycle;
    private String  height;
    private String  weight;
    private String basicComments;
    private String consultantIncharge;
    private Integer womanTACAccept;
    private LocalDateTime TACAcceptedat;
    private Integer womanIsactive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;
}
