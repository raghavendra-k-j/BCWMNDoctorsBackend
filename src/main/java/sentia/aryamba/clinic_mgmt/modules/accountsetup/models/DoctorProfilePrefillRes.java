package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Response DTO for pre-filling doctor profile data during account setup.
 * Contains existing data from DoctorEntity to pre-populate the form.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.ALWAYS)
public class DoctorProfilePrefillRes {
    private String qualification;
    private String speciality;
    private String registrationNo;
    private LocalDate careerStartDate;
    private Integer yearsOfExperience;
    private String registrationCertificateUrl;
    private String digitalSignatureUrl;
}
