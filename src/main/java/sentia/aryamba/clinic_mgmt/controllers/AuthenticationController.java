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
import sentia.aryamba.clinic_mgmt.modules.authentication.models.AuthPreflightReq;
import sentia.aryamba.clinic_mgmt.modules.authentication.models.AuthPreflightRes;
import sentia.aryamba.clinic_mgmt.modules.authentication.services.AuthPreflightService;
import sentia.aryamba.clinic_mgmt.modules.commons.services.RequestMetaDataHelper;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.models.ChangePasswordReq;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.ChangePasswordService;
import sentia.aryamba.clinic_mgmt.modules.passwordreset.services.ForgetPasswordService;
import sentia.aryamba.clinic_mgmt.modules.session.models.*;
import sentia.aryamba.clinic_mgmt.modules.session.models.forget_password.*;
import sentia.aryamba.clinic_mgmt.modules.session.services.*;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.Collections;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Unified authentication operations for Staff and Patients")
public class AuthenticationController {

    private final StaffAuthService staffAuthService;
    private final PatientAuthService patientAuthService;
    private final UnifiedAuthService unifiedAuthService;
    private final AuthHelper authHelper;
    private final RequestMetaDataHelper requestMetaDataHelper;
    private final ChangePasswordService changePasswordService;
    private final CurrentActorService currentActorService;
    private final TokenAuthService tokenAuthService;
    private final ForgetPasswordService forgetPasswordService;
    private final AuthPreflightService authenticationPreflightService;

    //#region Staff Authentication

    @Operation(summary = "Staff Login", description = "Authenticate staff member and create a session")
    @PostMapping("/staff/login")
    public ResponseEntity<StaffLoginRes> staffLogin(HttpServletRequest request, @Valid @RequestBody StaffLoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        StaffLoginRes res = staffAuthService.login(metadata, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Staff Logout", description = "End the current staff session")
    @PostMapping("/staff/logout")
    public ResponseEntity<Void> staffLogout(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        staffAuthService.logout(details);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get Current Staff", description = "Return current staff session details")
    @GetMapping("/staff/me")
    public ResponseEntity<StaffSessionUser> getCurrentStaff(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        StaffSessionUser user = staffAuthService.getSessionDetails(details);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Change Staff Password", description = "Change password for the currently logged-in staff member")
    @PostMapping("/staff/change-password")
    public ResponseEntity<Void> changeStaffPassword(HttpServletRequest request, @Valid @RequestBody ChangePasswordReq req) {
        CurrentStaff currentStaff = currentActorService.requireStaffFromRequest(request);
        changePasswordService.changePasswordForStaff(currentStaff, req);
        return ResponseEntity.noContent().build();
    }

    //#endregion

    //#region Patient Authentication

    @Operation(summary = "Patient Login", description = "Authenticate patient and create a session")
    @PostMapping("/patient/login")
    public ResponseEntity<PatientLoginRes> patientLogin(HttpServletRequest request, @Valid @RequestBody PatientLoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        PatientLoginRes res = patientAuthService.login(metadata, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Patient Logout", description = "End the current patient session")
    @PostMapping("/patient/logout")
    public ResponseEntity<Void> patientLogout(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        patientAuthService.logout(details);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get Current Patient", description = "Return current patient session details")
    @GetMapping("/patient/me")
    public ResponseEntity<PatientSessionUser> getCurrentPatient(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        PatientSessionUser user = patientAuthService.getSessionDetails(details);
        return ResponseEntity.ok(user);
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

    //#region Unified Authentication

    @Operation(summary = "Login", description = "Authenticate staff or patient and create a session")
    @PostMapping("/login")
    public ResponseEntity<LoginRes> login(HttpServletRequest request, @Valid @RequestBody LoginReq req) {
        RequestMetadata metadata = requestMetaDataHelper.getRequestMetaData(request);
        LoginRes res = unifiedAuthService.login(metadata, req);
        return ResponseEntity.ok(res);
    }

    @Operation(summary = "Logout", description = "End the current session")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        unifiedAuthService.logout(details);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get Current User", description = "Return current session details")
    @GetMapping("/me")
    public ResponseEntity<SessionUserRes> getCurrentUser(HttpServletRequest request) {
        AccessTokenDetails details = authHelper.decodeFromAuthHeader(request);
        SessionUser user = unifiedAuthService.getSessionDetails(details);
        SessionUserRes res = new SessionUserRes();
        res.setUser(user);
        return ResponseEntity.ok(res);
    }

    //#endregion

    @Operation(summary = "Check Identifier", description = "Check if an identifier exists for a given user type")
    @PostMapping("/check-identifier")
    public ResponseEntity<Map<String, Boolean>> checkIdentifier(@Valid @RequestBody AuthPreflightReq req) {
        boolean exists = false;
        if (req.getUserType() == UserType.STAFF) {
            exists = staffAuthService.doesIdentifierExist(req.getFacilityId(), req.getIdentifier());
        } else if (req.getUserType() == UserType.PATIENT) {
            exists = patientAuthService.doesIdentifierExist(req.getFacilityId(), req.getIdentifier());
        }

        return ResponseEntity.ok(Collections.singletonMap("exists", exists));
    }

    @Operation(
            summary = "Auth Preflight",
            description = "Check if an account exists and returns account status information. Returns 404 if account does not exist.",
            parameters = {
                    @Parameter(name = "facilityId", description = "Facility ID", required = true),
                    @Parameter(name = "userType", description = "User type (STAFF or PATIENT)", required = true),
                    @Parameter(name = "identifier", description = "Email or phone", required = true)
            }
    )
    @GetMapping("/auth-preflight")
    public ResponseEntity<AuthPreflightRes> authPreflightGet(
            @RequestParam Long facilityId,
            @RequestParam UserType userType,
            @RequestParam String identifier
    ) {
        AuthPreflightRes res = authenticationPreflightService.preflight(facilityId, userType, identifier);
        if (res == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(res);
    }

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
