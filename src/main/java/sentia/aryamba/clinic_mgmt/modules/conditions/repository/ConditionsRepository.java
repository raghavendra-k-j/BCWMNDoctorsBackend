package sentia.aryamba.clinic_mgmt.modules.conditions.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import sentia.aryamba.clinic_mgmt.modules.conditions.entity.ConditionsEntity;

import java.util.List;

public interface ConditionsRepository extends
        JpaRepository<ConditionsEntity, Long>,
        JpaSpecificationExecutor<ConditionsEntity> {
    List<ConditionsEntity> findByApplicableForAndTypeAndIsActiveTrueOrderByConditionNameAsc(String applicableFor, String type);
}
