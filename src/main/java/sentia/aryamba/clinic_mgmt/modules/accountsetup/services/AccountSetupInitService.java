package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.utils.StringTrimmer;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupAlreadyCompletedException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupInitReq;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupRateLimitAction;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupUserFetchResDto;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.VerificationMode;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRepo;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;

/**
 * Service for handling account setup initiation.
 * Creates AccountSetupEntity from identifier (email or phone) and userType.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupInitService {

    private final AccountSetupRepo accountSetupRepo;
    private final AccountSetupStateService accountSetupStateService;
    private final AccountSetupConfigHelper accountSetupConfigHelper;
    private final UIDService uidService;
    private final AccountSetupHelper accountSetupHelper;
    private final AccountSetupRateLimitService accountSetupRateLimitService;

    /**
     * Initiates account setup for a user.
     * Validates identifier format, fetches user, checks status, and creates AccountSetupEntity.
     *
     * @throws AccountSetupAlreadyCompletedException if account setup is already completed for the user.
     */
    @Transactional
    public AccountSetupState initAccountSetup(
            @NotNull @Valid AccountSetupInitReq req,
            @NotNull @Valid RequestMetadata requestMetadata
    ) {
        // Trim all strings
        StringTrimmer.trimAllStringsToNull(req);

        accountSetupRateLimitService.checkAndConsume(
                req.getFacilityId(),
                AccountSetupRateLimitAction.INIT,
                requestMetadata
        );

        // Fetch active user by identifier and userType, ensuring the user exists and is active
        AccountSetupUserFetchResDto userFetchResDto = accountSetupHelper.fetchActiveUserByIdentifier(
                req.getFacilityId(),
                req.getUserType(),
                req.getIdentifier()
        );
        UserEntity userEntity = userFetchResDto.userEntity();
        IdentifierType identifierType = userFetchResDto.identifierType();

        if (accountSetupHelper.isAccountSetupCompletedForUser(userEntity)) {
            throw new AccountSetupAlreadyCompletedException(req.getUserType());
        }

        // Determine the primary verification mode based on the identifier type
        VerificationMode primaryVerificationMode = VerificationMode.fromIdentifierType(identifierType);

        // Create AccountSetupEntity
        AccountSetupEntity accountSetupEntity = createAccountSetupEntity(
                req.getUserType(),
                userEntity,
                primaryVerificationMode,
                requestMetadata
        );

        // Return current state
        return accountSetupStateService.getCurrentState(accountSetupEntity.getAccountSetupId());
    }

    /**
     * Creates AccountSetupEntity from user entity.
     */
    private AccountSetupEntity createAccountSetupEntity(
            UserType userType,
            UserEntity userEntity,
            VerificationMode primaryVerificationMode,
            RequestMetadata requestMetadata
    ) {
        String email = userEntity.getEmail();
        String phone = userEntity.getPhone();

        int sessionExpiryMinutes = accountSetupConfigHelper.getAccountSetupSessionExpiryMinutes(userEntity.getFacilityId());

        // Build AccountSetupEntity
        AccountSetupEntity entity = new AccountSetupEntity();
        entity.setAccountSetupId(uidService.generateUID());
        entity.setFacilityId(userEntity.getFacilityId());
        entity.setUserType(userType);
        entity.setUserId(userEntity.getUserId());
        entity.setEmail(email);
        entity.setPhone(phone);
        entity.setPrimaryVerificationMode(primaryVerificationMode);
        entity.setExpiresAt(LocalDateTime.now().plusMinutes(sessionExpiryMinutes));
        entity.setIpAddress(requestMetadata.getIpAddress());
        entity.setUserAgent(requestMetadata.getUserAgent());
        entity.setIsActive(true);

        // Save
        accountSetupRepo.save(entity);

        return entity;
    }
}
