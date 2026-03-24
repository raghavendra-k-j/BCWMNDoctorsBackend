package sentia.aryamba.clinic_mgmt.modules.accountsetup.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for storing doctor profile data as JSON in AccountSetupEntity.
 * Used for parsing/storing doctor profile information during account setup.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DoctorProfileSetupData {
    private String qualification;
    private String speciality;
    private String registrationNo;
    private LocalDate careerStartDate;
    private String registrationCertificateUrl;
    private String digitalSignatureUrl;
}
