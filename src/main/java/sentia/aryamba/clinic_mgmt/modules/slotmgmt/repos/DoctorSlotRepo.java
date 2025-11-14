package sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

@Repository
public interface DoctorSlotRepo extends JpaRepository<DoctorSlotEntity, Long>, QueryDoctorSlotRepo {

}
