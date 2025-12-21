package sentia.aryamba.clinic_mgmt.modules.verification.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Response containing the onboarding verification status for a user.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OnboardingStatusRes {

    // Email verification
    private boolean emailVerificationEnabled;
    private boolean emailVerificationRequired;
    private boolean emailVerified;
    private LocalDateTime emailVerifiedAt;

    // Phone verification
    private boolean phoneVerificationEnabled;
    private boolean phoneVerificationRequired;
    private boolean phoneVerified;
    private LocalDateTime phoneVerifiedAt;

    // Profile picture
    private boolean profilePictureEnabled;
    private boolean profilePictureRequired;
    private boolean profilePictureSet;

    // Doctor profile (null if not doctor)
    private Boolean doctorProfileEnabled;
    private Boolean doctorProfileRequired;
    private Boolean doctorProfileComplete;
}
