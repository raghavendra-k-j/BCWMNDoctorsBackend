package sentia.aryamba.clinic_mgmt.modules.facilityStaff.dto.responses;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.facilityStaff.entity.FacilityStaff;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityStaffResponseDTO {

  private String userId;

  private Integer facilityId;

  private int branchId;

  private String firstName;

  private String lastName;

  private String userName;

  private String email;

  private String phone;

  private String gender;

  private String displayProfilePic;

  private String profilePicUrl;

  private Integer userTACAccept;

  private Integer userRole;

  private boolean active; // from DeactivatableTable or BaseUser

  private DoctorDetailsResponseDTO doctorDetails;

  public FacilityStaffResponseDTO(FacilityStaff entity) {
    this.userId = entity.getUserId();
    this.facilityId = entity.getFacilityId().getFacilityId();
    this.branchId = entity.getBranchId();
    this.firstName = entity.getFirstName();
    this.lastName = entity.getLastName();
    this.userName = entity.getUserName();
    this.email = entity.getEmail();
    this.phone = entity.getPhone();
    this.gender = entity.getGender().label;
    this.displayProfilePic = entity.getDisplayProfilePic();
    this.profilePicUrl = entity.getProfilePicUrl();
    this.userTACAccept = entity.getUserTACAccept();
    this.userRole = entity.getUserRole();
    this.active = entity.isActive(); // assuming DeactivatableTable has isActive()
  }
}
