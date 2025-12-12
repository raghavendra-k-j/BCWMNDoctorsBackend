package sentia.aryamba.clinic_mgmt.modules.session.models;

/**
 * Represents the authentication token response.
 * Contains the token type and the actual access token string.
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthToken {
    private String type;
    private String accessToken;
}