package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models;


import sentia.aryamba.clinic_mgmt.modules.audit.AuditReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;

import java.util.List;


/**
 * Dto holding the data for performing bulk delete of patient medical history and its options.
 * This includes the entity to delete, audit info for the delete, options to delete with their audit info.
 * Code Review: COMPLETED
 */
public record PatientMedHistoryDeleteDto(
        PatientMedHistoryEntity entityToDelete,
        AuditReq entityDeleteAuditReq,
        List<PatientMedHistoryOptionEntity> optionsToDelete,
        List<AuditReq> optionsDeleteAuditReqs
) {
}
