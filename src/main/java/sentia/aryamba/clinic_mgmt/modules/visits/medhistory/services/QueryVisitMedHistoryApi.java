package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistorySummaryList;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistorySummaryListReq;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.VisitMedHistorySummaryProj;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.QueryVisitMedHistoryRepo;

import java.util.ArrayList;
import java.util.List;

/**
 * API for querying visit-level medical history summaries.
 * Converts repository projections to domain models.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
@Slf4j
public class QueryVisitMedHistoryApi {

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {
    };
    private final QueryVisitMedHistoryRepo queryVisitMedHistoryRepo;
    private final ObjectMapper objectMapper;

    /**
     * Queries visit-level medical history summaries for a patient and category.
     *
     * @param req the query request containing patientId and category
     * @return list of visit summaries with aggregated med history names
     */
    public List<PatientMedHistorySummaryList> queryVisitMedHistorySummary(
            @Valid @NotNull PatientMedHistorySummaryListReq req
    ) {
        List<VisitMedHistorySummaryProj> projections =
                queryVisitMedHistoryRepo.queryVisitMedHistorySummary(req);

        List<PatientMedHistorySummaryList> results = new ArrayList<>();
        for (VisitMedHistorySummaryProj proj : projections) {
            results.add(toModel(proj));
        }
        return results;
    }

    /**
     * Converts a projection to the domain model, parsing the JSON array string.
     */
    private PatientMedHistorySummaryList toModel(VisitMedHistorySummaryProj proj) {
        PatientMedHistorySummaryList model = new PatientMedHistorySummaryList();
        model.setVisitId(proj.getVisitId());
        model.setVisitNo(proj.getVisitNo());
        model.setVisitDate(proj.getVisitDate());
        model.setMedHistoryNames(parseMedHistoryNames(proj.getMedHistoryNamesJson()));
        model.setRisksCount(proj.getRisksCount());
        return model;
    }

    /**
     * Parses the JSON_ARRAYAGG output string into a List of Strings.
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