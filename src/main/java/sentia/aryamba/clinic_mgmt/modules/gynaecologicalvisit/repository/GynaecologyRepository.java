package sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.ExaminationEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.GynaecologyEntity;
import sentia.aryamba.clinic_mgmt.modules.gynaecologicalvisit.entity.VisitHeaderEntity;

@Repository
public interface GynaecologyRepository  extends JpaRepository<GynaecologyEntity, Integer> {
    GynaecologyEntity findByPatientIdAndVisitId(Long patientId, Integer visitId);
}
