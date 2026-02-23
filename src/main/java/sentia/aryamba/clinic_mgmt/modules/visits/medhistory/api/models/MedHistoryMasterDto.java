package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models;

import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;

import java.util.List;

/**
 * Dto holding the data for medical history master and its options.
 * This is used for returning the master data along with its options in a single response.
 * Code Review: COMPLETED
 */
public record MedHistoryMasterDto(
        MedHistoryMasterEntity entity,
        List<MedHistoryMasterOptionEntity> options
) {
}
