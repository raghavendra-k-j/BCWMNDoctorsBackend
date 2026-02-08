package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptVisitEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptVisitRepo;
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
}
