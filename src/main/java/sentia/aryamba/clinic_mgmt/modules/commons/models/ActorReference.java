package sentia.aryamba.clinic_mgmt.modules.commons.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

import java.util.Objects;

/**
 * Reference to an actor (user) by type and ID.
 * Used for batch loading actors to avoid N+1 queries.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ActorReference {

    private UserType userType;
    private String userId;

    /**
     * Factory method for convenience.
     */
    public static ActorReference of(UserType userType, String userId) {
        return new ActorReference(userType, userId);
    }

    /**
     * Composite key for map lookups.
     * Format: "userType:userId" (e.g., "STAFF:10023", "PATIENT:WMN20261")
     */
    public String getKey() {
        if (userType == null || userId == null) {
            return null;
        }
        return userType.getValue() + ":" + userId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ActorReference that = (ActorReference) o;
        return userType == that.userType && Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userType, userId);
    }
}
