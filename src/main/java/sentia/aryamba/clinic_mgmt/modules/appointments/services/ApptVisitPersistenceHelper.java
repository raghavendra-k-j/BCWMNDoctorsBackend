package sentia.aryamba.clinic_mgmt.modules.appointments.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import sentia.aryamba.clinic_mgmt.modules.appointments.entities.ApptVisitEntity;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.exceptions.CompleteApptException;
import sentia.aryamba.clinic_mgmt.modules.appointments.lifecycle.services.CompleteApptApi;
import sentia.aryamba.clinic_mgmt.modules.appointments.repos.ApptVisitRepo;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitInternalCategory;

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
    @SuppressWarnings("UnusedReturnValue")
    @Transactional(propagation = Propagation.MANDATORY)
    public ApptVisitEntity createVisitLink(
            @NotNull Long apptId,
            @NotNull Integer visitId,
            @NotNull VisitInternalCategory visitInternalCategory,
            @NotNull String actorId,
            @NotNull String patientId) {
        ApptVisitEntity apptVisit = new ApptVisitEntity();
        apptVisit.setApptId(apptId);
        apptVisit.setPatientId(patientId);
        apptVisit.setVisitId(visitId.longValue());
        apptVisit.setVisitInternalCategory(visitInternalCategory);
        apptVisit.setCreatedBy(Long.parseLong(actorId));
        return apptVisitRepo.save(apptVisit);
    }

    /**
     * Creates visit link and optionally completes the appointment.
     * Code Review: COMPLETED
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void createVisitLinkAndComplete(
            @NotNull Long facilityId,
            @NotNull Long apptId,
            @NotNull Integer visitId,
            @NotNull VisitInternalCategory visitInternalCategory,
            boolean completeAppt,
            @NotNull String actorId,
            @NotNull String errorTitle,
            @NotNull String patientId
    ) throws CompleteApptException {
        if (completeAppt) {
            completeApptApi.completeInExistingTxn(
                    apptId,
                    facilityId,
                    UserType.STAFF,
                    String.valueOf(actorId),
                    errorTitle,
                    visitId.longValue(),
                    visitInternalCategory,
                    patientId
            );
        } else {
            createVisitLink(apptId, visitId, visitInternalCategory, actorId, patientId);
        }
    }
}
