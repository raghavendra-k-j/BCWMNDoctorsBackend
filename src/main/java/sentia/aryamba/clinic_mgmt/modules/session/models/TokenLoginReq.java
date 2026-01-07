package sentia.aryamba.clinic_mgmt.modules.session.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Request DTO for token-based login.
 */
@Data
public class TokenLoginReq {

    @NotNull
    private Long facilityId;

    @NotBlank
    private String token;
}
