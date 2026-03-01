package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.models.Actor;
import sentia.aryamba.clinic_mgmt.modules.commons.services.ActorService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.models.UserType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterOptionDetails;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MedHistoryDtoMapper {

    private final ActorService actorService;

    /**
     * Dto for mapping MedHistoryMasterEntity and its associated options to MedHistoryMasterDetails response DTO.
     * Code Review: COMPLETED
     */
    public MedHistoryMasterDetails buildMedHistoryMasterDetails(
            MedHistoryMasterEntity masterEntity,
            List<MedHistoryMasterOptionEntity> optionEntities) {
        return buildMedHistoryMasterDetails(masterEntity, optionEntities, null, null);
    }

    /**
     * Dto for mapping MedHistoryMasterEntity and its associated options to MedHistoryMasterDetails response DTO.
     * Includes usage counts for master and options.
     * Code Review: COMPLETED
     */
    public MedHistoryMasterDetails buildMedHistoryMasterDetails(
            MedHistoryMasterEntity masterEntity,
            List<MedHistoryMasterOptionEntity> optionEntities,
            Long masterUsageCount,
            Map<Long, Long> optionUsageCounts) {
        MedHistoryMasterDetails details = new MedHistoryMasterDetails();

        // Update Fields
        details.setMedHistoryMasterId(masterEntity.getMedHistoryMasterId());
        details.setCategory(masterEntity.getCategory());
        details.setName(masterEntity.getName());
        details.setInputType(masterEntity.getInputType());
        details.setDisplayDefault(masterEntity.getDisplayDefault());
        details.setDisplayOrder(masterEntity.getDisplayOrder());
        details.setNoOptionLabel(masterEntity.getNoOptionLabel());
        details.setNoOptionPosition(masterEntity.getNoOptionPosition());
        details.setIsActive(masterEntity.getIsActive());
        details.setInactivatedAt(masterEntity.getInactivatedAt());
        details.setInactiveReason(masterEntity.getInactiveReason());
        details.setCreatedAt(masterEntity.getCreatedAt());
        details.setUpdatedAt(masterEntity.getUpdatedAt());

        // Set master usage count
        if (masterUsageCount != null) {
            details.setUsageCount(masterUsageCount);
        }

        // Map options
        Actor creator, updater = null;
        if (masterEntity.getCreatedBy() != null) {
            creator = actorService.getActor(UserType.STAFF, String.valueOf(masterEntity.getCreatedBy()));
            details.setCreator(creator);
        }
        if (masterEntity.getUpdatedBy() != null) {
            updater = actorService.getActor(UserType.STAFF, String.valueOf(masterEntity.getUpdatedBy()));
            details.setUpdater(updater);
        }

        List<MedHistoryMasterOptionDetails> optionDetails = null;
        if (!CollectionUtils.isEmpty(optionEntities)) {
            optionDetails = new ArrayList<>();
            for (MedHistoryMasterOptionEntity optionEntity : optionEntities) {
                MedHistoryMasterOptionDetails optionDetail = new MedHistoryMasterOptionDetails();
                optionDetail.setMedHistoryMasterOptionId(optionEntity.getMedHistoryMasterOptionId());
                optionDetail.setName(optionEntity.getName());
                optionDetail.setDisplayOrder(optionEntity.getDisplayOrder());
                optionDetail.setIsActive(optionEntity.getIsActive());
                // Set option usage count
                if (optionUsageCounts != null) {
                    optionDetail.setUsageCount(optionUsageCounts.getOrDefault(optionEntity.getMedHistoryMasterOptionId(), 0L));
                }
                optionDetails.add(optionDetail);
            }
            details.setOptions(optionDetails);
        }
        return details;
    }

}
