package sentia.aryamba.clinic_mgmt.modules.session.models;

/**
 * Abstract base class representing the currently authenticated actor.
 * Used to hold session information for different types of users (e.g., Staff, Patient).
 */

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public abstract class CurrentActor {
    private UserType type;

    /**
     * @deprecated Use getActorId() from CurrentActor instead.
     * */
    public abstract Long getId();

    public abstract Long getFacilityId();

    public abstract String getActorId();


    public CurrentStaff asStaff() {
        return (CurrentStaff) this;
    }

}
