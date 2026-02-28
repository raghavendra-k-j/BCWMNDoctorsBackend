package sentia.aryamba.clinic_mgmt.modules.visits.medhistory.services;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import sentia.aryamba.clinic_mgmt.modules.commons.services.AuditHelperService;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos.StaffRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryInputType;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.entities.MedHistoryMasterOptionEntity;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.exceptions.MedHistoryMasterNotFoundException;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.models.MedHistoryMasterDetails;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.MedHistoryMasterRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryOptionRepo;
import sentia.aryamba.clinic_mgmt.modules.visits.medhistory.repos.PatientMedHistoryRepo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class MedHistoryDetailsApi {

    private final MedHistoryMasterRepo medHistoryMasterRepo;
    private final MedHistoryMasterOptionRepo medHistoryMasterOptionRepo;
    private final PatientMedHistoryOptionRepo patientMedHistoryOptionRepo;
    private final PatientMedHistoryRepo patientMedHistoryRepo;
    private final MedHistoryDtoMapper dtoMapper;

    /**
     * Gets medical history master details by ID.
     * Includes usage counts for the master and its options.
     * Code Review: COMPLETED
     *
     * @throws MedHistoryMasterNotFoundException if entity not found
     * @throws IllegalArgumentException          if facility mismatch
     */
    public MedHistoryMasterDetails getById(
            @NotNull Long facilityId,
            @NotNull Long medHistoryMasterId
    ) throws MedHistoryMasterNotFoundException {
        // Find the master entity by ID and facility
        MedHistoryMasterEntity entity = medHistoryMasterRepo.findByFacilityIdAndMedHistoryMasterId(facilityId, medHistoryMasterId).orElse(null);
        if (entity == null) {
            throw new MedHistoryMasterNotFoundException(medHistoryMasterId);
        }

        // Count master usage (number of patients using this medical history)
        Long masterUsageCount = patientMedHistoryRepo.countByMedHistoryMasterId(medHistoryMasterId);

        List<MedHistoryMasterOptionEntity> optionEntities = null;
        Map<Long, Long> optionUsageCounts = null;

        // If the input type is select, fetch options and their usage counts
        boolean isSelectType = entity.getInputType().equals(MedHistoryInputType.MULTI_SELECT) || entity.getInputType().equals(MedHistoryInputType.SINGLE_SELECT);
        if (isSelectType) {
            optionEntities = medHistoryMasterOptionRepo.findAllByMedHistoryMasterId(medHistoryMasterId);
            // Build usage count map for options
            if (!CollectionUtils.isEmpty(optionEntities)) {
                optionUsageCounts = new HashMap<>();
                for (MedHistoryMasterOptionEntity option : optionEntities) {
                    long optionUsage = patientMedHistoryOptionRepo.countByMedHistoryMasterOptionId(option.getMedHistoryMasterOptionId());
                    optionUsageCounts.put(option.getMedHistoryMasterOptionId(), optionUsage);
                }
            }
        }

        // Build and return the details DTO
        return dtoMapper.buildMedHistoryMasterDetails(entity, optionEntities, masterUsageCount, optionUsageCounts);
    }


}
