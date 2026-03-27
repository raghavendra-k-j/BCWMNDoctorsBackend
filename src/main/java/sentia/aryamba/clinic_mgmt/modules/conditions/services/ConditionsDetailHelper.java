package sentia.aryamba.clinic_mgmt.modules.conditions.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import sentia.aryamba.clinic_mgmt.modules.conditions.entity.ConditionsEntity;
import sentia.aryamba.clinic_mgmt.modules.conditions.models.ConditionsDetails;
import sentia.aryamba.clinic_mgmt.modules.conditions.repository.ConditionsRepository;

import java.util.List;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class ConditionsDetailHelper {

    private final ConditionsRepository conditionsRepository;

    public List<ConditionsDetails> buildScopedConditionDetails(String applicableFor, String type) {
        if ( applicableFor == null || type == null) {
            return null;
        }
        List<ConditionsEntity> currentConditionOpt =
                conditionsRepository.findByApplicableForAndTypeAndIsActiveTrueOrderByConditionNameAsc(applicableFor,type);

        return currentConditionOpt.stream()
                .map(this::mapToDetails)
                .collect(Collectors.toList());

    }

    private ConditionsDetails mapToDetails(ConditionsEntity req) {
        ConditionsDetails entity = new ConditionsDetails();

        entity.setConditionId(req.getConditionId());
        entity.setCategoryName(req.getCategoryName());
        entity.setConditionName(req.getConditionName());
        entity.setType(req.getType());
        entity.setApplicableFor(req.getApplicableFor());
        return entity;
    }

}
