package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models;

import java.util.List;

/**
 * Dto holding the data for performing bulk upsert of patient medical history and its options.
 * This includes lists of create, update, and delete operations to be performed in a single transaction
 * Code Review: COMPLETED
 */
public record PatientMedHistoryUpsertDto(
        List<PatientMedHistoryCreateDto> createDtos,
        List<PatientMedHistoryUpdateChangesDto> updateChangesDtos,
        List<PatientMedHistoryDeleteDto> deleteDtos
) {
}
