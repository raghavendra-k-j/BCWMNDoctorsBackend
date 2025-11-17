package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.BloodGroup;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.RhFactor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class PatientDetails {

    // Long IDs
    @JsonSerialize(using = ToStringSerializer.class)
    private Long patientId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;

    // Basic
    private String hospitalNo;
    private String name;
    private LocalDate dob;
    private Integer age;
    private String profilePictureUrl;
    private String occupation;

    // Contact Details
    private String phone;
    private String phoneSecondary;
    private String whatsappNumber;
    private String email;

    // Address Details
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String pincode;

    // Medical Details
    private BloodGroup bloodGroup;
    private RhFactor bloodRhFactor;

    private Double height;
    private Double weight;

    // Family Details
    private String husbandName;
    private String husbandOccupation;
    private BloodGroup husbandBloodGroup;
    private RhFactor husbandBloodRhFactor;

    // Emergency Contact Details
    private String emergencyContactName;
    private String emergencyContactRelationship;
    private String emergencyContactPhone;

    // Other Details
    private String allergies;
    private String riskFactors;
    private String planOfManagement;
    private String comments;

    //    13Nov2025 Arpitha
    private Integer pregnancyStatus;
    private String mensturalCycle;
    private String consultantIncharge;//13Nov2025 Arpitha


    // Terms and Conditions / Status

    private Boolean tacAccepted;
    private LocalDateTime tacAcceptedAt;

    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    // Audit
    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;
}
