package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.BloodGroup;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.MenstrualCycle;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.PregnancyStatus;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PatientDetails {

    // Ids
    @JsonSerialize(using = ToStringSerializer.class)
    private String patientId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;
    private String  branchName;

    private String regMode;


    // Basic Info
    private String hospitalNo;
    private String salutation;
    private String name;
    private LocalDate dob;
    private Integer ageInYears;
    private Integer ageInMonths;


    // Contact Details
    private String phone;
    private String phoneSecondary;
    private String whatsappNo;
    private String email;

    // Additional Fields
    private String profilePictureUrl;
    private String occupation;

    // Address Details
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String pincode;

    // Husband Details
    private String husbandName;
    private String husbandOccupation;
    private BloodGroup husbandBloodGroup;
    private RhFactor husbandBloodRhFactor;

    // Medical Details
    private BloodGroup bloodGroup;
    private RhFactor bloodRhFactor;
    private MenstrualCycle menstrualCycle;
    private String maritalStatus;
    private Boolean hasRisks;
    private String riskFactors;
    private String planOfManagement;
    private String basicComments;
    private PregnancyStatus pregnancyStatus;
    private String consultantIncharge;

    // Emergency Contact
    private String emergencyContactName;
    private String emergencyContactRelationship;
    private String emergencyContactPhone;

    // Status
    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    private String accountCreatedBy;
    private Boolean authorize;
    private Boolean agree;
    private LocalDate regDate;
    private LocalTime regTime;
    private Boolean opPlusPlus;


    // Audit Info
    private LocalDateTime createdAt;
    private StaffActor creator;
    private LocalDateTime updatedAt;
    private StaffActor updater;
}
