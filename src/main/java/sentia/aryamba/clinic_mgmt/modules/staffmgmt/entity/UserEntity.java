package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import java.time.LocalDateTime;

public interface UserEntity {
    void setEmail(String email);
    String getEmail();
    Boolean getIsEmailVerified();
    void setIsEmailVerified(Boolean isEmailVerified);
    void setEmailVerifiedAt(LocalDateTime emailVerifiedAt);

    Boolean getIsActive();

    Boolean getAccountSetupCompleted();

    Boolean getOnboardingCompleted();

    void setAccountSetupCompleted(Boolean accountSetupCompleted);

    void setOnboardingCompleted(Boolean onboardingCompleted);

    String getPasswordHash();

    void setPasswordHash(String passwordHash);

    Boolean getInitPasswordChanged();

    void setInitPasswordChanged(Boolean initPasswordChanged);
}
