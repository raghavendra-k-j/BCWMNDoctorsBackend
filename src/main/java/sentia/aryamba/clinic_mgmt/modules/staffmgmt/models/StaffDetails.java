package sentia.aryamba.clinic_mgmt.modules.staffmgmt.models;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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

    // IDS
    @JsonSerialize(using = ToStringSerializer.class)
    private Long staffId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long facilityId;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long branchId;

    // Personal Info
    private String firstName;
    private String lastName;
    private String username;
    private String email;
    private String phone;
    private Gender gender;

    // Profile Picture
    private String profilePictureUrl;
    private Boolean showProfilePicture;

    // Role
    private RoleBase role;

    // Status
    private Boolean isActive;
    private LocalDateTime inactivatedAt;
    private String inactivatedReason;

    // Audit
    private LocalDateTime createdAt;
    private StaffActor creator;
    private LocalDateTime updatedAt;
    private StaffActor updater;

    // Doctor Details
    private DoctorDetails doctorDetails;
}
