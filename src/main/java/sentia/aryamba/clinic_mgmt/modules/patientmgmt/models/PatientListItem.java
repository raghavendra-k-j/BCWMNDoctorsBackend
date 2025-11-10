package sentia.aryamba.clinic_mgmt.modules.patientmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PatientListItem {
    private Long id;
    private Long facilityId;
    private Long branchId;
    private String name;
    private String photoUrl;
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
    private String whatsappNo;
    private String email;
    private Boolean tacAccept;
    private LocalDateTime tacAcceptedAt;
    private Boolean isActive;
    private LocalDateTime createdAt;
}