package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.commons.entities.Gender;

import java.time.LocalDateTime;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class StaffDetails {
    private Long staffId;
    private String staffCode;
    private Long facilityId;
    private Long branchId;

    private RoleBase role;

    private String username;

    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Gender gender;

    private String profilePictureUrl;
    private Boolean showProfilePicture;

    private Boolean tacAccept;
    private LocalDateTime tacAcceptedAt;

    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    private LocalDateTime createdAt;
    private StaffActor creator;

    private LocalDateTime updatedAt;
    private StaffActor updater;

    private DoctorDetails doctorDetails;
}
