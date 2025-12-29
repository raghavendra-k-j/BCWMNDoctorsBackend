package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Response DTO containing doctor profile details.
 * Used as a response for doctor profile update and get operations.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DoctorProfileDetails {
    private String qualification;
    private String speciality;
    private String registrationNo;
    private LocalDate careerStartDate;
    private String registrationCertificateUrl;
    private String digitalSignatureUrl;
}
