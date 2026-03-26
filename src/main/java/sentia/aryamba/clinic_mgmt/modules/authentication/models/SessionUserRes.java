package sentia.aryamba.clinic_mgmt.modules.authentication.models;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Unified session user response for /me endpoint.
 * Returns the current authenticated user's session details.
 * Code Review: COMPLETED
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SessionUserRes {

    @Schema(oneOf = {StaffSessionUser.class, PatientSessionUser.class})
    private SessionUser user;
}