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
            throw HttpException.fromError(HttpError.conflict(
                    ms.get(MAccountSetup.common_account_setup_already_completed_title),
                    ms.get(MAccountSetup.common_account_setup_already_completed_detail)
            ).withErrorCode(MAccountSetup.ERR_CODE_ACCOUNT_SETUP_ALREADY_COMPLETED)
                    .withData(Map.of("userType", e.getUserType()))
                    .withCause(e));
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
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_title),
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_detail)
            ).withCause(e));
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
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_title),
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_detail)
            ).withCause(e));
        } catch (OtpSessionExpiredException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_otp_session_expired_title),
                    ms.get(MAccountSetup.common_account_setup_otp_session_expired_detail)
            ).withCause(e));
        } catch (OtpSessionAlreadyVerifiedException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_otp_already_verified_title),
                    ms.get(MAccountSetup.common_account_setup_otp_already_verified_detail)
            ).withCause(e));
        } catch (OtpResendCooldownException e) {
            throw HttpException.fromError(HttpError.tooManyRequests(
                    ms.get(MAccountSetup.common_account_setup_resend_cooldown_title),
                    ms.get(MAccountSetup.common_account_setup_resend_cooldown_detail)
            ).withCause(e));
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
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_incorrect_otp_title),
                    String.format(ms.get(MAccountSetup.common_account_setup_incorrect_otp_detail),
                            e.getRemainingAttempts() == 1 ? "1 attempt remaining." : e.getRemainingAttempts() + " attempts remaining.")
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
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_title),
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_detail)
            ).withCause(e));
        } catch (OtpSessionExpiredException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_otp_session_expired_title),
                    ms.get(MAccountSetup.common_account_setup_otp_session_expired_detail)
            ).withCause(e));
        } catch (OtpSessionAlreadyVerifiedException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_otp_already_verified_title),
                    ms.get(MAccountSetup.common_account_setup_otp_already_verified_detail)
            ).withCause(e));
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
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_title),
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_detail)
            ).withCause(e));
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
        } catch (AccountSetupStepNotMatchException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_title),
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_detail)
            ).withCause(e));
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
        } catch (AccountSetupStepNotMatchException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_title),
                    ms.get(MAccountSetup.common_account_setup_step_mismatch_detail)
            ).withCause(e));
        } catch (AccountSetupException e) {
            throw HttpException.fromError(HttpError.badRequest(
                    ms.get(MAccountSetup.common_account_setup_unknow_error_title),
                    ms.get(MAccountSetup.common_account_setup_unknow_error_detail)
            ).withCause(e));
        }
    }
}