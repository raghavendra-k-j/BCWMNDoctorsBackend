package sentia.aryamba.clinic_mgmt.modules.accountsetup.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.core.exception.HttpError;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MAccountSetup;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.accountsetup.models.*;
import sentia.aryamba.clinic_mgmt.modules.authentication.services.AuthHelperService;
import sentia.aryamba.clinic_mgmt.modules.session.models.RequestMetadata;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * A Backend-for-Frontend (BFF) service for account setup related operations.
 */
@Service
@Validated
@RequiredArgsConstructor
public class AccountSetupBffService {

    private final AccountSetupInitService accountSetupInitService;
    private final AccountSetupVerificationInitService accountSetupVerificationInitService;
    private final AccountSetupVerificationResendService accountSetupVerificationResendService;
    private final AccountSetupVerificationVerifyService accountSetupVerificationVerifyService;
    private final AccountSetupVerificationSkipService accountSetupVerificationSkipService;
    private final AccountSetupStateService accountSetupStateService;
    private final SetPasswordService setPasswordService;
    private final DoctorProfileSetupService doctorProfileSetupService;
    private final AppMessageSource ms;
    private final AuthHelperService authHelperService;

    /**
     * Initiates the account setup process
     * Code Review: COMPLETED
     */
    public AccountSetupStateRes initAccountSetup(
            @NotNull @Valid AccountSetupInitReq req,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            AccountSetupStateRes accountSetupStateRes = new AccountSetupStateRes();
            var res = accountSetupInitService.initAccountSetup(req, requestMetadata);
            accountSetupStateRes.setAccountSetupState(res);
            return accountSetupStateRes;
        } catch (AccountSetupUserNotFoundException e) {
            throw HttpException.fromError(HttpError.notFound(
                    ms.get(MAccountSetup.common_account_setup_user_not_found_title),
                    ms.get(MAccountSetup.common_account_setup_user_not_found_detail)
            ).withCause(e));
        } catch (AccountSetupAlreadyCompletedException e) {
            throw buildAlreadyCompletedHttpException(e);
        } catch (AccountSetupEntityNotFoundException e) {
            throw HttpException.fromError(HttpError.notFound(
                    ms.get(MAccountSetup.common_account_setup_account_not_found_title),
                    ms.get(MAccountSetup.common_account_setup_account_not_found_detail)
            ).withCause(e));
        } catch (AccountSetupEntityExpiredException e) {
            throw buildExpiredPageHttpException(e);
        } catch (AccountSetupRateLimitExceededException e) {
            throw HttpException.fromError(HttpError.tooManyRequests(
                    ms.get(MAccountSetup.common_account_setup_rate_limited_title),
                    ms.get(MAccountSetup.common_account_setup_rate_limited_detail)
            ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_RATE_LIMITED)
                    .withData(buildRateLimitData(e))
                    .withCause(e));
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    /**
     * Initiates verification for a verification step (primary or secondary).
     * Creates a new OTP session and sends OTP to the user.
     */
    public AccountSetupStateRes initVerification(
            @NotNull @Valid AccountSetupVerificationInitReq req,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            AccountSetupStateRes accountSetupStateRes = new AccountSetupStateRes();
            var res = accountSetupVerificationInitService.initVerification(req, requestMetadata);
            accountSetupStateRes.setAccountSetupState(res);
            return accountSetupStateRes;
        } catch (AccountSetupStepNotMatchException e) {
            throw buildOutdatedPageHttpException(e);
        } catch (AccountSetupEntityNotFoundException e) {
            throw buildPageInactiveHttpException(e);
        } catch (AccountSetupEntityExpiredException e) {
            throw buildExpiredPageHttpException(e);
        } catch (AccountSetupAlreadyCompletedException e) {
            throw buildAlreadyCompletedHttpException(e);
        } catch (IdentifierEditNotAllowedException e) {
            throw buildIdentifierEditNotAllowedHttpException(e);
        } catch (IdentifierAlreadyInUseException e) {
            throw buildIdentifierAlreadyInUseHttpException(e);
        } catch (InvalidVerificationIdentifierException e) {
            throw buildInvalidVerificationIdentifierHttpException(e);
        } catch (AccountSetupRateLimitExceededException e) {
            throw HttpException.fromError(HttpError.tooManyRequests(
                    ms.get(MAccountSetup.common_account_setup_rate_limited_title),
                    ms.get(MAccountSetup.common_account_setup_rate_limited_detail)
            ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_RATE_LIMITED)
                    .withData(buildRateLimitData(e))
                    .withCause(e));
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    public AccountSetupStateRes resendVerification(
            @NotNull @Valid AccountSetupVerificationResendReq req,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            AccountSetupStateRes accountSetupStateRes = new AccountSetupStateRes();
            var res = accountSetupVerificationResendService.resendVerification(req, requestMetadata);
            accountSetupStateRes.setAccountSetupState(res);
            return accountSetupStateRes;
        } catch (AccountSetupStepNotMatchException e) {
            throw buildOutdatedPageHttpException(e);
        } catch (OtpSessionExpiredException e) {
            throw buildOtpSessionExpiredHttpException(e);
        } catch (OtpSessionAlreadyVerifiedException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_otp_already_verified_title),
                    ms.get(MAccountSetup.common_account_setup_otp_already_verified_detail)
            ).withCause(e));
        } catch (OtpResendCooldownException e) {
            throw buildResendCooldownHttpException(e);
        } catch (AccountSetupEntityNotFoundException e) {
            throw buildPageInactiveHttpException(e);
        } catch (AccountSetupEntityExpiredException e) {
            throw buildExpiredPageHttpException(e);
        } catch (AccountSetupAlreadyCompletedException e) {
            throw buildAlreadyCompletedHttpException(e);
        } catch (AccountSetupRateLimitExceededException e) {
            throw HttpException.fromError(HttpError.tooManyRequests(
                    ms.get(MAccountSetup.common_account_setup_rate_limited_title),
                    ms.get(MAccountSetup.common_account_setup_rate_limited_detail)
            ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_RATE_LIMITED)
                    .withData(buildRateLimitData(e))
                    .withCause(e));
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    public AccountSetupStateRes verifyOtp(
            @NotNull @Valid AccountSetupVerificationVerifyReq req,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            AccountSetupStateRes accountSetupStateRes = new AccountSetupStateRes();
            var res = accountSetupVerificationVerifyService.verifyOtp(req, requestMetadata);
            accountSetupStateRes.setAccountSetupState(res);
            return accountSetupStateRes;
        } catch (IncorrectOtpException e) {
            String detailMsg = e.getRemainingAttempts() == 1
                    ? ms.get(MAccountSetup.common_account_setup_incorrect_otp_detail_singular)
                    : ms.get(MAccountSetup.common_account_setup_incorrect_otp_detail)
                            .replace("{{remainingAttempts}}", String.valueOf(e.getRemainingAttempts()));
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_incorrect_otp_title),
                    detailMsg
            ).withCause(e));
        } catch (OtpCodeExpiredException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_otp_code_expired_title),
                    ms.get(MAccountSetup.common_account_setup_otp_code_expired_detail)
            ).withCause(e));
        } catch (OtpRetryLimitExceededException e) {
            throw HttpException.fromError(HttpError.tooManyRequests(
                    ms.get(MAccountSetup.common_account_setup_retry_limit_exceeded_title),
                    ms.get(MAccountSetup.common_account_setup_retry_limit_exceeded_detail)
            ).withCause(e));
        } catch (AccountSetupStepNotMatchException e) {
            throw buildOutdatedPageHttpException(e);
        } catch (OtpSessionExpiredException e) {
            throw buildOtpSessionExpiredHttpException(e);
        } catch (OtpSessionAlreadyVerifiedException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_otp_already_verified_title),
                    ms.get(MAccountSetup.common_account_setup_otp_already_verified_detail)
            ).withCause(e));
        } catch (AccountSetupEntityNotFoundException e) {
            throw buildPageInactiveHttpException(e);
        } catch (AccountSetupEntityExpiredException e) {
            throw buildExpiredPageHttpException(e);
        } catch (AccountSetupAlreadyCompletedException e) {
            throw buildAlreadyCompletedHttpException(e);
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    public AccountSetupStateRes skipVerification(
            @NotNull @Valid AccountSetupVerificationSkipReq req,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            AccountSetupStateRes accountSetupStateRes = new AccountSetupStateRes();
            var res = accountSetupVerificationSkipService.skipVerification(req, requestMetadata);
            accountSetupStateRes.setAccountSetupState(res);
            return accountSetupStateRes;
        } catch (VerificationSkipNotAllowedException e) {
            throw HttpException.fromError(HttpError.forbidden(
                    ms.get(MAccountSetup.common_account_setup_skip_not_allowed_title),
                    ms.get(MAccountSetup.common_account_setup_skip_not_allowed_detail)
            ).withCause(e));
        } catch (VerificationAlreadyCompletedException e) {
            throw HttpException.fromError(HttpError.conflict(
                    ms.get(MAccountSetup.common_account_setup_verification_already_completed_title),
                    ms.get(MAccountSetup.common_account_setup_verification_already_completed_detail)
            ).withCause(e));
        } catch (VerificationAlreadySkippedException e) {
            throw HttpException.fromError(HttpError.conflict(
                    ms.get(MAccountSetup.common_account_setup_verification_already_skipped_title),
                    ms.get(MAccountSetup.common_account_setup_verification_already_skipped_detail)
            ).withCause(e));
        } catch (AccountSetupStepNotMatchException e) {
            throw buildOutdatedPageHttpException(e);
        } catch (AccountSetupEntityNotFoundException e) {
            throw buildPageInactiveHttpException(e);
        } catch (AccountSetupEntityExpiredException e) {
            throw buildExpiredPageHttpException(e);
        } catch (AccountSetupAlreadyCompletedException e) {
            throw buildAlreadyCompletedHttpException(e);
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    public AccountSetupStateRes getCurrentState(
            @NotNull String accountSetupId,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            AccountSetupStateRes accountSetupStateRes = new AccountSetupStateRes();
            var res = accountSetupStateService.getCurrentState(accountSetupId);
            accountSetupStateRes.setAccountSetupState(res);
            return accountSetupStateRes;
        } catch (AccountSetupEntityNotFoundException e) {
            throw buildPageInactiveHttpException(e);
        } catch (AccountSetupEntityExpiredException e) {
            throw buildExpiredPageHttpException(e);
        } catch (AccountSetupAlreadyCompletedException e) {
            throw buildAlreadyCompletedHttpException(e);
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    /**
     * Returns existing doctor profile data for pre-filling the account setup form.
     */
    public DoctorProfilePrefillRes getDoctorProfilePrefill(
            @NotNull String accountSetupId,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            return doctorProfileSetupService.getDoctorProfilePrefill(accountSetupId);
        } catch (AccountSetupEntityNotFoundException e) {
            throw HttpException.fromError(HttpError.notFound(
                    ms.get(MAccountSetup.common_account_setup_account_not_found_title),
                    ms.get(MAccountSetup.common_account_setup_account_not_found_detail)
            ).withCause(e));
        } catch (AccountSetupEntityExpiredException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_token_expired_title),
                    ms.get(MAccountSetup.common_account_setup_token_expired_detail)
            ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_TOKEN_EXPIRED)
                    .withData(Map.of("userType", e.getUserType()))
                    .withCause(e));
        } catch (AccountSetupAlreadyCompletedException e) {
            throw HttpException.fromError(HttpError.conflict(
                    ms.get(MAccountSetup.common_account_setup_already_completed_title),
                    ms.get(MAccountSetup.common_account_setup_already_completed_detail)
            ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_ALREADY_COMPLETED)
                    .withData(Map.of("userType", e.getUserType()))
                    .withCause(e));
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    public AccountSetupStateRes setPassword(
            @NotNull String accountSetupId,
            @NotNull @Valid SetPasswordRequest req,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            AccountSetupStateRes accountSetupStateRes = new AccountSetupStateRes();
            AccountSetupState accountSetupState = setPasswordService.setPassword(accountSetupId, req);
            if (accountSetupState.getCurrentStep().equals(AccountSetupStep.COMPLETED)) {
                accountSetupStateRes.setLoginRes(authHelperService.createLoginSessionForAccountSetupCompletion(
                        accountSetupState.getUserType(),
                        accountSetupState.getUserId(),
                        requestMetadata
                ));
                return accountSetupStateRes;
            }
            accountSetupStateRes.setAccountSetupState(accountSetupState);
            return accountSetupStateRes;
        } catch (AccountSetupEntityNotFoundException e) {
            throw buildPageInactiveHttpException(e);
        } catch (AccountSetupEntityExpiredException e) {
            throw buildExpiredPageHttpException(e);
        } catch (AccountSetupAlreadyCompletedException e) {
            throw buildAlreadyCompletedHttpException(e);
        } catch (AccountSetupStepNotMatchException e) {
            throw buildOutdatedPageHttpException(e);
        } catch (IdentifierAlreadyInUseException e) {
            throw buildIdentifierAlreadyInUseHttpException(e);
        } catch (InvalidVerificationIdentifierException e) {
            throw buildInvalidVerificationIdentifierHttpException(e);
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    public AccountSetupStateRes setupDoctorProfile(
            @NotNull String accountSetupId,
            @NotNull @Valid DoctorProfileSetupRequest req,
            @NotNull RequestMetadata requestMetadata
    ) {
        try {
            AccountSetupStateRes accountSetupStateRes = new AccountSetupStateRes();
            AccountSetupState accountSetupState = doctorProfileSetupService.setupDoctorProfile(accountSetupId, req);
            if (accountSetupState.getCurrentStep().equals(AccountSetupStep.COMPLETED)) {
                accountSetupStateRes.setLoginRes(authHelperService.createLoginSessionForAccountSetupCompletion(
                        accountSetupState.getUserType(),
                        accountSetupState.getUserId(),
                        requestMetadata
                ));
                return accountSetupStateRes;
            }
            accountSetupStateRes.setAccountSetupState(accountSetupState);
            return accountSetupStateRes;
        } catch (MultipartFileValidationException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_file_validation_error_title),
                    e.getMessage()
            ).withCause(e));
        } catch (DoctorProfileSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_doctor_profile_error_title),
                    e.getMessage()
            ).withCause(e));
        } catch (AccountSetupEntityNotFoundException e) {
            throw buildPageInactiveHttpException(e);
        } catch (AccountSetupEntityExpiredException e) {
            throw buildExpiredPageHttpException(e);
        } catch (AccountSetupAlreadyCompletedException e) {
            throw buildAlreadyCompletedHttpException(e);
        } catch (AccountSetupStepNotMatchException e) {
            throw buildOutdatedPageHttpException(e);
        } catch (IdentifierAlreadyInUseException e) {
            throw buildIdentifierAlreadyInUseHttpException(e);
        } catch (InvalidVerificationIdentifierException e) {
            throw buildInvalidVerificationIdentifierHttpException(e);
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }

    private HttpException buildPageInactiveHttpException(AccountSetupEntityNotFoundException exception) {
        return HttpException.fromError(HttpError.notFound(
                ms.get(MAccountSetup.common_account_setup_account_not_found_title),
                ms.get(MAccountSetup.common_account_setup_account_not_found_detail)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_PAGE_INACTIVE)
                .withCause(exception));
    }

    private HttpException buildExpiredPageHttpException(AccountSetupEntityExpiredException exception) {
        return HttpException.fromError(HttpError.badRequest(
                ms.get(MAccountSetup.common_account_setup_token_expired_title),
                ms.get(MAccountSetup.common_account_setup_token_expired_detail)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_TOKEN_EXPIRED)
                .withData(Map.of("userType", exception.getUserType()))
                .withCause(exception));
    }

    private HttpException buildAlreadyCompletedHttpException(AccountSetupAlreadyCompletedException exception) {
        return HttpException.fromError(HttpError.conflict(
                ms.get(MAccountSetup.common_account_setup_already_completed_title),
                ms.get(MAccountSetup.common_account_setup_already_completed_detail)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_ALREADY_COMPLETED)
                .withData(Map.of("userType", exception.getUserType()))
                .withCause(exception));
    }

    private HttpException buildOutdatedPageHttpException(AccountSetupStepNotMatchException exception) {
        return HttpException.fromError(HttpError.conflict(
                ms.get(MAccountSetup.common_account_setup_step_mismatch_title),
                ms.get(MAccountSetup.common_account_setup_step_mismatch_detail)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_OUTDATED)
                .withCause(exception));
    }

    private HttpException buildOtpSessionExpiredHttpException(OtpSessionExpiredException exception) {
        return HttpException.fromError(HttpError.badRequest(
                ms.get(MAccountSetup.common_account_setup_otp_session_expired_title),
                ms.get(MAccountSetup.common_account_setup_otp_session_expired_detail)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_OTP_SESSION_EXPIRED)
                .withCause(exception));
    }

    private HttpException buildResendCooldownHttpException(OtpResendCooldownException exception) {
        return HttpException.fromError(HttpError.tooManyRequests(
                ms.get(MAccountSetup.common_account_setup_resend_cooldown_title),
                ms.get(MAccountSetup.common_account_setup_resend_cooldown_detail)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_RESEND_COOLDOWN)
                .withData(buildResendCooldownData(exception))
                .withCause(exception));
    }

    private HttpException buildIdentifierEditNotAllowedHttpException(IdentifierEditNotAllowedException exception) {
        String identifierLabel = getVerificationModeLabel(exception.getVerificationMode());
        return HttpException.fromError(HttpError.forbidden(
                ms.get(MAccountSetup.common_account_setup_identifier_edit_not_allowed_title, identifierLabel),
                ms.get(MAccountSetup.common_account_setup_identifier_edit_not_allowed_detail, identifierLabel)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_IDENTIFIER_EDIT_NOT_ALLOWED)
                .withData(Map.of("verificationMode", exception.getVerificationMode()))
                .withCause(exception));
    }

    private HttpException buildIdentifierAlreadyInUseHttpException(IdentifierAlreadyInUseException exception) {
        String identifierLabel = getVerificationModeLabel(exception.getVerificationMode());
        return HttpException.fromError(HttpError.conflict(
                ms.get(MAccountSetup.common_account_setup_identifier_already_in_use_title, identifierLabel),
                ms.get(MAccountSetup.common_account_setup_identifier_already_in_use_detail, identifierLabel)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_IDENTIFIER_ALREADY_IN_USE)
                .withData(Map.of("verificationMode", exception.getVerificationMode()))
                .withCause(exception));
    }

    private HttpException buildInvalidVerificationIdentifierHttpException(InvalidVerificationIdentifierException exception) {
        String identifierLabel = getVerificationModeLabel(exception.getVerificationMode());
        return HttpException.fromError(HttpError.badRequest(
                ms.get(MAccountSetup.common_account_setup_invalid_verification_identifier_title, identifierLabel),
                ms.get(MAccountSetup.common_account_setup_invalid_verification_identifier_detail, identifierLabel)
        ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_INVALID_VERIFICATION_IDENTIFIER)
                .withData(Map.of("verificationMode", exception.getVerificationMode()))
                .withCause(exception));
    }

    private Map<String, Object> buildRateLimitData(AccountSetupRateLimitExceededException exception) {
        return Map.of(
                "action", exception.getAction(),
                "scope", exception.getScope(),
                "reason", exception.getReason(),
                "blockedUntil", exception.getBlockedUntil(),
                "retryAfterSeconds", exception.getRetryAfterSeconds()
        );
    }

    /**
     * Cooldown timing is returned in the error body so the frontend can render a
     * user-friendly countdown instead of a generic retry message.
     */
    private Map<String, Object> buildResendCooldownData(OtpResendCooldownException exception) {
        long retryAfterSeconds = Math.max(1L, Duration.between(LocalDateTime.now(), exception.getNextResendAt()).getSeconds());
        return Map.of(
                "nextResendAt", exception.getNextResendAt(),
                "retryAfterSeconds", retryAfterSeconds
        );
    }

    private String getVerificationModeLabel(VerificationMode verificationMode) {
        return switch (verificationMode) {
            case EMAIL -> "email address";
            case PHONE -> "mobile number";
        };
    }
}
