package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Represents the session user details for a Staff member.
 * Returned to the client upon successful login.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StaffSessionUser {
    private Long id;
    private UserType userType = UserType.STAFF;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String profilePictureUrl;
    private StaffSessionRole sessionRole;
    private Boolean isPhoneVerified;
    private Boolean isEmailVerified;
}
