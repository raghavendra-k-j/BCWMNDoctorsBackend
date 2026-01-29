package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the currently authenticated Staff actor.
 * Used for session context throughout the application.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CurrentStaff extends CurrentActor {
    private Long facilityId;
    private Long branchId;
    /**
     * @deprecated Use getActorId() from CurrentActor instead.
     */
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private String phone;
    private Long roleId;

    @Override
    public String getActorId() {
        return String.valueOf(id);
    }

    public boolean isSuperAdmin() {
        return this.getLastName() != null && this.getLastName().equalsIgnoreCase("SuperAdmin");
    }
}
