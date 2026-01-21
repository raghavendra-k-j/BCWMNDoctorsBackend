package sentia.aryamba.clinic_mgmt.modules.session.models;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Represents the currently authenticated Patient actor.
 * Used for session context throughout the application.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class CurrentPatient extends CurrentActor {
    private Long facilityId;
    private Long id;
    private String patientId;
    private String name;
    private String phone;
    private String email;

    @Override
    public String getActorId() {
        return patientId;
    }
}
