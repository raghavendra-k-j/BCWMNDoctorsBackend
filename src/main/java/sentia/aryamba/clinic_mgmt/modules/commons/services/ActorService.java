package sentia.aryamba.clinic_mgmt.modules.commons.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.core.utils.AppStrFormatter;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;
import sentia.aryamba.clinic_mgmt.modules.commons.models.ActorReference;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.entities.PatientEntity;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.StaffEntity;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.StaffActor;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActorService {

    private final StaffRepo staffRepo;
    private final PatientRepo patientRepo;
    private final AppStrFormatter appStrFormatter;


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

    /**
     * Batch load actors by their references to avoid N+1 queries.
     * Returns a map keyed by ActorReference.getKey() (format: "userType:userId") for O(1) lookup.
     * Missing actors are simply not included in the map.
     */
    public Map<String, Actor> getActors(@NotNull Collection<ActorReference> references) {
        if (references == null || references.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Actor> result = new HashMap<>();

        // Group by user type for efficient batch loading
        Map<UserType, Set<String>> idsByType = references.stream()
                .filter(ref -> ref.getUserType() != null && ref.getUserId() != null)
                .collect(Collectors.groupingBy(
                        ActorReference::getUserType,
                        Collectors.mapping(ActorReference::getUserId, Collectors.toSet())
                ));

        // Batch load staff
        Set<String> staffIds = idsByType.get(UserType.STAFF);
        if (staffIds != null && !staffIds.isEmpty()) {
            Set<Long> staffLongIds = staffIds.stream()
                    .map(Long::parseLong)
                    .collect(Collectors.toSet());
            List<StaffActor> staffActors = staffRepo.findAllStaffActorByIdIn(staffLongIds);
            staffActors.forEach(sa -> {
                Actor actor = toActor(sa);
                result.put(UserType.STAFF.getValue() + ":" + sa.getStaffId(), actor);
            });
        }

        // Batch load patients
        Set<String> patientIds = idsByType.get(UserType.PATIENT);
        if (patientIds != null && !patientIds.isEmpty()) {
            List<PatientEntity> patients = patientRepo.findAllByPatientIdIn(patientIds);
            patients.forEach(p -> {
                Actor actor = toActor(p);
                result.put(UserType.PATIENT.getValue() + ":" + p.getPatientId(), actor);
            });
        }

        return result;
    }

    /**
     * Convert StaffActor to Actor using AppStrFormatter for name.
     */
    private Actor toActor(StaffActor sa) {
        Actor actor = new Actor();
        actor.setId(String.valueOf(sa.getStaffId()));
        actor.setUserType(UserType.STAFF);
        actor.setName(appStrFormatter.fullName(sa.getFirstName(), sa.getLastName(), null));
        return actor;
    }

    /**
     * Convert PatientEntity to Actor.
     */
    private Actor toActor(PatientEntity p) {
        Actor actor = new Actor();
        actor.setId(p.getPatientId());
        actor.setUserType(UserType.PATIENT);
        actor.setName(p.getName());
        return actor;
    }

}
