package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;


/**
 * Represents the session user details for a Patient.
 * Returned to the client upon successful login.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PatientSessionUser implements SessionUser {

    private String patientId;
    private UserType userType = UserType.PATIENT;
    private String salutation;
    private String name;
    private String email;
    private String phone;
    private String profilePictureUrl;

    private ConsentAcceptance consentAcceptance;
    private PasswordChangeRequirement passwordChangeRequirement;

    private Boolean isPhoneVerified;
    private Boolean isEmailVerified;
    private Boolean accountSetupCompleted;
    private Boolean onboardingCompleted;
}
