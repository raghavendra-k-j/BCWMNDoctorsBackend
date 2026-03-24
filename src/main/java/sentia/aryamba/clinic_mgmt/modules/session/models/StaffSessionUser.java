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
public class StaffSessionUser implements SessionUser {

    private Long staffId;
    private UserType userType = UserType.STAFF;
    private String salutation;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String profilePictureUrl;

    private ConsentAcceptance consentAcceptance;
    private PasswordChangeRequirement passwordChangeRequirement;
    private Boolean doctorProfileCompleted;

    private Boolean isPhoneVerified;
    private Boolean isEmailVerified;
    private Boolean accountSetupCompleted;
    private Boolean onboardingCompleted;
    private StaffSessionRole sessionRole;
}