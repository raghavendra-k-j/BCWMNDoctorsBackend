package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


/**
 * Represents the authentication token response.
 * Contains the token type and the actual access token string.
 * Code Review: DONE
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AuthToken {
    private String type;
    private String accessToken;
}