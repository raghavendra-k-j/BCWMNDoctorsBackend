package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.VisitCategoryMedHistorySummary;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.VisitCategoryMedHistorySummaryReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.VisitCategoryMedHistorySummaryProj;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.VisitCategoryMedHistorySummaryRepo;

import java.util.ArrayList;
import java.util.List;

/**
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class VisitCategoryMedHistorySummaryApi {

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {
    };
    private final VisitCategoryMedHistorySummaryRepo visitCategoryMedHistorySummaryRepo;
    private final ObjectMapper objectMapper;

    /**
     * Queries visit summaries with aggregated medical history names for a given patient, visit category, and medical history category.
     *
     * @param patientId          the patient identifier
     * @param visitCategory      the visit category (GYNAE or OBSTETRICS)
     * @param medHistoryCategory the medical history category
     * @param excludeVisitId     optional visit header ID to exclude from results
     * @return list of visit summaries with aggregated med history names
     */
    public List<VisitCategoryMedHistorySummary> queryVisitCategoryMedHistorySummary(
            String patientId,
            VisitCategory visitCategory,
            MedHistoryCategory medHistoryCategory,
            Long excludeVisitId
    ) {
        VisitCategoryMedHistorySummaryReq req = new VisitCategoryMedHistorySummaryReq();
        req.setPatientId(patientId);
        req.setCategory(medHistoryCategory);
        req.setVisitCategory(visitCategory);
        req.setExcludeVisitId(excludeVisitId);

        List<VisitCategoryMedHistorySummaryProj> projections = visitCategoryMedHistorySummaryRepo.queryVisitCategoryMedHistorySummary(req);
        List<VisitCategoryMedHistorySummary> results = new ArrayList<>();
        for (VisitCategoryMedHistorySummaryProj proj : projections) {
            results.add(toModel(proj));
        }
        return results;
    }

    /**
     * Converts a projection to the domain model, parsing the JSON array string.
     * Code Review: COMPLETED
     */
    private VisitCategoryMedHistorySummary toModel(VisitCategoryMedHistorySummaryProj proj) {
        VisitCategoryMedHistorySummary model = new VisitCategoryMedHistorySummary();
        model.setVisitHeaderId(proj.getVisitHeaderId());
        model.setVisitNo(proj.getVisitNo());
        model.setVisitDate(proj.getVisitDate());
        model.setMedHistoryNames(parseMedHistoryNames(proj.getMedHistoryNamesJson()));
        model.setRisksCount(proj.getRisksCount());
        return model;
    }

    /**
     * Parses the JSON_ARRAYAGG output string into a List of Strings.
     * Code Review: COMPLETED
     */
    private List<String> parseMedHistoryNames(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST_TYPE);
        } catch (Exception e) {
            log.error("Failed to parse medHistoryNamesJson: {}", json, e);
            return List.of();
        }
    }
}