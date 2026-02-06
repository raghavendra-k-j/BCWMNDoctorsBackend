package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Request body for the heartbeat endpoint.
 * Used to update participant's presence and get meeting status.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class HeartbeatReq {

    /**
     * The participant's unique ID.
     */
    @NotNull(message = "Participant ID is required")
    private Long participantId;

    /**
     * The participant's meeting password.
     */
    @NotBlank(message = "Password is required")
    private String password;

    /**
     * The participant's current location (IN_LOBBY or IN_CALL).
     */
    @NotNull(message = "Location is required")
    private PresenceLocation location;
}
