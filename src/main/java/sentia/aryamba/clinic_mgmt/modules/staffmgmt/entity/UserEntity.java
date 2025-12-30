package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

public interface UserEntity {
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
