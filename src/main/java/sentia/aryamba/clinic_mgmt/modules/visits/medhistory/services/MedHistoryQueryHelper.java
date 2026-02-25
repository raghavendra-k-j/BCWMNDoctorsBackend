package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import sentia.aryamba.clinic_mgmt.modules.visits.common.entities.VisitCategory;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.*;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.PatientMedHistoryDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Code Review: COMPLETED
 */
@Service
@RequiredArgsConstructor
@Validated
public class MedHistoryQueryHelper {

    private final MedHistoryMasterRepo medHistoryMasterRepo;
    private final MedHistoryMasterOptionRepo medHistoryMasterOptionRepo;
    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final PatientMedHistoryOptionRepo patientMedHistoryOptionRepo;


    /**
     * Fetches a list of MedHistoryMasterDto for a given facility and category.
     * Each DTO contains the master entity and its associated options.
     * Code Review: COMPLETED
     */
    public List<MedHistoryMasterDto> getMedHistoryMasterDtosByFacilityIdAndCategory(
            @NotNull Long facilityId,
            @NotNull MedHistoryCategory category
    ) {
        // Fetch all parent entities for the facility and category
        var masterEntities = medHistoryMasterRepo.findAllByFacilityIdAndCategory(facilityId, category);

        // Extract master IDs for batch fetching options
        List<Long> masterIds = masterEntities.stream()
                .map(MedHistoryMasterEntity::getMedHistoryMasterId)
                .toList();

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
     * Fetches a list of MedHistoryMasterDto for the given list of master IDs.
     * If category is provided, it filters the master records by the specified category.
     * Each DTO contains the master entity and its associated options.
     * Code Review: COMPLETED
     */
    public List<MedHistoryMasterDto> getMedHistoryMasterDtosIn(@NotNull Long facilityId,
                                                               @NotNull List<Long> masterIds,
                                                               @NotNull MedHistoryCategory category) {
        // Fetch all parent entities
//        var masterEntities = medHistoryMasterRepo.findAllByFacilityIdAndIdIn(facilityId, masterIds);
        List<MedHistoryMasterEntity> masterEntities;
        if (category != null) {
            masterEntities = medHistoryMasterRepo.findAllByFacilityIdAndMedHistoryMasterIdInAndCategory(facilityId, masterIds, category);
        } else {
            masterEntities = medHistoryMasterRepo.findAllByFacilityIdAndMedHistoryMasterIdIn(facilityId, masterIds);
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
     * If medHistoryCategory is provided, filters results to only include records of that category.
     * Code Review: COMPLETED
     */
    public List<PatientMedHistoryDto> getPatientMedHistoryInVisitCategoryContext(
            @NotNull String patientId,
            @NotNull VisitCategory visitCategory,
            @NotNull MedHistoryCategory medHistoryCategory,
            Long pregnancyEpisodeId,
            Long visitId
    ) {
        // Fetch patient medical history entities based on the visit category and context
        List<PatientMedHistoryEntity> patientMedHistoryEntities = fetchPatientMedHistoryInContext(
                patientId,
                visitCategory,
                medHistoryCategory,
                pregnancyEpisodeId,
                visitId
        );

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


    /**
     * Helper method to fetch patient medical history entities based on the visit category and context.
     */
    private List<PatientMedHistoryEntity> fetchPatientMedHistoryInContext(String patientId, VisitCategory visitCategory, MedHistoryCategory medHistoryCategory, Long pregnancyEpisodeId, Long visitId) {
        List<PatientMedHistoryEntity> patientMedHistoryEntities;

        // Fetch the patient medical history entities based on Category and optional medHistoryCategory
        if (VisitCategory.OBSTETRICS.equals(visitCategory)) {
            if (pregnancyEpisodeId == null) {
                throw new IllegalArgumentException("Pregnancy episode ID must be provided for obstetrics visit category");
            }
            patientMedHistoryEntities = patientMedHistoryRepo
                    .findAllByPatientIdAndVisitCategoryAndPregnancyEpisodeIdAndMedHistoryCategory(
                            patientId,
                            visitCategory,
                            pregnancyEpisodeId,
                            medHistoryCategory
                    );
        } else if (VisitCategory.GYNAE.equals(visitCategory)) {
            // For GYNAE, we fetch history associated with the patient and the category.

            if (visitId == null) {
                // If visit id is not provided, we are fetching wrt the patient and category
                patientMedHistoryEntities = patientMedHistoryRepo
                        .findAllByPatientIdAndVisitCategoryAndMedHistoryCategory(
                                patientId,
                                visitCategory,
                                medHistoryCategory
                        );
            } else {
                // If visitId is provided, we can filter the results to include only those relevant to the specific visit.
                patientMedHistoryEntities = patientMedHistoryRepo.findAllByPatientIdAndVisitCategoryAndVisitIdAndMedHistoryCategory(
                        patientId,
                        visitCategory,
                        visitId,
                        medHistoryCategory
                );
            }
        } else {
            throw new IllegalArgumentException("Unsupported visit category: " + visitCategory);
        }
        return patientMedHistoryEntities;
    }

}