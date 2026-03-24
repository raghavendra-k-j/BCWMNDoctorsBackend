package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.AuthPreflightRes;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.Optional;

/**
 * Service for auth preflight operations.
 * Checks if an account exists and returns account status information.
 */
@Service
@Slf4j
@Validated
@RequiredArgsConstructor
public class AuthPreflightService {

    private final AuthHelperService authHelperService;

    /**
     * Performs auth preflight check.
     * Returns account setup status and active status if account exists.
     * Returns null if account does not exist.
     *
     * @param facilityId the facility ID
     * @param userType   the user type (STAFF or PATIENT)
     * @param identifier the identifier (email or phone)
     * @return AuthPreflightRes with account details, or null if account doesn't exist
     */
    @Transactional(readOnly = true)
    public AuthPreflightRes preflight(
            @NotNull Long facilityId,
            @NotNull UserType userType,
            @NotNull String identifier
    ) {
        Optional<UserEntity> userOpt = authHelperService.findUserByIdentifier(facilityId, userType, identifier);

        return userOpt.map(user -> AuthPreflightRes.builder()
                .accountSetupCompleted(Boolean.TRUE.equals(user.getAccountSetupCompleted()))
                .isActive(Boolean.TRUE.equals(user.getIsActive()))
                .build()
        ).orElse(null);
    }
}
