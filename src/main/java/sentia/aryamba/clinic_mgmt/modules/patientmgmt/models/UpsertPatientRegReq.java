package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.BloodGroup;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UpsertPatientRegReq {

//    private Integer autoId;
    private String patientId;
    private Integer facilityId;
    private Integer branchId;
//    private String userId;
    private String name;
    private String profilePictureUrl;
    private String hospitalNo;
    private LocalDate dob;
    private Integer age;
    private String occupation;
    private String addressLine1;
    private String addressLine2;
    private String pincode;
    private String city;
    private String state;
    private String country;
    private String phonePrimary;
    private String phoneSecondary;
    private String whatsappNumber;
    private String email;
    private BloodGroup bloodGroup;
    private RhFactor bloodRhFactor;
    private String husbandName;
    private String husbandOccupation;
    private BloodGroup husbandBloodGroup;
    private RhFactor husbandBloodRhFactor;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String emergencyContactRelationship;
    private String allergies;
    private String riskFactors;
//    private String womanAllrisks;
    private String planOfManagement;
    private Integer pregnancyStatus;
    private String mensturalCycle;
    private Double height;
    private Double weight;
    private String comments;
    private String consultantIncharge;
    private String passwordHash;
    private Boolean isInitPasswordChanged;
    private Boolean tacAccept;
    private LocalDateTime tacAcceptedAt;
    private Integer isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    private String maritalStatus;
    private String salutation;
    private String accountCreatedBy;
    private Boolean agree;
    private Boolean authorize;
    private LocalDate regDate;
    private LocalTime regTime;


  /*  private Integer  auto_id;
    private Long  patientId;
    private Integer  facility_id;
    private Integer  branch_id;
    private String  user_id;
    private String  woman_name;
    private String  photo_url;
    private String  hospital_no;
    private LocalDate dob;
    private Integer  age;
    private String  occupation;
    private String  address_line1;
    private String  address_line2;
    private Integer  pincode;
    private String  city;
    private String  state;
    private String  country;
    private String  phone_primary;
    private String  phone_secondary;
    private String  whatsapp_no;
    private String  email;
    private Integer  blood_group;
    private Integer  blood_rh_factor;
    private String  husband_name;
    private String  husband_occupation;
    private Integer  husband_blood_group;
    private String  emergency_contact_name;
    private String  emergency_contact_no;
    private String  emergency_relationship;
    private String  allergies;
    private String  reg_risk_factors;
    private String  woman_allrisks;
    private String  plan_of_management;
    private Integer  pregnancy_status;
    private String  menstural_cycle;
    private String  height;
    private String  weight;
    private String  basic_comments;
    private String  consultant_incharge;
    private Integer  woman_TAC_accept;
    private LocalDateTime TAC_acceptedat;
    private Integer  woman_isactive;
    private LocalDateTime  inactivated_at;
    private String  inactivated_reason;*/
}
