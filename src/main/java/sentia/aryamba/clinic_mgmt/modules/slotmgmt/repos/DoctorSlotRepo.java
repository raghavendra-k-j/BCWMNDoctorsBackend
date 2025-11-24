package sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos;

import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

@Repository
public interface DoctorSlotRepo extends JpaRepository<DoctorSlotEntity, Long>, QueryDoctorSlotRepo {

	boolean existsByDoctorIdAndStartsAt(Long doctorId, LocalDateTime startsAt);

	java.util.List<DoctorSlotEntity> findByDoctorIdAndStartsAtBetween(Long doctorId, LocalDateTime starts, LocalDateTime ends);

}
