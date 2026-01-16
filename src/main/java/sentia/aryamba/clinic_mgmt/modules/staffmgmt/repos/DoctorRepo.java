package sentia.aryamba.clinic_mgmt.modules.staffmgmt.repos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sentia.aryamba.clinic_mgmt.modules.staffmgmt.entity.DoctorEntity;

import javax.swing.text.html.Option;
import java.util.Optional;

@Repository
public interface DoctorRepo extends JpaRepository<DoctorEntity, Long> {
    Optional<DoctorEntity> findByStaffId(Long staffId);

    @Query("""
            SELECT d
            FROM DoctorEntity d, StaffEntity s
            WHERE d.staffId = s.staffId
              AND d.staffId = :doctorId
              AND s.facilityId = :facilityId
            """)
    Optional<DoctorEntity> findByStaffIdAndFacilityId(@Param("doctorId") Long doctorId,
                                                      @Param("facilityId") Long facilityId);
}

