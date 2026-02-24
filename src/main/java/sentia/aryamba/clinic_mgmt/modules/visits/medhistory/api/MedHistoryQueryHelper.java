package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models.MedHistoryMasterDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models.PatientMedHistoryDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.*;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
public class MedHistoryQueryHelper {

    private final MedHistoryMasterRepo medHistoryMasterRepo;
    private final MedHistoryMasterOptionRepo medHistoryMasterOptionRepo;
    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final PatientMedHistoryOptionRepo patientMedHistoryOptionRepo;


    /**
     * Fetches a list of MedHistoryMasterDto for the given list of master IDs.
     * If category is provided, it filters the master records by the specified category.
     * Each DTO contains the master entity and its associated options.
     * Code Review: COMPLETED
     */
    public List<MedHistoryMasterDto> getMedHistoryMasterDtosIn(@NotNull Long facilityId,
                                                               @NotNull List<Long> masterIds, MedHistoryCategory category) {
        // Fetch all parent entities
//        var masterEntities = medHistoryMasterRepo.findAllByFacilityIdAndIdIn(facilityId, masterIds);
        List<MedHistoryMasterEntity> masterEntities;
        if (category != null) {
            masterEntities = medHistoryMasterRepo.findAllByFacilityIdAndIdInAndCategory(facilityId, masterIds, category);
        } else {
            masterEntities = medHistoryMasterRepo.findAllByFacilityIdAndIdIn(facilityId, masterIds);
        }

        // Fetch all option entities for these parents
        var masterOptions = medHistoryMasterOptionRepo.findAllByMedHistoryMasterIdIn(masterIds);

        // Group options by their masterId for quick lookup
        Map<Long, List<MedHistoryMasterOptionEntity>> optionsByMasterId = masterOptions.stream()
                .collect(Collectors.groupingBy(MedHistoryMasterOptionEntity::getMedHistoryMasterId));

        // Map each master entity to a DTO containing its specific options
        return masterEntities.stream()
                .map(entity -> new MedHistoryMasterDto(
                        entity,
                        optionsByMasterId.getOrDefault(entity.getMedHistoryMasterId(), new ArrayList<>())
                ))
                .toList();
    }


    /**
     * Fetches a list of PatientMedHistoryDto for a given patient in the context of a specific visit category.
     * The method handles fetching based on the visit category, ensuring that the correct history records are retrieved.
     * For OBSTETRICS, it requires a pregnancy episode ID to fetch relevant history records.
     * For GYNAE, it can optionally filter by visit ID if provided, otherwise it fetches all history records for the patient and category.
     * Code Review: COMPLETED
     */
    public List<PatientMedHistoryDto> getPatientMedHistoryInVisitCategoryContext(
            @NotNull String patientId,
            @NotNull VisitCategory visitCategory,
            Long pregnancyEpisodeId,
            Long visitId
    ) {
        List<PatientMedHistoryEntity> patientMedHistoryEntities;

        // Fetch the primary history entities based on Category
        if (VisitCategory.OBSTETRICS.equals(visitCategory)) {
            if (pregnancyEpisodeId == null) {
                throw new IllegalArgumentException("Pregnancy episode ID must be provided for obstetrics visit category");
            }
            patientMedHistoryEntities = patientMedHistoryRepo.findAllByPatientIdAndVisitCategoryAndPregnancyEpisodeId(patientId, visitCategory, pregnancyEpisodeId);
        } else if (VisitCategory.GYNAE.equals(visitCategory)) {
            // For GYNAE, we fetch history associated with the patient and the category.
            // If visitId is provided, you might want to filter further depending on your business logic.
            if (visitId == null) {
                patientMedHistoryEntities = patientMedHistoryRepo.findAllByPatientIdAndVisitCategory(patientId, visitCategory);
            } else {
                // If visitId is provided, we can filter the results to include only those relevant to the specific visit.
                patientMedHistoryEntities = patientMedHistoryRepo.findAllByPatientIdAndVisitCategoryAndVisitId(patientId, visitCategory, visitId);
            }
        } else {
            throw new IllegalArgumentException("Unsupported visit category: " + visitCategory);
        }

        // Extract IDs for batch fetching options to avoid N+1 query issues
        List<Long> patientMedHistoryIds = patientMedHistoryEntities.stream()
                .map(PatientMedHistoryEntity::getPatientMedHistoryId)
                .toList();

        // Fetch and group options
        List<PatientMedHistoryOptionEntity> patientMedHistoryOptions =
                patientMedHistoryOptionRepo.findAllByPatientMedHistoryIdIn(patientMedHistoryIds);

        // Group options by their patientMedHistoryId for quick lookup
        Map<Long, List<PatientMedHistoryOptionEntity>> optionsByPatientMedHistoryId = patientMedHistoryOptions.stream()
                .collect(Collectors.groupingBy(PatientMedHistoryOptionEntity::getPatientMedHistoryId));

        // Map entities and their grouped options into the DTO list
        return patientMedHistoryEntities.stream()
                .map(entity -> new PatientMedHistoryDto(
                        entity,
                        optionsByPatientMedHistoryId.getOrDefault(entity.getPatientMedHistoryId(), List.of())
                ))
                .toList();
    }

}