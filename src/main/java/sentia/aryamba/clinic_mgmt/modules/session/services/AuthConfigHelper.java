package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.configmgmt.services.ConfigService;
import sentia.aryamba.clinic_mgmt.modules.messaging.core.models.Channels;
import sentia.aryamba.clinic_mgmt.modules.session.constants.AuthCommonConst;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service for managing authentication and onboarding related configurations at facility level.
 */
@Service
@RequiredArgsConstructor
public class AuthConfigHelper {

    private final ConfigService configService;

    //#region Onboarding Verification Configuration

    /**
     * Whether phone verification is enabled during onboarding.
     * Default: true
     */
    public boolean getPhoneVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_ONBOARDING_PHONE_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether phone verification is mandatory during onboarding.
     * Default: true
     */
    public boolean getPhoneVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_ONBOARDING_PHONE_VERIFICATION_REQUIRED).orElse(true);
    }

    /**
     * Whether email verification is enabled during onboarding.
     * Default: true
     */
    public boolean getEmailVerificationEnabled(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_ONBOARDING_EMAIL_VERIFICATION_ENABLED).orElse(true);
    }

    /**
     * Whether email verification is mandatory during onboarding.
     * Default: true
     */
    public boolean getEmailVerificationRequired(Long facilityId) {
        return configService.getBooleanValue(facilityId, AuthCommonConst.KEY_ONBOARDING_EMAIL_VERIFICATION_REQUIRED).orElse(true);
    }

    //#endregion

    //#region Token Configuration

    /**
     * Gets the expiry duration for onboarding tokens in minutes.
     * Default: 24 hours (1440 minutes)
     */
    public int getOnboardingTokenExpiryMinutes(Long facilityId) {
        return configService.getIntegerValue(facilityId, AuthCommonConst.KEY_ONBOARDING_TOKEN_EXPIRY_MINUTES).orElse(1440);
    }

    //#endregion

    /**
     * Gets the list of enabled notification channels for onboarding.
     * Defaults to [Channels.EMAIL] if not configured.
     */
    public List<Channels> getOnboardingDeliveryChannels(Long facilityId) {
        return getChannels(facilityId, AuthCommonConst.KEY_ONBOARDING_DELIVERY_CHANNELS);
    }

    /**
     * Gets onboarding delivery channels specifically for staff.
     * Falls back to general onboarding channels if not set.
     */
    public List<Channels> getStaffOnboardingDeliveryChannels(Long facilityId) {
        return configService.getList(facilityId, AuthCommonConst.KEY_STAFF_ONBOARDING_DELIVERY_CHANNELS)
                .map(this::mapToChannels)
                .orElseGet(() -> getOnboardingDeliveryChannels(facilityId));
    }

    /**
     * Gets onboarding delivery channels specifically for patients.
     * Falls back to general onboarding channels if not set.
     */
    public List<Channels> getPatientOnboardingDeliveryChannels(Long facilityId) {
        return configService.getList(facilityId, AuthCommonConst.KEY_PATIENT_ONBOARDING_DELIVERY_CHANNELS)
                .map(this::mapToChannels)
                .orElseGet(() -> getOnboardingDeliveryChannels(facilityId));
    }

    private List<Channels> getChannels(Long facilityId, String key) {
        return configService.getList(facilityId, key)
                .map(this::mapToChannels)
                .orElse(List.of(Channels.EMAIL));
    }

    private List<Channels> mapToChannels(List<?> list) {
        return list.stream()
                .map(Object::toString)
                .map(Channels::fromValue)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    //#region Email Template Configuration

    /**
     * Gets the custom email template name for staff onboarding.
     * Returns empty if using default template.
     */
    public String getStaffOnboardingEmailTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, AuthCommonConst.KEY_EMAIL_TEMPLATE_STAFF_ONBOARDING).orElse(null);
    }

    /**
     * Gets the custom email template name for patient onboarding.
     * Returns empty if using default template.
     */
    public String getPatientOnboardingEmailTemplate(Long facilityId) {
        return configService.getStringValue(facilityId, AuthCommonConst.KEY_EMAIL_TEMPLATE_PATIENT_ONBOARDING).orElse(null);
    }

    //#endregion
}

