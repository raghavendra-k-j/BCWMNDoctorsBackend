package sentia.aryamba.clinic_mgmt.modules.authentication.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.AccessTokenDetails;
import sentia.aryamba.clinic_mgmt.modules.session.models.SessionUser;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

/**
 * Service for handling the "/me" endpoint.
 * <p>
 * Retrieves the current session user details based on JWT token.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class MeService {

    private final LoginHelper loginHelper;
    private final LoginDtoBuilder dtoBuilder;

    // ========================================
    // Public API
    // ========================================

    /**
     * Gets the current session user details.
     *
     * @param details  access token details from JWT
     * @param userType type of user (STAFF or PATIENT)
     * @return SessionUser containing user details
     */
    @Transactional(readOnly = true)
    public SessionUser getCurrentUser(@NotNull AccessTokenDetails details, @NotNull UserType userType) {
        LoginSessionEntity session = loginHelper.getActiveSession(details, userType);
        SessionUser sessionUser = dtoBuilder.buildSessionUser(details);

        log.info("Retrieved current user: type={}, userId={}, sessionId={}",
                userType, details.getUserId(), session.getSessionId());

        return sessionUser;
    }
}
