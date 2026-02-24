package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models;

import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;

import java.util.List;

/**
 * Dto holding the data for patient medical history and its options.
 * This is used for returning the patient's medical history along with its options in a single response.
 * Code Review: COMPLETED
 */
public record PatientMedHistoryDto(
        PatientMedHistoryEntity entity,
        List<PatientMedHistoryOptionEntity> options
) {
}