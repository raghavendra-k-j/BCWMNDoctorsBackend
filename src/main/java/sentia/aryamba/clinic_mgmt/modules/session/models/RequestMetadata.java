package sentia.aryamba.clinic_mgmt.modules.session.models;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for storing the request metadata information.
 * Includes IP address and User-Agent details.
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestMetadata {

    @NotBlank
    private String ipAddress;

    @NotBlank
    private String userAgent;
}
