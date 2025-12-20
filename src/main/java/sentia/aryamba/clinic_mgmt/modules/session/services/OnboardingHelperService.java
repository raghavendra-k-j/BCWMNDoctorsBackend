package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import java.time.LocalDateTime;

/**
 * Responsible for
 * - Creating onboarding tokens for new staff members and patients.
 */
@Service
@RequiredArgsConstructor
public class OnboardingHelperService {

    private final UIDService uidService;
    private final AuthConfigHelper authConfigHelper;

    public AccountSetupEntity createToken(Long staffId, Long patientId, Long facilityId) {
        int expiryMinutes = authConfigHelper.getOnboardingTokenExpiryMinutes(facilityId);
        AccountSetupEntity onboardingToken = new AccountSetupEntity();
        onboardingToken.setStaffId(staffId);
        onboardingToken.setPatientId(patientId);
        onboardingToken.setToken(uidService.generateUID());
        onboardingToken.setEmailToken(uidService.generateUID());
        onboardingToken.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));
        onboardingToken.setCreatedAt(LocalDateTime.now());
        onboardingToken.setIsUsed(false);
        return onboardingToken;
    }
}
