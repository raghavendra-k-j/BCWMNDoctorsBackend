package sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import sentia.aryamba.clinic_mgmt.common.db.Gender;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity.FacilityStaff;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityStaffRequestDTO {

  @Schema(description = "ID of the branch", example = "101")
  @NotNull(message = "Branch Id cannot be null")
  private Integer branchId;

  @Schema(description = "ID of the Facility", example = "1")
  @NotNull(message = "Facility Id cannot be null")
  private Integer facilityId;

  @Schema(example = "John")
  @NotNull(message = "First Name is mandatory")
  private String firstName;

  @Schema(example = "Cena")
  private String lastName;

  @Schema(example = "JohnCena")
  @NotNull
  private String userName;

  @NotNull
  @Schema(example = "johnCena@gmail.com")
  @Email(message = "Invalid Mail format")
  private String email;

  @Schema(example = "Password@12345")
  @NotNull
  @Setter
  private String password;

  @Schema(example = "9999988888")
  private String phone;

  @Schema(example = "Male")
  @NotNull
  private String gender;

  @Schema(example = "https://image/johncena.jpg")
  private String profilePicUrl;

  @Schema(example = "https://image/johncena/thumbnail.jpg")
  private String displayProfilePic;

  @Schema(example = "2")
  @NotNull
  private Integer userRole;

  @Schema(example = "1")
  @NotNull
  private Integer userTACAccept;

  @Schema(example = "Admin")
  private String createdBy;

  @Schema(example = "Admin")
  private String updatedBy;

  @Nullable private DoctorDetailsRequestDTO doctorDetails;

  public String getCreatedBy() {
    return createdBy != null ? createdBy : "";
  }

  public Gender getGender() {
    if (gender.equals("Male")) {
      return Gender.Male;
    } else if (gender.equals("Female")) {
      return Gender.Female;
    } else {
      return Gender.Other;
    }
  }

  public String getUpdatedBy() {
    return createdBy != null ? createdBy : "";
  }

  public FacilityStaff toFacilityStaffEntity(FacilityStaffRequestDTO dto) {
    FacilityStaff staff = new FacilityStaff();
    staff.setBranchId(dto.getBranchId());
    staff.setFirstName(dto.getFirstName());
    staff.setLastName(dto.getLastName());
    staff.setUserName(dto.getUserName());
    staff.setEmail(dto.getEmail());
    staff.setPhone(dto.getPhone());
    staff.setGender(dto.getGender());
    staff.setPassword(dto.getPassword());
    staff.setDisplayProfilePic(dto.getDisplayProfilePic());
    staff.setProfilePicUrl(dto.getProfilePicUrl());
    staff.setUserTACAccept(dto.getUserTACAccept());
    staff.setUserRole(dto.getUserRole());
    staff.setCreatedBy(dto.getCreatedBy());
    staff.setUpdatedBy(dto.getUpdatedBy());

    // Deactivatable fields
    staff.setActive(false);
    return staff;
  }
}
