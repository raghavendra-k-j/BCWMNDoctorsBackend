package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptVisitEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CompleteApptException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services.CompleteApptApi;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptVisitRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.visitmgmt.models.VisitInternalCategory;

/**
 * Helper service for managing ApptVisitEntity persistence.
 * Provides common operations for linking visits to appointments.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class ApptVisitPersistenceHelper {

    private final ApptVisitRepo apptVisitRepo;
    private final CompleteApptApi completeApptApi;

    /**
     * Checks if a visit already exists for the given appointment.
     * Code Review: COMPLETED
     */
    public boolean existsByApptId(@NotNull Long apptId) {
        return apptVisitRepo.findByApptId(apptId).isPresent();
    }

    /**
     * Creates and saves an ApptVisitEntity to link a visit to an appointment.
     * Code Review: COMPLETED
     */
    public ApptVisitEntity createVisitLink(
            @NotNull Long apptId,
            @NotNull Integer visitId,
            @NotNull VisitInternalCategory visitInternalCategory,
            @NotNull Long actorId) {
        ApptVisitEntity apptVisit = new ApptVisitEntity();
        apptVisit.setApptId(apptId);
        apptVisit.setVisitId(visitId.longValue());
        apptVisit.setVisitInternalCategory(visitInternalCategory);
        apptVisit.setCreatedBy(actorId);
        return apptVisitRepo.save(apptVisit);
    }

    /**
     * Creates visit link and optionally completes the appointment.
     * Code Review: COMPLETED
     */
    public void createVisitLinkAndComplete(
            @NotNull Long facilityId,
            @NotNull Long apptId,
            @NotNull Integer visitId,
            @NotNull VisitInternalCategory visitInternalCategory,
            Boolean completeAppt,
            @NotNull Long actorId
    ) {
        // Create the visit link
        createVisitLink(apptId, visitId, visitInternalCategory, actorId);

        // Optionally complete the appointment
        if (Boolean.TRUE.equals(completeAppt)) {
            try {
                completeApptApi.complete(
                        apptId,
                        facilityId,
                        UserType.STAFF,
                        String.valueOf(actorId),
                        "Failed to complete appointment",
                        visitId.longValue(),
                        visitInternalCategory
                );
            } catch (CompleteApptException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
