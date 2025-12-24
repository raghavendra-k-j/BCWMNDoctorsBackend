package sentia.aryamba.clinic_mgmt.modules.session.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.config.PatientConfig;
import sentia.aryamba.clinic_mgmt.config.StaffConfig;
import sentia.aryamba.clinic_mgmt.core.exception.DataInConsistentException;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.core.utils.ResEither;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MAccountSetup;
import sentia.aryamba.clinic_mgmt.modules.security.services.PasswordService;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.session.entities.AccountSetupEntity;
import sentia.aryamba.clinic_mgmt.modules.session.entities.LoginSessionEntity;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.repos.AccountSetupRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.UserEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Validated
public class AccountSetupService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final AccountSetupRepo accountSetupRepo;
    private final AppMessageSource ms;
    private final PasswordService passwordService;
    private final AuthTokenService authTokenService;
    private final SessionUserService sessionUserService;
    private final AuthHelper authHelper;
    private final StaffConfig staffConfig;
    private final PatientConfig patientConfig;

    /**
     * Fetches account setup data based on the provided setup token.
     * <p>
     * Validates the token, retrieves the associated user (staff or patient),
     * checks if setup is completed, and returns masked identifier information
     * along with setup status and token expiration details.
     * </p>
     *
     * @param setupToken Account setup token containing facility ID and token string
     * @return AccountSetupData
     * @throws HttpException if token not found, account not found, or account is inactive
     */
    public AccountSetupData getAccountSetupData(@NotNull @Valid AccountSetupToken setupToken) {
        // Fetch and validate account setup entity
        AccountSetupEntity accountSetupEntity = accountSetupRepo.findByFacilityIdAndToken(setupToken.getFacilityId(), setupToken.getToken()).orElseThrow(() -> {
            HttpError error = HttpError.notFound(ms.get(MAccountSetup.account_setup_token_not_found_detail));
            return HttpException.fromError(ms.get(MAccountSetup.account_setup_token_not_found_title), error);
        });

        // Determine user type and fetch active user entity
        UserType userType = determineUserType(accountSetupEntity);
        UserEntity userEntity = findActiveUserOrThrow(setupToken.getFacilityId(), userType, accountSetupEntity.getStaffId(), accountSetupEntity.getPatientId());

        // Cast to specific entity type
        StaffEntity staffEntity = userType == UserType.STAFF ? (StaffEntity) userEntity : null;
        PatientEntity patientEntity = userType == UserType.PATIENT ? (PatientEntity) userEntity : null;

        // Build response with common data
        AccountSetupData setupData = new AccountSetupData();
        setupData.setUserType(userType);
        updateMaskedContactData(setupData, userType, staffEntity, patientEntity);

        // Check if setup is completed
        boolean setupDone = isAccountSetupCompleted(userType, staffEntity, patientEntity);
        setupData.setSetupCompleted(setupDone);

        if (setupDone) {
            return setupData;
        }

        // Set token expiration status
        setupData.setIsTokenExpired(isTokenUsedOrExpired(accountSetupEntity));
        return setupData;
    }

    /**
     * Completes account setup by setting the initial password and creating a login session.
     * <p>
     * Validates the setup token, sets the user's initial password, marks setup as complete,
     * creates an authenticated session, and returns login credentials with auth token.
     * The token is marked as used after successful completion.
     * </p>
     *
     * @param metadata Request metadata for logging and tracing
     * @param req      Account setup request containing token and new password
     * @return AccountSetupRes containing user type and login response (staff or patient)
     * @throws HttpException if token is invalid, expired, or already used
     */
    @Transactional
    public AccountSetupRes completeAccountSetup(@NotNull @Valid RequestMetadata metadata, @NotNull @Valid AccountSetupReq req) {
        // Validate token and get entity
        AccountSetupToken accountSetupToken = req.getAccountSetupToken();
        var accountSetupEntityResEither = validateAndGetAccountSetupEntity(accountSetupToken);
        if (accountSetupEntityResEither.isError()) {
            HttpError error = accountSetupEntityResEither.getError();
            throw HttpException.fromError(ms.get(MAccountSetup.account_setup_token_not_found_title), error);
        }
        AccountSetupEntity accountSetupEntity = accountSetupEntityResEither.getValue();

        // Determine user type
        UserType userType = determineUserType(accountSetupEntity);

        // Fetch active user entity
        UserEntity userEntity = findActiveUserOrThrow(accountSetupToken.getFacilityId(), userType, accountSetupEntity.getStaffId(), accountSetupEntity.getPatientId());
        StaffEntity staffEntity = userType == UserType.STAFF ? (StaffEntity) userEntity : null;
        PatientEntity patientEntity = userType == UserType.PATIENT ? (PatientEntity) userEntity : null;

        // Hash password
        String hashedPassword = passwordService.encode(req.getPassword());

        // Update user entity with new password and mark initial password as changed, accept T&Cs
        userEntity.setPasswordHash(hashedPassword);
        userEntity.setIsInitPasswordChanged(true);
        userEntity.setTacAccepted(true);
        userEntity.setTacAcceptedAt(LocalDateTime.now());

        // Save updated user entity
        if (userType == UserType.STAFF) {
            staffRepo.save(staffEntity);
        } else {
            patientRepo.save(Objects.requireNonNull(patientEntity));
        }

        // Initialize response
        AccountSetupRes response = new AccountSetupRes();
        response.setUserType(userType);

        // Set password and create session based on user type
        if (userType == UserType.STAFF) {
            response.setStaffLoginRes(createStaffLoginResponse(metadata, accountSetupEntity, staffEntity, req.getPassword()));
        } else {
            response.setPatientLoginRes(createPatientLoginResponse(metadata, accountSetupEntity, patientEntity, req.getPassword()));
        }

        // Mark token as used
        accountSetupEntity.setIsUsed(true);
        accountSetupRepo.save(accountSetupEntity);

        return response;
    }

    // Determines whether user is STAFF or PATIENT based on entity IDs
    private UserType determineUserType(AccountSetupEntity accountSetupEntity) {
        if (accountSetupEntity.getStaffId() != null) {
            return UserType.STAFF;
        } else if (accountSetupEntity.getPatientId() != null) {
            return UserType.PATIENT;
        }
        throw new DataInConsistentException("AccountSetupEntity(id=" + accountSetupEntity.getAccountSetupId() + ") has neither staffId nor patientId set.");
    }

    // Populates setup data with masked contact information (phone, email, whatsapp)
    private void updateMaskedContactData(AccountSetupData setupData, UserType userType, StaffEntity staffEntity, PatientEntity patientEntity) {
        if (userType == UserType.STAFF) {
            if (staffEntity.getPhone() != null) {
                setupData.setMaskedPhone(IdentifierUtil.maskPhone(staffEntity.getPhone()));
            }
            if (staffEntity.getEmail() != null) {
                setupData.setMaskedEmail(IdentifierUtil.maskEmail(staffEntity.getEmail()));
            }
            setupData.setName(staffEntity.getFullName());
            setupData.setStaffId(staffEntity.getStaffId());
        } else { // UserType.PATIENT
            if (patientEntity.getPhone() != null) {
                setupData.setMaskedPhone(IdentifierUtil.maskPhone(patientEntity.getPhone()));
            }
            if (patientEntity.getEmail() != null) {
                setupData.setMaskedEmail(IdentifierUtil.maskEmail(patientEntity.getEmail()));
            }
            if (patientEntity.getWhatsappNo() != null) {
                setupData.setMaskedWhatsApp(IdentifierUtil.maskPhone(patientEntity.getWhatsappNo()));
            }
            setupData.setName(patientEntity.getName());
            setupData.setPatientId(patientEntity.getPatientId());
        }
    }

    // Checks if user has completed initial password setup
    private boolean isAccountSetupCompleted(UserType userType, StaffEntity staffEntity, PatientEntity patientEntity) {
        return userType == UserType.STAFF ? Boolean.TRUE.equals(staffEntity.getIsInitPasswordChanged()) : Boolean.TRUE.equals(patientEntity.getIsInitPasswordChanged());
    }

    // Checks if token is already used or has expired
    private boolean isTokenUsedOrExpired(AccountSetupEntity accountSetupEntity) {
        if (Boolean.TRUE.equals(accountSetupEntity.getIsUsed())) {
            return true;
        }
        return accountSetupEntity.getExpiresAt() != null && accountSetupEntity.getExpiresAt().isBefore(LocalDateTime.now());
    }

    // Validates and retrieves account setup entity, throws exception if invalid/expired/used
    private ResEither<HttpError, AccountSetupEntity> validateAndGetAccountSetupEntity(AccountSetupToken token) {
        // Fetch account setup entity
        AccountSetupEntity accountSetupEntity = accountSetupRepo.findByFacilityIdAndToken(token.getFacilityId(), token.getToken()).orElse(null);
        if (accountSetupEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MAccountSetup.account_setup_token_not_found_title), ms.get(MAccountSetup.account_setup_token_not_found_detail));
            return ResEither.error(error);
        }

        // Check if token is used or expired
        if (isTokenUsedOrExpired(accountSetupEntity)) {
            HttpError error = HttpError.badRequest(ms.get(MAccountSetup.token_expired_title), ms.get(MAccountSetup.token_expired_detail));
            return ResEither.error(error);
        }
        return ResEither.value(accountSetupEntity);
    }

    // Finds and validates active user entity by facility ID and user type
    private UserEntity findActiveUserOrThrow(@NotNull Long facilityId, @NotNull UserType userType, Long staffId, Long patientId) {
        UserEntity userEntity = userType == UserType.STAFF ? staffRepo.findByFacilityIdAndStaffId(facilityId, staffId).orElse(null) : patientRepo.findByFacilityIdAndPatientId(facilityId, patientId).orElse(null);

        if (userEntity == null) {
            HttpError error = HttpError.notFound(ms.get(MAccountSetup.account_not_found_detail));
            throw HttpException.fromError(ms.get(MAccountSetup.account_not_found_title), error);
        }

        if (!Boolean.TRUE.equals(userEntity.getIsActive())) {
            HttpError error = HttpError.badRequest(ms.get(MAccountSetup.account_inactive_detail));
            throw HttpException.fromError(ms.get(MAccountSetup.account_inactive_title), error);
        }

        return userEntity;
    }

    // Creates staff login response with session and auth token after password setup
    private StaffLoginRes createStaffLoginResponse(RequestMetadata metadata, AccountSetupEntity tokenEntity, StaffEntity staffEntity, String password) {
        // Create sessionEntity
        LoginSessionEntity sessionEntity = createLoginSession(metadata, UserType.STAFF, staffEntity.getStaffId(), null, staffEntity.getEmail(), staffEntity.getPhone(), staffConfig.getSessionTtl());

        // Build and return response
        StaffLoginRes res = new StaffLoginRes();
        res.setUser(sessionUserService.buildStaffSessionUser(staffEntity));
        res.setAuthToken(authTokenService.generateTokenForStaff(staffEntity, sessionEntity));
        return res;
    }

    // Creates patient login response with session and auth token after password setup
    private PatientLoginRes createPatientLoginResponse(RequestMetadata metadata, AccountSetupEntity tokenEntity, PatientEntity patientEntity, String password) {
        // Create sessionEntity
        LoginSessionEntity sessionEntity = createLoginSession(metadata, UserType.PATIENT, null, patientEntity.getPatientId(), patientEntity.getEmail(), patientEntity.getPhone(), patientConfig.getSessionTtl());

        // Build and return response
        PatientLoginRes res = new PatientLoginRes();
        res.setUser(sessionUserService.buildPatientSessionUser(patientEntity));
        res.setAuthToken(authTokenService.generateTokenForPatient(patientEntity, sessionEntity));
        return res;
    }

    // Creates and persists login session with user type and identifier
    private LoginSessionEntity createLoginSession(RequestMetadata metadata, UserType userType, Long staffId, Long patientId, String email, String phone, Duration sessionTtl) {
        LoginSessionEntity session = authHelper.createBaseSession(metadata, sessionTtl);
        session.setUserType(userType);
        session.setStaffId(staffId);
        session.setPatientId(patientId);
        session.setIdentifier(email != null ? email : phone);
        authHelper.saveSession(session);
        return session;
    }
}