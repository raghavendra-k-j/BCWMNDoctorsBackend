package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.api.models.MedHistoryMasterDto;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterRepo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedHistoryMasterHelper {

    private final MedHistoryMasterRepo medHistoryMasterRepo;
    private final MedHistoryMasterOptionRepo medHistoryMasterOptionRepo;


    /**
     * Fetches a list of MedHistoryMasterDto for the given list of master IDs.
     * Each DTO contains the master entity and its associated options.
     */
    public List<MedHistoryMasterDto> getMedHistoryMasterDtosIn(List<Long> masterIds) {
        // Fetch all parent entities
        var masterEntities = medHistoryMasterRepo.findAllById(masterIds);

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
}