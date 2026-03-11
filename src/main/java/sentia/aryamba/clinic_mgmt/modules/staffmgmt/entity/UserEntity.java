package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import java.time.LocalDateTime;

public interface UserEntity {
    // Email
    void setEmail(String email);
    String getEmail();
    Boolean getIsEmailVerified();
    void setIsEmailVerified(Boolean isEmailVerified);
    void setEmailVerifiedAt(LocalDateTime emailVerifiedAt);

    // Status
    Boolean getIsActive();

    // Setup and Onboarding
    Boolean getAccountSetupCompleted();
    Boolean getOnboardingCompleted();
    void setAccountSetupCompleted(Boolean accountSetupCompleted);
    void setOnboardingCompleted(Boolean onboardingCompleted);

    // Password
    String getPasswordHash();
    void setPasswordHash(String passwordHash);
    Boolean getInitPasswordChanged();
    void setInitPasswordChanged(Boolean initPasswordChanged);

    // Audit
    void setUpdatedBy(String updatedBy);
    void setUpdatedAt(LocalDateTime updatedAt);
    String getFullName();
}