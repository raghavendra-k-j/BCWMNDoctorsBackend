package sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DoctorDetailsRequestDTO {

  @Schema(example = "Cardiologist")
  @NotNull(message = "Speciality is Mandatory")
  private String speciality;

  @Schema(example = "MBBS,MD")
  private String qualification;

  @NotNull(message = "Registration No is Mandatory")
  @Schema(example = "DOC00012501")
  @JsonProperty("doctor_registration_no")
  private String registrationNo;

  @Schema(example = "Link to the File")
  private String medicalCertificate;

  @Schema(example = "2000-01-01")
  private String doctorCareerStartDate;

  @Schema(example = "2005-04-05")
  private String facilityJoinedDate;

  @Schema(example = "25")
  private Integer yearsOfExp;
}
