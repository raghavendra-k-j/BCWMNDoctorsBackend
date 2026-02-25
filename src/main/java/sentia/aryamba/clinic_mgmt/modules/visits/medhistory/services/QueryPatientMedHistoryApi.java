package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.PatientMedHistoryOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryItem;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryRes;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.QueryPatientMedHistoryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;

import java.util.List;

/**
 * API for querying patient medical history.
 * <p>
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class QueryPatientMedHistoryApi {

    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final MedHistoryQueryHelper medHistoryQueryHelper;
    private final PatientRepo patientRepo;

    /**
     * Queries patient medical history for a specific category and context.
     * <p>
     * Returns patient records with their values for the given category.
     *
     * @param facilityId the facility ID
     * @param req        the query request
     * @return list of patient medical history item details
     */
    public PatientMedHistoryRes queryPatientMedHistory(
            @NotNull Long facilityId,
            @Valid @NotNull QueryPatientMedHistoryReq req
    ) {
        // Validate context rules
        validateQueryContext(req);

        // Validate patient existence in the facility
        if (!patientRepo.existsByFacilityIdAndPatientId(facilityId, req.getPatientId())) {
            throw new IllegalArgumentException("Patient with ID " + req.getPatientId() + " does not exist in facility " + facilityId);
        }

        // Fetch existing patient records for this context
        List<PatientMedHistoryDto> patientRecords = medHistoryQueryHelper.getPatientMedHistoryInVisitCategoryContext(
                req.getPatientId(),
                req.getVisitCategory(),
                req.getCategory(),
                req.getPregnancyEpisodeId(),
                req.getVisitId()
        );

        // Build item details for response
        List<PatientMedHistoryItem> items = patientRecords.stream()
                .map(this::buildItemDetails)
                .toList();

        PatientMedHistoryRes response = new PatientMedHistoryRes();
        response.setItems(items);
        return response;
    }


    /**
     * Validates the query context based on visit category rules.
     * - OBSTETRICS: pregnancyEpisodeId must be present, visitId must be null
     * - GYNAE: pregnancyEpisodeId must be null, visitId is optional
     * Code Review: COMPLETED
     */
    private void validateQueryContext(QueryPatientMedHistoryReq req) {
        if (VisitCategory.OBSTETRICS.equals(req.getVisitCategory())) {
            if (req.getPregnancyEpisodeId() == null) {
                throw new IllegalArgumentException("pregnancyEpisodeId must be present for OBSTETRICS visit category");
            }
            if (req.getVisitId() != null) {
                throw new IllegalArgumentException("visitId must be null for OBSTETRICS visit category");
            }
        } else if (VisitCategory.GYNAE.equals(req.getVisitCategory())) {
            if (req.getPregnancyEpisodeId() != null) {
                throw new IllegalArgumentException("pregnancyEpisodeId must be null for GYNAE visit category");
            }
        } else {
            throw new IllegalArgumentException("Unsupported visit category: " + req.getVisitCategory());
        }
    }

    /**
     * Builds item details from patient record.
     * Code Review: COMPLETED
     */
    private PatientMedHistoryItem buildItemDetails(PatientMedHistoryDto patientRecord) {
        var entity = patientRecord.entity();
        var options = patientRecord.options();

        PatientMedHistoryItem item = new PatientMedHistoryItem();
        item.setPatientMedHistoryId(entity.getPatientMedHistoryId());
        item.setMedHistoryMasterId(entity.getMedHistoryMasterId());
        item.setTextValue(entity.getTextValue());
        if (!CollectionUtils.isEmpty(options)) {
            List<Long> selectedOptionIds = options.stream()
                    .map(PatientMedHistoryOptionEntity::getMedHistoryMasterOptionId)
                    .toList();
            item.setSelectedOptionIds(selectedOptionIds);
        }
        item.setSince(entity.getSince());
        item.setNotes(entity.getNotes());
        item.setIsRisk(entity.getIsRisk());
        item.setPlanOfManagement(entity.getPlanOfManagement());
        item.setCreatedAt(entity.getCreatedAt());
        return item;
    }
}
