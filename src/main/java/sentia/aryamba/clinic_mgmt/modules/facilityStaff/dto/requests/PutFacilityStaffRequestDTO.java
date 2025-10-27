package sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.annotation.Nullable;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import sentia.aryamba.clinic_mgmt.common.db.Gender;

@Data
@Getter
public class PutFacilityStaffRequestDTO {
  @NotNull(message = "UserId is mandatory")
  private String userId;

  private String firstName;

  private String lastName;

  private String userName;

  private String phone;

  private String gender;
  private String profilePicUrl;
  private String displayProfilePic;

  @Nullable
  @JsonProperty("doctorDetails")
  private DoctorDetailsRequestDTO doctorDetails;

  public Gender getGender() {
    if (gender == null) return null;
    if (gender.equals("Male")) {
      return Gender.Male;
    } else if (gender.equals("Female")) {
      return Gender.Female;
    } else {
      return Gender.Other;
    }
  }
}
