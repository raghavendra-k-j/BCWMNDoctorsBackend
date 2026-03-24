package sentia.aryamba.clinic_mgmt.modules.session.models;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Unified login response for both Staff and Patient authentication.
 * The user field will contain either StaffSessionUser or PatientSessionUser
 * depending on the userType in the login request.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoginRes {

    @Schema(oneOf = {StaffSessionUser.class, PatientSessionUser.class})
    private SessionUser user;

    private AuthToken authToken;
}