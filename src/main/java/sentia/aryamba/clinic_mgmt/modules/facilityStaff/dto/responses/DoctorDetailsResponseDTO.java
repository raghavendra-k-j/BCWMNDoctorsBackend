package sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.responses;

import lombok.Data;

@Data
public class DoctorDetailsResponseDTO {
  private String doctorId;
  private String speciality;
  private String qualification;
  private String registrationNo;
  private String medicalCertificate;
  private String doctorCareerStartDate;
  private String facilityJoinedDate;
  private Integer yearsOfExp;
}
