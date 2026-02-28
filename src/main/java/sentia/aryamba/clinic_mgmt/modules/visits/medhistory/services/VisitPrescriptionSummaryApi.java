package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.VisitPrescriptionSummary;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.projs.VisitPrescriptionSummaryProj;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.VisitPrescriptionSummaryRepo;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for querying prescription summaries aggregated by visit.
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class VisitPrescriptionSummaryApi {

    private static final TypeReference<List<String>> STRING_LIST_TYPE = new TypeReference<>() {
    };
    private final VisitPrescriptionSummaryRepo visitPrescriptionSummaryRepo;
    private final ObjectMapper objectMapper;

    /**
     * Queries visit summaries with aggregated medication names for a given patient.
     *
     * @param patientId the patient identifier
     * @param excludeVisitId optional visit header ID to exclude from results
     * @return list of visit summaries with aggregated medication names
     */
    public List<VisitPrescriptionSummary> queryPrescriptionSummary(String patientId, Long excludeVisitId) {
        List<VisitPrescriptionSummaryProj> projections = visitPrescriptionSummaryRepo.queryPrescriptionSummary(patientId, excludeVisitId);
        List<VisitPrescriptionSummary> results = new ArrayList<>();
        for (VisitPrescriptionSummaryProj proj : projections) {
            results.add(toModel(proj));
        }
        return results;
    }

    /**
     * Converts a projection to the domain model, parsing the JSON array string.
     */
    private VisitPrescriptionSummary toModel(VisitPrescriptionSummaryProj proj) {
        VisitPrescriptionSummary model = new VisitPrescriptionSummary();
        model.setVisitId(proj.getVisitId());
        model.setVisitNo(proj.getVisitNo());
        model.setVisitDate(proj.getVisitDate());
        model.setMedicationNames(parseMedicationNames(proj.getMedicationNamesJson()));
        return model;
    }

    /**
     * Parses the JSON_ARRAYAGG output string into a List of Strings.
     */
    private List<String> parseMedicationNames(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(json, STRING_LIST_TYPE);
        } catch (Exception e) {
            log.error("Failed to parse medicationNamesJson: {}", json, e);
            return List.of();
        }
    }
}