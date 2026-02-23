package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models;


import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;

import java.util.List;

/**
 * Dto holding the data for performing bulk update of patient medical history and its options.
 * This includes the entity to update, audit info for the update, options to delete with their audit info, and options to insert.
 * Code Review: COMPLETED
 */
public record PatientMedHistoryUpdateChangesDto(
        PatientMedHistoryEntity entityToUpdate,
        AuditReq entityUpdateAuditReq,
        List<PatientMedHistoryOptionEntity> optionsToDelete,
        List<AuditReq> optionsDeleteAuditReqs,
        List<PatientMedHistoryOptionEntity> optionsToInsert
) {
}
