package sentia.aryamba.clinic_mgmt.modules.session.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;

import java.time.LocalDateTime;

/**
 * Responsible for
 * - Creating account setup tokens for new staff members and patients.
 */
@Service
@RequiredArgsConstructor
public class AccountSetupHelper {

    private final UIDService uidService;
    private final AuthConfigHelper authConfigHelper;

    public AccountSetupEntity createToken(Long staffId, Long patientId, Long facilityId) {
        int expiryMinutes = authConfigHelper.getOnboardingTokenExpiryMinutes(facilityId);
        AccountSetupEntity accountSetupEntity = new AccountSetupEntity();
        accountSetupEntity.setFacilityId(facilityId);
        accountSetupEntity.setStaffId(staffId);
        accountSetupEntity.setPatientId(patientId);
        accountSetupEntity.setToken(uidService.generateUID());
        accountSetupEntity.setEmailToken(uidService.generateUID());
        accountSetupEntity.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));
        accountSetupEntity.setCreatedAt(LocalDateTime.now());
        accountSetupEntity.setIsUsed(false);
        return accountSetupEntity;
    }
}
