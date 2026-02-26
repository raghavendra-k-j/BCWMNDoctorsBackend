package sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.medicalhistorymaster.entity.MedicalHistoryMaster;

import java.util.List;

public interface MedicalHistoryMasterRepoistory  extends
        JpaRepository<MedicalHistoryMaster, Integer>,
        JpaSpecificationExecutor<MedicalHistoryMaster> {
    List<MedicalHistoryMaster> findByCategoryAndIsActiveTrueOrderByDisplayOrderAsc(String category);

    boolean existsByCategoryAndName(String category, String name);

    @Query("SELECT COALESCE(MAX(m.displayOrder), 0) FROM MedicalHistoryMaster m where category = :category")
    Integer findMaxDisplayOrder(@Param("category") String category);
}
