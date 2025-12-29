package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.session.services.IdentityAccessConfigHelper;

import java.time.LocalDateTime;

/**
 * Responsible for
 * - Creating account setup entity for new staff members and patients.
 */
@Service
@RequiredArgsConstructor
public class AccountSetupHelper {

    private final UIDService uidService;
    private final IdentityAccessConfigHelper identityAccessConfigHelper;

    public AccountSetupEntity createAccountSetupEntity(Long createdBy, Long facilityId, Long staffId, Long patientId) {
        int expiryMinutes = identityAccessConfigHelper.getAccountSetupTokenExpiryMinutes(facilityId);
        LocalDateTime now = LocalDateTime.now();
        AccountSetupEntity accountSetupEntity = new AccountSetupEntity();
        accountSetupEntity.setFacilityId(facilityId);
        accountSetupEntity.setStaffId(staffId);
        accountSetupEntity.setPatientId(patientId);
        accountSetupEntity.setToken(uidService.generateUID());
        accountSetupEntity.setExpiresAt(now.plusMinutes(expiryMinutes));
        accountSetupEntity.setCreatedBy(createdBy);
        return accountSetupEntity;
    }
}
