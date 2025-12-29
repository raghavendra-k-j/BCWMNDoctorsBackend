package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import java.time.LocalDateTime;

public interface UserEntity {
    Boolean getIsActive();

    void setAccountSetupCompleted(Boolean accountSetupCompleted);

    void setOnboardingCompleted(Boolean onboardingCompleted);

    String getPasswordHash();

    void setPasswordHash(String passwordHash);

    Boolean getInitPasswordChanged();

    void setInitPasswordChanged(Boolean initPasswordChanged);

    void setTacAccepted(Boolean tacAccepted);

    void setTacAcceptedAt(LocalDateTime tacAcceptedAt);
}
