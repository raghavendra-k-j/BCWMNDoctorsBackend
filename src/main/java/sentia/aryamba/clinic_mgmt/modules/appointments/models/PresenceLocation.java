package sentia.aryamba.clinic_mgmt.modules.appointments.models;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Represents the presence location of a meeting participant.
 * Used to track whether a user is offline, in the lobby (pre-call page), or in the actual call.
 */
@AllArgsConstructor
@Getter
public enum PresenceLocation {
    OFFLINE("OFFLINE"),
    IN_LOBBY("IN_LOBBY"),
    IN_CALL("IN_CALL");

    private final String value;

    private static final Map<String, PresenceLocation> VALUES_MAP = 
            Stream.of(values()).collect(Collectors.toMap(PresenceLocation::getValue, p -> p));

    @JsonCreator
    public static PresenceLocation fromValue(String value) {
        if (value == null || value.isBlank()) return null;
        return VALUES_MAP.get(value);
    }

    public static PresenceLocation requireFromValue(String value) {
        PresenceLocation p = fromValue(value);
        if (p == null) throw new IllegalArgumentException("Invalid presence location value: " + value);
        return p;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    public boolean isOffline() {
        return this == OFFLINE;
    }

    public boolean isInLobby() {
        return this == IN_LOBBY;
    }

    public boolean isInCall() {
        return this == IN_CALL;
    }
}
