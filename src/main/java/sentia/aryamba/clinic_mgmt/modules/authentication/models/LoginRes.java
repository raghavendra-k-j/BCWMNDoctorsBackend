package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.session.models.AuthToken;

/**
 * Unified login response for both Staff and Patient authentication.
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