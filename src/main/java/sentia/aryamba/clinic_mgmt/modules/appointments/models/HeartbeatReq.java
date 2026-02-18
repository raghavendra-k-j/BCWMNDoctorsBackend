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
 * Code Review: COMPLETED
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class HeartbeatReq {

    /**
     * The participant's unique ID.
     */
    @NotNull
    private Long participantId;

    /**
     * The participant's meeting password.
     */
    @NotBlank
    private String password;


    /**
     * Session token is mandator for updating presence as {@link PresenceLocation#IN_CALL}
     * This is used to control one active session per participant and prevent multiple devices from being in the call simultaneously.
     */
    private String sessionToken;

    /**
     * The participant's current location ({@link PresenceLocation#IN_CALL} or {@link PresenceLocation#IN_LOBBY}).
     */
    @NotNull
    private PresenceLocation location;


}
