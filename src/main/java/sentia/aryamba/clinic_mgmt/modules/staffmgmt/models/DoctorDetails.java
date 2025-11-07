package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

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
public class DoctorDetails {
    private String speciality;
    private String qualification;
    private String registrationNo;
    private String registrationCertificateUrl;
    private LocalDate careerStartDate;
    private LocalDate joinDate;
    private Integer yearsOfExperience;
    private String digitalSignatureUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private StaffActor creator;
    private StaffActor updater;
}
