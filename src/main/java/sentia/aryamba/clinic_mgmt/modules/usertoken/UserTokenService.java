package sentia.aryamba.clinic_mgmt.modules.usertoken;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.commons.services.UIDService;
import sentia.aryamba.clinic_mgmt.modules.session.services.IDAConfigHelper;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Service for managing initial login tokens for Staff and Patients.
 */
@Service
@RequiredArgsConstructor
@Validated
public class UserTokenService {

    private final UserTokenRepo userTokenRepo;
    private final UIDService uidService;
    private final IDAConfigHelper idaConfigHelper;

    /**
     * Creates a new login token for a user.
     *
     * @param userType             The type of user (STAFF or PATIENT)
     * @param facilityId           The facility ID
     * @param staffId              Staff ID (required if userType is STAFF, null otherwise)
     * @param patientId            Patient ID (required if userType is PATIENT, null otherwise)
     * @param expiryMinutes       Token expiry time in minutes
     * @param shouldExpireAfterUse Whether the token should be deactivated after first use
     * @return The created UserTokenEntity
     */
    public UserTokenEntity createToken(@NotNull UserType userType, @NotNull Long facilityId, Long staffId, String patientId, int expiryMinutes, boolean shouldExpireAfterUse) {
        // Validate that exactly one ID is provided based on userType
        Assert.isTrue((userType == UserType.STAFF && staffId != null && patientId == null) || (userType == UserType.PATIENT && patientId != null && staffId == null), "For STAFF userType, only staffId must be provided; for PATIENT userType, only patientId must be provided.");


        UserTokenEntity token = new UserTokenEntity();
        token.setUserType(userType);
        token.setFacilityId(facilityId);
        token.setStaffId(staffId);
        token.setPatientId(patientId);
        token.setToken(uidService.generateUID());
        token.setExpiresAt(LocalDateTime.now().plusMinutes(expiryMinutes));
        token.setShouldExpireAfterUse(shouldExpireAfterUse);

        return userTokenRepo.save(token);
    }

    /**
     * Validates and returns the token if valid, otherwise returns empty.
     *
     * @param facilityId  The facility ID
     * @param tokenString The token string to validate
     * @return Optional containing the valid token entity, or empty if invalid/expired
     */
    public Optional<UserTokenEntity> validateToken(Long facilityId, String tokenString) {
        return userTokenRepo.findByFacilityIdAndTokenAndIsActiveTrue(facilityId, tokenString).filter(UserTokenEntity::isValid);
    }

    /**
     * Deactivates a token if it's configured to expire after use.
     *
     * @param token The token entity to check and deactivate
     */
    @Transactional
    public void deactivateTokenIfNeeded(UserTokenEntity token) {
        if (Boolean.TRUE.equals(token.getShouldExpireAfterUse())) {
            token.setIsActive(false);
            userTokenRepo.save(token);
        }
    }

    /**
     * Forcefully deactivates a token regardless of shouldExpireAfterUse setting.
     *
     * @param token The token entity to deactivate
     */
    @Transactional
    public void deactivateToken(UserTokenEntity token) {
        token.setIsActive(false);
        userTokenRepo.save(token);
    }

    /**
     * Find the latest active token for a patient.
     *
     * @param patientId The patient ID
     * @return Optional containing the active token entity, or empty if none found
     */
    public Optional<UserTokenEntity> findActiveTokenForPatient(String patientId) {
        return userTokenRepo.findFirstByPatientIdAndIsActiveTrueOrderByCreatedAtDesc(patientId)
            .filter(UserTokenEntity::isValid);
    }

    /**
     * Deactivates all active tokens for a user.
     *
     * @param userType The type of user
     * @param userId   The user ID (staffId or patientId based on userType)
     */
  /*  @Transactional - not used
    public void deactivateAllTokensForUser(UserType userType, Long userId) {
        if (userType == UserType.STAFF) {
            userTokenRepo.deactivateAllTokensForStaff(userId);
        } else if (userType == UserType.PATIENT) {
            userTokenRepo.deactivateAllTokensForPatient(userId);
        }
    }*/
}
