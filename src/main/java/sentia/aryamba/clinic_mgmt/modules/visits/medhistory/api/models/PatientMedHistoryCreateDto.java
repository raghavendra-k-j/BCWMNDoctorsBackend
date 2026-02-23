package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models;

import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;

import java.util.List;

/**
 * Dto holding the data for performing bulk insert of patient medical history and its options.
 * Code Review: COMPLETED
 */
public record PatientMedHistoryCreateDto(
        PatientMedHistoryEntity entity,
        List<PatientMedHistoryOptionEntity> optionsToInsert
) {
}
