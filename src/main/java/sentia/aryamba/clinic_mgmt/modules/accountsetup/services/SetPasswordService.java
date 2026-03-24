package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.AccountSetupStepNotMatchException;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupState;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.AccountSetupStep;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.SetPasswordRequest;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.repos.AccountSetupRepo;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;

import java.time.LocalDateTime;

/**
 * Service for handling password setup during account setup flow.
 * Stores hashed password temporarily until account setup is fully completed.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Validated
public class SetPasswordService {

    private final AccountSetupRepo accountSetupRepo;
    private final AccountSetupStateService accountSetupStateService;
    private final PasswordService passwordService;
    private final AccountSetupCompletionHelper accountSetupCompletionHelper;

    /**
     * Sets up password for account setup.
     * Validates current step is PASSWORD_SETUP.
     * Stores hashed password temporarily in AccountSetupEntity.
     * Triggers automatic account setup completion for non-doctor users.
     * For doctors, moves to DOCTOR_PROFILE_SETUP step.
     *
     * @param accountSetupId The account setup ID
     * @param request        Password data
     * @return Updated account setup state (COMPLETED for non-doctors, DOCTOR_PROFILE_SETUP for doctors)
     * @throws AccountSetupStepNotMatchException if not on PASSWORD_SETUP step
     */
    @Transactional
    public AccountSetupState setPassword(
            @NotBlank String accountSetupId,
            @NotNull @Valid SetPasswordRequest request
    ) {
        // Validate account setup entity is active and not expired
        AccountSetupEntity entity = accountSetupStateService.requireActiveAccountSetupEntity(accountSetupId);

        // Get current state and verify step is PASSWORD_SETUP
        AccountSetupState currentState = accountSetupStateService.getCurrentState(accountSetupId);
        if (!AccountSetupStep.PASSWORD_SETUP.equals(currentState.getCurrentStep())) {
            throw new AccountSetupStepNotMatchException(
                    currentState.getCurrentStep(),
                    AccountSetupStep.PASSWORD_SETUP
            );
        }

        // Validate and store password hash
        String hashedPassword = passwordService.encode(request.getPassword());
        entity.setTempPasswordHash(hashedPassword);

        // Mark password setup as completed
        entity.setPasswordSetupCompletedAt(LocalDateTime.now());
        accountSetupRepo.save(entity);

        log.debug("Password setup completed for accountSetupId: {}", accountSetupId);

        // Get new state to determine next step
        AccountSetupState newState = accountSetupStateService.getCurrentState(accountSetupId);

        // If account setup is completed (non-doctor users), trigger automatic completion
        if (AccountSetupStep.COMPLETED.equals(newState.getCurrentStep())) {
            accountSetupCompletionHelper.completeAccountSetup(accountSetupId);
            log.debug("Account setup auto-completed for non-doctor user, accountSetupId: {}", accountSetupId);
        }

        // Return new state
        return newState;
    }
}