package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

@Service
@RequiredArgsConstructor
public class ActorService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;


    /**
     * Get the actor by user type and user ID.
     * Code Review: COMPLETED
     */
    public Actor getActor(@NotNull UserType userType, @NotNull String userId) {
        if (userType.isStaff()) {
            return getStaffActor(Long.valueOf(userId));
        } else if (userType == UserType.PATIENT) {
            return getPatientActor(userId);
        } else {
            throw new IllegalStateException("Unsupported user type: " + userType);
        }
    }

    /**
     * Get the staff actor by staff ID.
     * Code Review: COMPLETED
     */
    private Actor getStaffActor(@NotNull Long staffId) {
        StaffEntity staff = staffRepo.findById(staffId).orElse(null);
        if (staff == null) {
            throw new IllegalStateException("Staff not found with ID: " + staffId);
        }
        Actor actor = new Actor();
        actor.setId(staff.getStaffIdString());
        actor.setUserType(UserType.STAFF);
        String fullName = staff.getFirstName();
        if (staff.getLastName() != null) {
            fullName += " " + staff.getLastName();
        }
        actor.setName(fullName);
        return actor;
    }

    /**
     * Get the patient actor by patient ID.
     * Code Review: COMPLETED
     */
    private Actor getPatientActor(@NotNull String patientId) {
        var patient = patientRepo.findById(patientId).orElse(null);
        if (patient == null) {
            throw new IllegalStateException("Patient not found with ID: " + patientId);
        }
        Actor actor = new Actor();
        actor.setId(patient.getPatientId());
        actor.setUserType(UserType.PATIENT);
        actor.setName(patient.getName());
        return actor;
    }

}
