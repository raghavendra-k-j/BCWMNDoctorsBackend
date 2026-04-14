package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.CurrentPregnancyRepo;
import sentia.aryamba.clinic_mgmt.modules.patientmgmt.repos.PatientRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.VisitCategoryMedHistorySummary;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Business API for patient-wide drug allergy summaries.
 *
 * <p>Business rules implemented here:</p>
 * <ul>
 *   <li>The result is patient-wide, not pregnancy-episode specific.</li>
 *   <li>Obstetric drug allergies are collected only from the patient's current pregnancy.</li>
 *   <li>Gyne drug allergies are taken only from the latest gyne visit snapshot.</li>
 *   <li>Duplicates are removed by medical history master ID.</li>
 *   <li>When the same allergy exists in both contexts, obstetrics takes precedence and gyne is used
 *       only as a fallback.</li>
 *   <li>The response is returned already formatted for display, for example
 *       {@code "Penicillin: Rash, Hives"}.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Validated
public class PatientDrugAllergiesApi {

    private final CurrentPregnancyRepo currentPregnancyRepo;
    private final PatientRepo patientRepo;
    private final MedHistoryQueryHelper medHistoryQueryHelper;
    private final VisitCategoryMedHistorySummaryApi visitCategoryMedHistorySummaryApi;

    /**
     * Returns the final patient drug allergy list expected by the UI.
     *
     * <p>The method does not return raw medical history rows. Instead it applies the business
     * aggregation rules and returns a deduplicated list of final display strings.</p>
     */
    public List<String> getPatientDrugAllergies(
            @NotNull Long facilityId,
            @NotBlank String patientId
    ) {
        // Validate if the patient exists in the given facility.
        if (!patientRepo.existsByFacilityIdAndPatientId(facilityId, patientId)) {
            throw new IllegalArgumentException("Patient with ID " + patientId + " does not exist in facility " + facilityId);
        }

        // Fetch all active Drug Allergy master configurations for the facility and map them by ID.
        Map<Long, MedHistoryMasterDto> mastersById = medHistoryQueryHelper.getMedHistoryMasterDtosByFacilityIdAndCategory(
                facilityId,
                MedHistoryCategory.DRUG_ALLERGIES
        ).stream().collect(Collectors.toMap(dto -> dto.entity().getMedHistoryMasterId(), dto -> dto));

        // Initialize an ordered map to store the final formatted allergy strings by master ID.
        Map<Long, String> formattedByMasterId = new LinkedHashMap<>();
        
        // Fetch obstetric allergies (active pregnancy context) and add them to the map.
        getCurrentPregnancyDrugAllergies(patientId)
                .forEach(item -> formattedByMasterId.putIfAbsent(item.entity().getMedHistoryMasterId(), formatItem(item, mastersById)));
        
        // Fetch gyne allergies (latest gyne visit snapshot) and add them to the map. Obstetrics ones take precedence.
        getLatestGynaeDrugAllergies(patientId)
                .forEach(item -> formattedByMasterId.putIfAbsent(item.entity().getMedHistoryMasterId(), formatItem(item, mastersById)));

        // Filter out nulls and return the consolidated list of formatted allergy strings.
        return formattedByMasterId.values().stream()
                .filter(Objects::nonNull)
                .toList();
    }

    /**
     * Returns obstetric drug allergies only for the patient's active pregnancy.
     *
     * <p>If there is no active pregnancy, obstetric allergies are excluded from the patient-wide
     * result and the response falls back to gyne data only.</p>
     */
    private List<PatientMedHistoryDto> getCurrentPregnancyDrugAllergies(String patientId) {
        // Find the ID of the patient's currently active pregnancy.
        Integer currentPregnancyId = currentPregnancyRepo.findPatientCurrentPregId(patientId);
        
        // If the patient doesn't have an active pregnancy, return an empty list.
        if (currentPregnancyId == null || currentPregnancyId <= 0) {
            return List.of();
        }

        // Retrieve and return the medical history context for the active pregnancy.
        return medHistoryQueryHelper.getPatientMedHistoryInVisitCategoryContext(
                patientId,
                VisitCategory.OBSTETRICS,
                MedHistoryCategory.DRUG_ALLERGIES,
                currentPregnancyId.longValue(),
                null
        );
    }

    /**
     * Resolves the latest gyne visit snapshot and returns only the drug allergy rows stored for
     * that visit.
     */
    private List<PatientMedHistoryDto> getLatestGynaeDrugAllergies(String patientId) {
        // Query all medical history summaries for the patient under the GYNAE category.
        // Determine the most recent summary by finding the maximum visit number.
        // If valid, fetch and return the drug allergies specifically tied to that latest visit snapshot.
        return visitCategoryMedHistorySummaryApi.queryVisitCategoryMedHistorySummary(
                        patientId,
                        VisitCategory.GYNAE,
                        MedHistoryCategory.DRUG_ALLERGIES,
                        null
                ).stream()
                .max(Comparator.comparing(VisitCategoryMedHistorySummary::getVisitNo))
                .map(VisitCategoryMedHistorySummary::getVisitHeaderId)
                .map(visitHeaderId -> medHistoryQueryHelper.getPatientMedHistoryInVisitCategoryContext(
                        patientId,
                        VisitCategory.GYNAE,
                        MedHistoryCategory.DRUG_ALLERGIES,
                        null,
                        visitHeaderId
                ))
                .orElse(List.of());
    }

    /**
     * Converts a stored allergy record into the final UI label.
     *
     * <p>For select-based masters, option IDs are resolved to option names. For free-text masters,
     * the stored text value is used directly.</p>
     */
    private String formatItem(PatientMedHistoryDto patientItem, Map<Long, MedHistoryMasterDto> mastersById) {
        // Look up the master configuration for the given patient item.
        MedHistoryMasterDto master = mastersById.get(patientItem.entity().getMedHistoryMasterId());
        
        // Return null if no corresponding master configuration exists for formatting.
        if (master == null) {
            return null;
        }

        // Extract basic details like name, text value, and input type.
        String name = master.entity().getName();
        String value = patientItem.entity().getTextValue();
        MedHistoryInputType inputType = master.entity().getInputType();

        // Check if the input type involves selecting from predefined options (single or multi-select).
        if (MedHistoryInputType.SINGLE_SELECT.equals(inputType) || MedHistoryInputType.MULTI_SELECT.equals(inputType)) {
            // Map the available options by their IDs for quick lookup.
            Map<Long, String> optionNamesById = master.options().stream()
                    .collect(Collectors.toMap(option -> option.getMedHistoryMasterOptionId(), option -> option.getName()));

            // Iterate through the selected options, collect their names, and join into a comma-separated string.
            String joinedOptions = patientItem.options().stream()
                    .map(option -> optionNamesById.get(option.getMedHistoryMasterOptionId()))
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(", "));
            
            if (!joinedOptions.isEmpty()) {
                value = joinedOptions;
            }
        }

        // Format the final string as "Name: Value" if a value exists, otherwise just "Name".
        return (value != null && !value.isBlank()) ? name + ": " + value : name;
    }
}
