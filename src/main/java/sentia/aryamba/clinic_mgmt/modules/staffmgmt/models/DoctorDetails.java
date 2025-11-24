package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class DoctorDetails {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long staffId;

    private String speciality;
    private String qualification;
    private String registrationNo;
    private String registrationCertificateUrl;
    private LocalDate careerStartDate;
    private Integer yearsOfExperience;
    private String digitalSignatureUrl;
}
