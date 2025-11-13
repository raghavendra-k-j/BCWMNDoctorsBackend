package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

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

    private Long patientId;
    private Long facilityId;
    private Long branchId;

    private String hospitalNo;
    private String name;
    private LocalDate dob;
    private Integer age;
    private String profilePictureUrl;
    private String occupation;

    private String phone;
    private String phoneSecondary;
    private String whatsappNumber;
    private String email;

    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String country;
    private String pincode;

    private BloodGroup bloodGroup;
    private RhFactor bloodRhFactor;

    private Double height;
    private Double weight;

    private String husbandName;
    private String husbandOccupation;
    private BloodGroup husbandBloodGroup;
    private RhFactor husbandBloodRhFactor;

    private String emergencyContactName;
    private String emergencyContactRelationship;
    private String emergencyContactPhone;

    private String allergies;
    private String riskFactors;
    private String planOfManagement;
    private String comments;

//    13Nov2025 Arpitha
    private Integer pregnancyStatus;
    private String mensturalCycle;
    private String consultantIncharge;//13Nov2025 Arpitha



    private Boolean tacAccepted;
    private LocalDateTime tacAcceptedAt;

    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;
}
