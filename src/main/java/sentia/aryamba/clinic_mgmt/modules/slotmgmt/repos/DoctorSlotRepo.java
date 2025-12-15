package sentia.aryamba.clinic_mgmt.modules.slotmgmt.repos;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sentia.aryamba.clinic_mgmt.modules.slotmgmt.entity.DoctorSlotEntity;

import java.util.Optional;

public interface DoctorSlotRepo extends JpaRepository<DoctorSlotEntity, Long>, QueryDoctorSlotRepo {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM DoctorSlotEntity s WHERE s.slotId = :slotId")
    Optional<DoctorSlotEntity> findByIdWithLock(@Param("slotId") Long slotId);
}

