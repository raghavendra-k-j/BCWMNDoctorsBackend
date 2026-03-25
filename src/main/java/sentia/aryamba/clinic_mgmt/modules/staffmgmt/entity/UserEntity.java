package sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity;

import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;
import java.util.Map;

public interface UserEntity {

    UserType getUserType();
    Long getFacilityId();
    void setEmail(String email);
    String getEmail();
    String getPhone();
    Boolean getIsEmailVerified();
    void setIsEmailVerified(Boolean isEmailVerified);
    void setEmailVerifiedAt(LocalDateTime emailVerifiedAt);

    // Consent
    Boolean getConsentAccepted();
    void setConsentAccepted(Boolean consentAccepted);
    Integer getConsentAcceptedVersion();
    void setConsentAcceptedVersion(Integer consentAcceptedVersion);
    LocalDateTime getConsentAcceptedAt();
    void setConsentAcceptedAt(LocalDateTime consentAcceptedAt);
    Map<String, Object> getConsentAcceptedMetaData();
    void setConsentAcceptedMetaData(Map<String, Object> consentAcceptedMetaData);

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

    String getUserId();
}