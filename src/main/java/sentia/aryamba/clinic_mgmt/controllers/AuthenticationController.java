package sentia.aryamba.clinic_mgmt.controllers;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import sentia.aryamba.clinic_mgmt.core.exception.HttpException;
import sentia.aryamba.clinic_mgmt.core.utils.IdentifierUtil;
import sentia.aryamba.clinic_mgmt.i18n.AppMessageSource;
import sentia.aryamba.clinic_mgmt.i18n.MIdentityAccess;
import sentia.aryamba.clinic_mgmt.modules.authentication.exceptions.*;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.*;
import sentia.aryamba.clinic_mgmt.modules.authentication.services.AuthTokenService;
import sentia.aryamba.clinic_mgmt.modules.authentication.services.LoginService;
import sentia.aryamba.clinic_mgmt.modules.authentication.services.TokenAuthService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.ChangePasswordReq;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.ChangePasswordService;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.ForgetPasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.CurrentActorService;
import sentia.aryamba.clinic_mgmt.modules.commons.models.IdentifierType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Unified authentication operations for Staff and Patients")
public class AuthenticationController {

    private final LoginService loginService;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final ChangePasswordService changePasswordService;
    private final CurrentActorService currentActorService;
    private final TokenAuthService tokenAuthService;
    private final ForgetPasswordService forgetPasswordService;
    private final AuthTokenService authTokenService;
    private final AppMessageSource ms;


    //#region Auth Preflight, Login, Logout, Me
    @Operation(summary = "Auth Preflight")
    @GetMapping("/auth-preflight")
    public ResponseEntity<AuthPreflightRes> authPreflightGet(
            @RequestParam Long facilityId,
            @RequestParam UserType userType,
            @RequestParam String identifier
    ) {
        AuthPreflightRes res = loginService.preflight(facilityId, userType, identifier);
        if (res == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Login")
    @PostMapping("/login")
    public ResponseEntity<LoginRes> login(HttpServletRequest request, @Valid @RequestBody LoginReq req) {
        RequestMetadata requestMetaData = requestMetaDataHelper.getRequestMetaData(request);
        LoginRes res = null;
        try {
            res = loginService.login(requestMetaData, req);
        } catch (AccountNotFoundException | AccountIncorrectPasswordException e) {
            String idStr = IdentifierType.EMAIL.equals(IdentifierUtil.getIdentifierType(req.getIdentifier())) ? "email address" : "mobile number";
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.invalid_credentials_detail, idStr)
            );
        } catch (AccountInactiveException e) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.user_inactive_detail)
            );
        } catch (AccountRoleInactiveException e) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    ms.get(MIdentityAccess.role_inactive_detail)
            );
        } catch (AuthException e) {
            throw HttpException.unauthorized(
                    ms.get(MIdentityAccess.login_failed_title),
                    e.getMessage()
            );
        }
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Get Current User", description = "Return current session details")
    @GetMapping("/me")
    public ResponseEntity<SessionUserRes> getCurrentUser(HttpServletRequest request) {
        CurrentActor currentActor = currentActorService.requireActorFromRequest(request);
        SessionUser userRes = loginService.getCurrentUser(currentActor);
        SessionUserRes response = new SessionUserRes(userRes);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Logout")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        AccessTokenDetails accessTokenDetails = authTokenService.decodeFromAuthHeader(request.getHeader("Authorization"));
        loginService.logout(accessTokenDetails.getSessionId());
        return ResponseEntity.noContent().build();
    }
    //#endregion


    @Operation(summary = "Change Staff Password", description = "Change password for the currently logged-in staff member")
    @PostMapping("/staff/change-password")
    public ResponseEntity<Void> changeStaffPassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordReq req) {
        CurrentStaff currentStaff = currentActorService.requireStaffFromRequest(request);
        changePasswordService.changePasswordForStaff(currentStaff, req);
        return ResponseEntity.noContent().build();
    }


    @Operation(summary = "Change Patient Password", description = "Change password for the currently logged-in patient")
    @PostMapping("/patient/change-password")
    public ResponseEntity<Void> changePatientPassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordReq req) {
        CurrentPatient currentPatient = currentActorService.requirePatientFromRequest(request);
        changePasswordService.changePasswordForPatient(currentPatient, req);
        return ResponseEntity.noContent().build();
    }

    //#endregion

    //#region Token Authentication
    @Operation(summary = "Staff Token Login")
    @PostMapping("/staff/token-login")
    public ResponseEntity<StaffLoginRes> staffTokenLogin(HttpServletRequest request, @Valid @RequestBody TokenLoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        StaffLoginRes res = tokenAuthService.loginStaffWithToken(metadata, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Patient Token Login")
    @PostMapping("/patient/token-login")
    public ResponseEntity<PatientLoginRes> patientTokenLogin(HttpServletRequest request, @Valid @RequestBody TokenLoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        PatientLoginRes res = tokenAuthService.loginPatientWithToken(metadata, req);
        return ResponseEntity.ok(res);
    }
    //#endregion


    //#region Forget Password
    @Operation(
            summary = "Forget Password Initiate",
            description = "To initiate the Forget Password, Required Params [Recipient, UserType, ChannelType]",
            parameters = {
                    @Parameter(
                            name = "recipient",
                            description = "Recipient - mail or phone ",
                            required = true,
                            schema = @Schema(type = "String")),
                    @Parameter(
                            name = "userType",
                            description = "Staff or Patient",
                            required = true),
                    @Parameter(
                            name = "channelType",
                            description = "ChannelType - mail , sms, whatsapp",

                            required = true)})
    @PostMapping("/forget-password/initiate")
    public ResponseEntity<OTPSessionResponse> initiateForgetPassword(HttpServletRequest servletRequest, @Valid @RequestBody ForgetPasswordRequest request) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(servletRequest);
        final OTPSessionResponse result;
        result = forgetPasswordService.initiateForgetPassword(metadata, request);
        return ResponseEntity.ok(result);
    }

    @Operation(
            summary = "Verify OTP",
            description = "To Verify the OTP from the Client side",
            parameters = {
                    @Parameter(
                            name = "otp",
                            description = "OTP from the SMS or Email ",
                            required = true),
                    @Parameter(
                            name = "otpSessionId",
                            description = "otpSessionId from the initiate Endpoint response",
                            required = true)})
    @PostMapping("/verify-otp")
    public ResponseEntity<ForgetPasswordCommonResponse> verifyOTP(@Valid @RequestBody VerifyOTPRequest request) {
        forgetPasswordService.verifyOTP(request);
        ForgetPasswordCommonResponse response = new ForgetPasswordCommonResponse();
        response.setMessage("OTP Verified Successfully");
        return ResponseEntity.ok(response);

    }

    @Operation(
            summary = "Set Password",
            description = "To Update the new Password after the OTP is verified",
            parameters = {
                    @Parameter(
                            name = "password",
                            description = "New password which want to updated after OTP verification",
                            required = true),
                    @Parameter(
                            name = "otpSessionId",
                            description = "otpSessionId from the initiate Endpoint response",
                            required = true)})
    @PostMapping("/set-password")
    public ResponseEntity<ForgetPasswordCommonResponse> setPassword(@Valid @RequestBody ForgotPasswordSetPasswordRequest request) {
        forgetPasswordService.setPassword(request);
        ForgetPasswordCommonResponse response = new ForgetPasswordCommonResponse();
        response.setMessage("Password is updated Successfully");
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Resend OTP",
            description = "To resend the OTP within the Same Session",
            parameters = {
                    @Parameter(
                            name = "otpSessionId",
                            description = "OTP session identifier",
                            required = true)})
    @PostMapping("/resend-otp")
    public ResponseEntity<ForgetPasswordCommonResponse> resendOTP(@Valid @RequestBody ResendOTPRequest request) {
        forgetPasswordService.resendOTP(request);
        ForgetPasswordCommonResponse response = new ForgetPasswordCommonResponse();
        response.setMessage("OTP is sent");
        return ResponseEntity.ok(response);
    }
}
